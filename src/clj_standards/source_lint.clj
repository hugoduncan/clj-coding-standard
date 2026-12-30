(ns clj-standards.source-lint
  "Check the rules that clj-kondo cannot check, about comments and whole files.

   clj-kondo gives the locations of the forms, so that this checker does not
   resolve symbols. The checks then read the source with rewrite-clj."
  (:require
   [babashka.fs :as fs]
   [babashka.pods :as pods]
   [clj-standards.source-lint.configuration :as configuration]
   [clj-standards.source-lint.decorated-comment :as decorated-comment]
   [clj-standards.source-lint.ignore-hint :as ignore-hint]
   [clj-standards.source-lint.intention-comment :as intention-comment]
   [clj-standards.source-lint.long-file :as long-file]
   [clojure.string :as str]
   [rewrite-clj.parser :as parser]))

(def default-linters
  "Default configuration of each check, in the shape of a clj-kondo `:linters` map.

   A project changes it in its clj-kondo configuration."
  {:clj-standards/decorated-comment         {:level :error}
   :clj-standards/long-file                 {:level :error}
   :clj-standards/missing-intention-comment {:level :error}})

(def ^:private built-in-paths
  "Paths to check if the project and the command line give none."
  ["src" "test"])

;;; Analysis

(def ^:private pod
  "The clj-kondo command as a Babashka pod, which starts at the first use.

   The pod returns the configuration that clj-kondo used. The command cannot."
  (delay (pods/load-pod "clj-kondo")))

