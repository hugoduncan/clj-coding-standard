(ns clj-standards.source-lint
  "Check the rules that clj-kondo cannot check, because they are about comments.

   clj-kondo gives the locations of the forms, so that this checker does not
   resolve symbols. The checks then read the comments with rewrite-clj."
  (:require
   [babashka.fs :as fs]
   [babashka.process :as process]
   [clj-standards.source-lint.intention-comment :as intention-comment]
   [clojure.edn :as edn]
   [clojure.string :as str]))

(def default-linters
  "Default configuration of each check, in the shape of a clj-kondo `:linters` map."
  {:clj-standards/missing-intention-comment {:level :error}})

(def ^:private built-in-paths
  "Paths to check if the project and the command line give none."
  ["src" "test"])

;;; Analysis

(defn- path-in
  "Return `path`, which is relative to `dir` or absolute."
  [dir path]
  (if (fs/absolute? path)
    (fs/path path)
    (fs/path dir path)))

(defn- babashka-files
  "Return the `.bb` files in the directories of `paths`, relative to `dir`."
  [dir paths]
  (into []
        (mapcat (fn [path]
                  (let [root (path-in dir path)]
                    (when (fs/directory? root)
                      (eduction
                       (map #(str (fs/path path (fs/relativize root %))))
                       (fs/glob root "**.bb"))))))
        paths))

(defn- analyse
  "Return the `:findings` and the `:analysis` of clj-kondo for `paths` in `dir`.

   Throw ExceptionInfo if clj-kondo cannot complete."
  [dir paths]
  (let [{:keys [exit out err]}
        (apply process/shell
               {:dir (str dir) :out :string :err :string :continue true}
               "clj-kondo" "--repro"
               "--config" (pr-str {:output   {:format :edn}
                                   :analysis {:var-definitions true}})
               ;; clj-kondo does not examine `.bb` files in directories, and
               ;; skips a file that comes after its directory.
               "--lint" (into (babashka-files dir paths) paths))]
    ;; clj-kondo exits with 2 for warnings and with 3 for errors.
    (if (contains? #{0 2 3} exit)
      (edn/read-string out)
      (throw (ex-info (str "clj-kondo failed: " err) {:exit exit :out out})))))

(defn- source-file?
  "Return true if `filename` is the name of a Clojure or Babashka file."
  [filename]
  (contains? #{"clj" "cljc" "bb"} (fs/extension filename)))

(defn- unreadable?
  "Return true if `finding` shows that clj-kondo could not read a source file."
  [{:keys [filename] :as finding}]
  (case (:type finding)
    :file   true
    :syntax (source-file? filename)
    false))

(defn- test-definitions
  "Return the definitions of tests in `analysis`.

   For a test in a `.cljc` file, the analysis also has a ClojureScript definition,
   which has a different `:defined-by->lint-as`."
  [analysis]
  (into []
        (filter #(contains? '#{clojure.test/deftest clojure.test/deftest-}
                            (:defined-by->lint-as %)))
        (:var-definitions analysis)))

;;; Findings

(defn- check-file
  "Return the findings for the file `filename` in `dir`, which has `tests`."
  [dir filename tests]
  (into []
        (map #(assoc % :filename filename))
        (intention-comment/findings (slurp (fs/file (path-in dir filename))) tests)))

(defn- with-level
  "Add the level that `linters` gives to `finding`."
  [linters finding]
  (assoc finding :level (get-in linters [(:type finding) :level])))

(defn findings
  "Return the findings for `:paths`, in order of location.

   A finding is a map with `:filename`, `:row`, `:col`, `:type`, `:level` and
   `:message`. Include the findings of clj-kondo for files that it cannot read,
   because there is no check of these files.

   The options are:
   - `:paths`, the files and directories to check
   - `:dir`, optional, the directory that contains the paths
   - `:linters`, optional, changes to `default-linters`"
  [{:keys [dir paths linters] :or {dir "."}}]
  (let [analysed    (analyse dir paths)
        unreadable  (into [] (filter unreadable?) (:findings analysed))
        skip-file?  (into #{} (map :filename) unreadable)
        all-linters (merge default-linters linters)]
    (->> (group-by :filename (test-definitions (:analysis analysed)))
         (into unreadable
               (comp (remove (comp skip-file? key))
                     (mapcat (fn [[filename tests]]
                               (check-file dir filename tests)))
                     (map #(with-level all-linters %))
                     (remove #(= :off (:level %)))))
         (sort-by (juxt :filename :row :col :type)))))

;;; Task

(defn- finding-line
  "Return the text that shows `finding` to a person."
  [{:keys [filename row col level message] :as finding}]
  (str filename ":" row ":" col ": " (name level) ": " message
       " [" (:type finding) "]"))

(defn- exit-code
  "Return the exit code for `counts`, a map from level to number of findings.

   The codes are the same as those of clj-kondo."
  [counts]
  (cond
    (:error counts)   3
    (:warning counts) 2
    :else             0))

(defn- check-paths
  "Write the findings for `paths` and a summary, and return the exit code."
  [paths linters]
  (let [found  (findings {:paths paths :linters linters})
        counts (frequencies (eduction (map :level) found))]
    (run! (comp println finding-line) found)
    (println (str "errors: " (:error counts 0)
                  ", warnings: " (:warning counts 0)))
    (exit-code counts)))

(defn- run-task
  "Check the paths in `args`, or the default paths, and return the exit code."
  [args {:keys [default-paths linters] :or {default-paths built-in-paths}}]
  (let [option (some #(when (str/starts-with? % "-") %) args)
        paths  (or (seq args) (seq (eduction (filter fs/exists?) default-paths)))]
    (cond
      option      (binding [*out* *err*]
                    (println (str "Invalid argument: " option))
                    1)
      (nil? paths) (do (println "No paths to check.")
                       0)
      :else       (check-paths paths linters))))

(defn run
  "Check source files as a Babashka task, and exit.

   The arguments on the command line are paths, which replace the default paths.
   Exit with 0 if there are no findings, 2 for warnings and 3 for errors.

   The options are:
   - `:default-paths`, the paths to check, `[\"src\" \"test\"]` if absent. Ignore
     the paths that do not exist
   - `:linters`, changes to `default-linters`"
  ([] (run {}))
  ([options]
   (System/exit (run-task *command-line-args* options))))
