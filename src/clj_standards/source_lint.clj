(ns clj-standards.source-lint
  "Check the rules that clj-kondo cannot check, about comments, locals and whole files.

   clj-kondo gives the locations of the forms and the scopes of the locals, so that
   this checker does not resolve symbols. Other checks read the source with
   rewrite-clj."
  (:require
   [babashka.fs :as fs]
   [babashka.pods :as pods]
   [clj-standards.source-lint.configuration :as configuration]
   [clj-standards.source-lint.decorated-comment :as decorated-comment]
   [clj-standards.source-lint.files :as files]
   [clj-standards.source-lint.ignore-hint :as ignore-hint]
   [clj-standards.source-lint.intention-comment :as intention-comment]
   [clj-standards.source-lint.long-file :as long-file]
   [clj-standards.source-lint.shadowed-local :as shadowed-local]
   [clojure.string :as str]
   [rewrite-clj.parser :as parser]))

(def default-linters
  "Default configuration of each check, in the shape of a clj-kondo `:linters` map.

   A project changes it in its clj-kondo configuration."
  {:clj-standards/decorated-comment         {:level :error}
   :clj-standards/long-file                 {:level :error}
   :clj-standards/missing-intention-comment {:level :error}
   :clj-standards/shadowed-local            {:level :error}})

(def ^:private built-in-paths
  "Paths to check if the project and the command line give none."
  ["src" "test"])

;;; Analysis

(def ^:private pod
  "The clj-kondo command as a Babashka pod, which starts at the first use.

   The pod returns the configuration that clj-kondo used. The command cannot."
  (delay (pods/load-pod "clj-kondo")))

(defn- run-clj-kondo
  "Run clj-kondo on `lint-paths` and return its result.

   The `:config` in the result is the configuration after all merges. `config-dir` is
   the directory with the configuration, or nil to let clj-kondo find it."
  [lint-paths config-dir]
  (pods/invoke
   (:pod/id @pod)
   'pod.borkdude.clj-kondo/run!
   [(cond-> {:lint     lint-paths
             :parallel true
             :repro    true
             :config   {;; For a symbol such as `a/`, the pod cannot return the
                        ;; finding of this linter, and then returns no findings.
                        :linters {:unresolved-namespace {:level :off}}
                        :analysis
                        {:locals                true
                         :var-definitions       true
                         ;; clj-kondo returns the usages by default. We do not read
                         ;; them, and their transfer is slow in a large project.
                         :var-usages            false
                         :namespace-definitions {:meta [:clj-kondo/config
                                                        :clj-kondo/ignore]}}}}
      config-dir (assoc :config-dir config-dir))]))

(defn- by-filename
  "Return `items`, findings or analysis data, in a map by the selected name of the file.

   `names` is a map from the real path of each selected file to this name. Ignore the
   items for other files, which clj-kondo can also read in a directory."
  [names items]
  (into {}
        ;; Group the items first, because it is slow to find the real path of each item.
        (keep (fn [[filename file-items]]
                (when-let [selected (get names (files/real-path filename))]
                  [selected (mapv #(assoc % :filename selected) file-items)])))
        (group-by :filename items)))

(defn- input-error?
  "Return true if `finding` shows that clj-kondo could not read all of a file."
  [finding]
  (contains? #{:file :syntax} (:type finding)))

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
   has the `:row` and `:col`, or is empty if they are not known."
  [filename {:keys [row col] :or {row 0 col 0}} message]
  {:filename filename :row row :col col :type :file :level :error :message message})

(defn- unreadable
  "Return a finding for the file `filename`, in which a check threw `throwable`."
  [filename throwable]
  (let [{:keys [line] :as data} (ex-data throwable)]
    (unchecked filename
               ;; Some errors of the reader have a `:line` in place of a `:row`.
               (cond-> data line (assoc :row line))
               (str "Correct the file, because the checker cannot read it: "
                    (or (ex-message throwable) (class throwable))))))

(defn- check-source
  "Return the findings of all the checks for the file `filename`.

   The levels come from `config`. The other argument is the analysis data for the file,
   as `check-file` describes."
  [config filename {:keys [tests namespaces locals usages]}]
  (let [content    (slurp filename)
        root       (parser/parse-string-all content)
        file-hints (ignore-hint/hints root)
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
           (long-file/findings root content)
           (shadowed-local/findings locals usages)])))

(defn- check-file
  "Return `:input-errors` and the findings of the checks for the file `filename`.

   If the checks cannot read the file, always return an error. The data of clj-kondo
   for the file is a map with these keys, each of which can be absent:
   - `:input-errors`, the findings for a file that clj-kondo could not read fully
   - `:tests` and `:namespaces`, the definitions in the file
   - `:locals` and `:usages`, the locals in the file and their usages"
  [config filename {:keys [input-errors] :as data}]
  (let [unreadable-findings
        (fn [throwable]
          (if (some #(= :error (:level %)) input-errors)
            input-errors
            (conj (vec input-errors) (unreadable filename throwable))))]
    (try
      (into (vec input-errors) (check-source config filename data))
      (catch Exception e
        (unreadable-findings e))
      ;; Forms with too many levels cause this error, which is not an exception.
      (catch StackOverflowError e
        (unreadable-findings e)))))

(defn findings
  "Return the findings for `:paths`, in order of location.

   A finding is a map with `:filename`, `:row`, `:col`, `:type`, `:level` and
   `:message`. Include the errors that prevent clj-kondo from reading a file fully,
   because the checks of such a file can be incomplete. Also include a finding for
   each of `:paths` that the checker cannot check.

   clj-kondo stores the syntax that macros declare in the configuration directory,
   and uses it in other files from the next run. Thus the first run can miss the
   tests that a macro of the project defines.

   The options are:
   - `:paths`, the files and directories to check
   - `:config-dir`, optional, the directory with the clj-kondo configuration. If
     absent, clj-kondo finds the directory `.clj-kondo` of the project"
  [{:keys [paths config-dir]}]
  (let [;; The selection needs `:exclude-files` before clj-kondo reads the files.
        {:keys [filenames lint-paths problems]}
        (files/select (:config (run-clj-kondo [] config-dir)) paths)

        {:keys [analysis config] :as analysed} (run-clj-kondo lint-paths config-dir)
        names (into {} (map (juxt files/real-path identity)) filenames)
        data  (update-vals
               {:input-errors (eduction (filter input-error?) (:findings analysed))
                :tests        (eduction (filter test-definition?)
                                        (:var-definitions analysis))
                :namespaces   (sort-by :row (:namespace-definitions analysis))
                :locals       (:locals analysis)
                :usages       (:local-usages analysis)}
               #(by-filename names %))]
    (->> filenames
         (pmap (fn [filename]
                 (check-file config filename (update-vals data #(get % filename)))))
         (into (mapv (fn [[path message]] (unchecked path {} message)) problems)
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