(defn- source-file?
  "Return true if `filename` is the name of a Clojure or Babashka file."
  [filename]
  (contains? #{"clj" "cljc" "bb"} (fs/extension filename)))

(defn- normalized
  "Return `path` as a string that is the same for each notation of the path.

   clj-kondo and Babashka can give different names to a file, such as `./a.clj` and
   `a.clj`. Without this, the checker would not find the definitions of a file."
  [path]
  (str (fs/normalize path)))

(defn- by-filename
  "Return `items`, findings or definitions, in a map by their normalized filename."
  [items]
  (group-by :filename
            (eduction (map #(update % :filename normalized)) items)))

(defn- source-files
  "Return the normalized names of the source files that `paths` contain.

   Follow symbolic links to directories, as clj-kondo does."
  [paths]
  (into []
        (comp (mapcat #(if (fs/directory? %)
                         (fs/glob % "**.{clj,cljc,bb}" {:follow-links true})
                         [%]))
              (filter #(and (source-file? %) (fs/exists? %)))
              (map normalized)
              (distinct))
        paths))

(defn- paths-to-lint
  "Return the paths that make clj-kondo examine `paths` in parallel.

   One thread of clj-kondo examines all the files of a directory in `:lint`. Thus
   replace each directory with the directories in it that contain `files`, the
   source files. Put a directory before its parent, because clj-kondo gives a file
   to the first directory that contains it."
  [paths files]
  (let [other-paths (into [] (remove fs/directory?) paths)
        selected?   (into #{} (map normalized) other-paths)
        ;; The parent of a file in the current directory is the empty string, so
        ;; that it is last in this order.
        directories (into (sorted-set-by (comp - compare))
                          (comp (remove selected?)
                                (map (comp str fs/parent)))
                          files)]
    ;; clj-kondo does not examine `.bb` files in directories, and skips a file that
    ;; comes after its directory.
    (-> (filterv #(= "bb" (fs/extension %)) files)
        (into other-paths)
        (into (map #(if (= "" %) "." %)) directories))))

(defn- analyse
  "Return the `:findings`, `:analysis` and `:config` of clj-kondo for `paths`.

   `files` are the source files that the paths contain. `config-dir` is the
   directory with the configuration, or nil to let clj-kondo find it."
  [paths files config-dir]
  (pods/invoke
   (:pod/id @pod)
   'pod.borkdude.clj-kondo/run!
   [(cond-> {:lint     (paths-to-lint paths files)
             :parallel true
             :repro    true
             :config   {:analysis
                        {:var-definitions       true
                         ;; clj-kondo returns the usages by default. We do not read
                         ;; them, and their transfer is slow in a large project.
                         :var-usages            false
                         :namespace-definitions {:meta [:clj-kondo/config
                                                        :clj-kondo/ignore]}}}}
      config-dir (assoc :config-dir config-dir))]))

(defn- test-definition?
  "Return true if `definition` defines a test.

   For a test in a `.cljc` file, the analysis also has a ClojureScript definition. It
   usually has a different `:defined-by->lint-as`, but not if the project configures a
   macro with `:lint-as`."
  [definition]
  (contains? '#{clojure.test/deftest clojure.test/deftest-}
             (:defined-by->lint-as definition)))

;;; Findings

(defn- namespace-at
  "Return the definition in `namespaces` of the namespace that contains `row`.

   `namespaces` are the definitions in one file, in order of location. The first
   namespace also contains the comments above it."
  [namespaces row]
  (or (peek (into [] (take-while #(<= (:row %) row)) namespaces))
      (first namespaces)))

(defn- unchecked
  "Return a finding for the file or path `filename`, which the checker cannot check.

   The type is the one that clj-kondo uses for a file that it cannot read. `location`
   has the `:row` and `:col`, or is nil if they are not known."
  [filename location message]
  (merge {:filename filename :row 0 :col 0 :type :file :level :error :message message}
         (select-keys location [:row :col])))

(defn- path-problem
  "Return the message for a `path` that the checker cannot check, or nil."
  [path]
  (cond
    (not (fs/exists? path))
    "Give a path that exists."

    (not (or (fs/directory? path) (source-file? path)))
    "Give a directory, or a .clj, .cljc or .bb file."))

(defn- path-findings
  "Return a finding for each of `paths` that the checker cannot check."
  [paths]
  (into []
        (comp (map normalized)
              (distinct)
              (keep #(when-let [message (path-problem %)]
                       (unchecked % nil message))))
        paths))

(defn- read-source
  "Return the text of the file `filename` as `:content`, and its node as `:root`.

   If the file is not readable, return only `:problem`, a finding that tells why."
  [filename]
  (try
    (let [content (slurp filename)]
      {:content content :root (parser/parse-string-all content)})
    (catch Exception e
      {:problem (unchecked filename
                           (ex-data e)
                           (str "Correct the file, because the checker cannot read it: "
                                (ex-message e)))})))

(defn- check-source
  "Return the findings of all the checks for the file `filename`.

   `source` is the result of `read-source`. The levels come from `config`. `tests`
   and `namespaces` are the definitions in the file."
  [config filename {:keys [content root]} tests namespaces]
  (let [file-hints (ignore-hint/hints root)
        level      (fn [{:keys [row] :as finding}]
                     (configuration/level default-linters
                                          config
                                          (or (namespace-at namespaces row)
                                              {:filename filename})
                                          (:type finding)))]
    (into []
          (comp cat
                (remove #(ignore-hint/ignored? file-hints %))
                (map #(assoc % :filename filename :level (level %)))
                (remove #(= :off (:level %))))
          [(decorated-comment/findings root)
           (intention-comment/findings root tests)
           (long-file/findings root content)])))

(defn- check-file
  "Return `syntax-errors` and the findings of the checks for the file `filename`.

   `syntax-errors` are the findings of clj-kondo for the syntax of the file. If the
   file is not readable and there are none, return a finding that tells why."
  [config filename syntax-errors tests namespaces]
  (let [{:keys [problem] :as source} (read-source filename)]
    (cond
      (nil? problem)      (into (vec syntax-errors)
                                (check-source config filename source tests namespaces))
      (seq syntax-errors) syntax-errors
      :else               [problem])))

(defn findings
  "Return the findings for `:paths`, in order of location.

   A finding is a map with `:filename`, `:row`, `:col`, `:type`, `:level` and
   `:message`. Include the syntax errors that clj-kondo finds, because the checks of
   such a file can be incomplete. Also include a finding for each path that the
   checker cannot check.

   clj-kondo stores the syntax that macros declare in the configuration directory,
   and uses it in other files from the next run. Thus the first run can miss the
   tests that a macro of the project defines.

   The options are:
   - `:paths`, the files and directories to check
   - `:config-dir`, optional, the directory with the clj-kondo configuration. If
     absent, clj-kondo finds the directory `.clj-kondo` of the project"
  [{:keys [paths config-dir]}]
  (let [files         (source-files paths)
        {:keys [analysis config] :as analysed} (analyse paths files config-dir)
        excluded?     #(configuration/excluded-file? config %)
        syntax-errors (by-filename (eduction (filter #(= :syntax (:type %)))
                                             (:findings analysed)))
        tests         (by-filename (eduction (filter test-definition?)
                                             (:var-definitions analysis)))
        namespaces    (by-filename (sort-by :row (:namespace-definitions analysis)))]
    (->> (into [] (remove excluded?) files)
         (pmap #(check-file config % (get syntax-errors %) (get tests %)
                            (get namespaces %)))
         (into (into [] (remove (comp excluded? :filename)) (path-findings paths))
               cat)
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
  [paths]
  (let [found  (findings {:paths paths})
        counts (frequencies (eduction (map :level) found))]
    (run! (comp println finding-line) found)
    (println (str "errors: " (:error counts 0)
                  ", warnings: " (:warning counts 0)))
    (exit-code counts)))

(defn- run-task
  "Check the paths in `args`, or the default paths, and return the exit code."
  [args {:keys [default-paths] :or {default-paths built-in-paths}}]
  (let [option (some #(when (str/starts-with? % "-") %) args)
        paths  (or (seq args) (seq (eduction (filter fs/exists?) default-paths)))]
    (cond
      option      (binding [*out* *err*]
                    (println (str "Invalid argument: " option))
                    1)
      (nil? paths) (do (println "No paths to check.")
                       0)
      :else       (check-paths paths))))

(defn run
  "Check source files as a Babashka task, and exit.

   The arguments on the command line are paths, which replace the default paths.
   Exit with 0 if there are no findings, 1 for an option on the command line, 2 for
   warnings and 3 for errors.

   The clj-kondo configuration and ignore hints of the project also apply to the
   linters of this checker.

   The option is `:default-paths`, the paths to check, `[\"src\" \"test\"]` if
   absent. Ignore the paths that do not exist."
  ([] (run {}))
  ([options]
   (System/exit (run-task *command-line-args* options))))
