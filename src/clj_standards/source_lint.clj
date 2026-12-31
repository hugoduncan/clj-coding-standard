(ns clj-standards.source-lint
  "Check the rules that clj-kondo cannot check, about prose, locals and whole files.

   clj-kondo gives the locations of the forms and the scopes of the locals, so that
   this checker does not resolve symbols. Other checks read the source with
   rewrite-clj. Vale checks the prose."
  (:require
   [babashka.fs :as fs]
   [babashka.pods :as pods]
   [clj-standards.source-lint.configuration :as configuration]
   [clj-standards.source-lint.decorated-comment :as decorated-comment]
   [clj-standards.source-lint.files :as files]
   [clj-standards.source-lint.ignore-hint :as ignore-hint]
   [clj-standards.source-lint.intention-comment :as intention-comment]
   [clj-standards.source-lint.long-file :as long-file]
   [clj-standards.source-lint.prose :as prose]
   [clj-standards.source-lint.shadowed-local :as shadowed-local]
   [clj-standards.source-lint.vale :as vale]
   [clojure.string :as str]
   [rewrite-clj.parser :as parser]))

(def default-linters
  "Default configuration of each check, in the shape of a clj-kondo `:linters` map.

   A project changes it in its clj-kondo configuration."
  {:clj-standards/contraction               {:level :error}
   :clj-standards/decorated-comment         {:level :error}
   :clj-standards/long-file                 {:level :error}
   :clj-standards/long-sentence             {:level :error}
   :clj-standards/missing-intention-comment {:level :error}
   :clj-standards/semicolon                 {:level :error}
   :clj-standards/shadowed-local            {:level :error}
   :clj-standards/unapproved-word           {:level :error}})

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
                         :namespace-usages      true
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

(defn- report
  "Return a transducer that completes findings for the file `filename`.

   Add the level from `config`, and remove the findings that a hint in `root` or the
   configuration disables. `namespaces` are the definitions in the file."
  [config filename root namespaces]
  (let [file-hints (ignore-hint/hints root)
        level      (fn [{:keys [row] :as finding}]
                     (configuration/level default-linters
                                          config
                                          (or (namespace-at namespaces row)
                                              {:filename filename})
                                          (:type finding)))]
    (comp (remove #(ignore-hint/ignored? file-hints %))
          (map #(assoc % :filename filename :level (level %)))
          (remove #(= :off (:level %))))))

(defn- prose-to-check
  "Return the paragraphs in `root` for which a prose linter is on, for `vale/findings`.

   `reported` is the transducer from `report`. The other arguments are as for
   `check-source`."
  [root reported filename {:keys [namespaces definitions test-usages]}]
  (let [checked? (fn [[{:keys [row col]}]]
                   (seq (into []
                              (comp (map #(hash-map :type % :row row :col col)) reported)
                              vale/linters)))]
    (into []
          (comp (filter checked?)
                (map #(hash-map :filename filename :lines %)))
          (prose/paragraphs root (into namespaces definitions) test-usages))))

(defn- check-source
  "Return the result for the file `filename`, as `check-file` describes."
  [config filename {:keys [tests namespaces locals usages] :as data}]
  (let [content  (slurp filename)
        root     (parser/parse-string-all content)
        reported (report config filename root namespaces)]
    {:findings   (into []
                       (comp cat reported)
                       [(decorated-comment/findings root)
                        (intention-comment/findings root tests)
                        (long-file/findings root content)
                        (shadowed-local/findings locals usages)])
     :paragraphs (prose-to-check root reported filename data)
     :reported   reported}))

(defn- check-file
  "Return the result of the checks for the file `filename`, except those of Vale.

   The keys of the result are:
   - `:findings`, which include `:input-errors`
   - `:paragraphs`, the prose that Vale must check
   - `:reported`, a transducer that completes the findings of Vale

   If the checks cannot read the file, always return an error. The data of clj-kondo
   for the file is a map with these keys, each of which can be absent:
   - `:input-errors`, the findings for a file that clj-kondo could not read fully
   - `:tests`, `:definitions` and `:namespaces`, the definitions in the file
   - `:test-usages`, the usages of `clojure.test`
   - `:locals` and `:usages`, the locals in the file and their usages"
  [config filename {:keys [input-errors] :as data}]
  (let [unreadable-result
        (fn [throwable]
          {:findings (if (some #(= :error (:level %)) input-errors)
                       input-errors
                       (conj (vec input-errors) (unreadable filename throwable)))})]
    (try
      (update (check-source config filename data) :findings into input-errors)
      (catch Exception e
        (unreadable-result e))
      ;; Forms with too many levels cause this error, which is not an exception.
      (catch StackOverflowError e
        (unreadable-result e)))))

(defn- file-data
  "Return the data that the checks use from `analysed`, a result of clj-kondo.

   The value of each key is a map from the name of a file, in `names`, to its items."
  [names {:keys [analysis findings]}]
  (update-vals
   {:input-errors (eduction (filter input-error?) findings)
    :tests        (eduction (filter test-definition?) (:var-definitions analysis))
    :definitions  (:var-definitions analysis)
    :namespaces   (sort-by :row (:namespace-definitions analysis))
    :test-usages  (eduction (filter #(contains? '#{clojure.test cljs.test} (:to %)))
                            (:namespace-usages analysis))
    :locals       (:locals analysis)
    :usages       (:local-usages analysis)}
   #(by-filename names %)))

(def ^:private no-vale-warning
  "Warning for a computer without Vale."
  (str "The prose has no check, because Vale is not on the PATH. "
       "Install it from https://vale.sh"))

(defn check
  "Check `:paths`, and return a map with `:findings` and `:warnings`.

   The findings are in order of location. A finding is a map with `:filename`, `:row`,
   `:col`, `:type`, `:level` and `:message`. Include the errors that prevent clj-kondo
   from reading a file fully, because the checks of such a file can be incomplete. Also
   include a finding for each of `:paths` that the checker cannot check.

   The warnings are messages about checks that the computer cannot do. If Vale is not
   available, there are no findings for prose.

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

        {:keys [config] :as analysed} (run-clj-kondo lint-paths config-dir)

        names      (into {} (map (juxt files/real-path identity)) filenames)
        data       (file-data names analysed)
        results    (into []
                         (pmap (fn [filename]
                                 (check-file config
                                             filename
                                             (update-vals data #(get % filename))))
                               filenames))
        paragraphs (into [] (mapcat :paragraphs) results)
        vale       (when (seq paragraphs) (vale/command))
        by-file    (when vale (group-by :filename (vale/findings vale paragraphs)))]
    {:findings (->> (mapv (fn [filename {:keys [findings reported]}]
                            (if-let [found (get by-file filename)]
                              (into findings reported found)
                              findings))
                          filenames
                          results)
                    (into (mapv (fn [[path message]] (unchecked path {} message))
                                problems)
                          cat)
                    (sort-by (juxt :filename :row :col :type)))
     :warnings (if (and (seq paragraphs) (nil? vale)) [no-vale-warning] [])}))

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
  "Write the findings for `paths` and a summary, and return the exit code.

   Write the warnings to the standard error stream. They do not change the exit code."
  [paths]
  (let [{:keys [findings warnings]} (check {:paths paths})

        counts (frequencies (eduction (map :level) findings))]
    (binding [*out* *err*]
      (run! #(println (str "Warning: " %)) warnings))
    (run! (comp println finding-line) findings)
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
   warnings and 3 for errors. If Vale is not available, skip the check of prose and
   write a warning, which does not change the exit code.

   The clj-kondo configuration and ignore hints of the project also apply to the
   linters of this checker.

   The option is `:default-paths`, the paths to check, `[\"src\" \"test\"]` if
   absent. Ignore the paths that do not exist."
  ([] (run {}))
  ([options]
   (System/exit (run-task *command-line-args* options))))
