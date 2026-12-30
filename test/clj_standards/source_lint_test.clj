(ns clj-standards.source-lint-test
  "Tests of the `source-lint` task in a project that installs it."
  (:require
   [babashka.fs :as fs]
   [babashka.process :as process]
   [clj-standards.consumer-project :refer [with-consumer-project]]
   [clj-standards.source-lint :as source-lint]
   [clojure.string :as str]
   [clojure.test :refer [deftest is testing]]))

(def ^:private failing-example
  "Example project with findings of the source checker."
  "corpus/missing-intention-comment")

(def ^:private passing-example
  "Example project without tests, thus without findings of the source checker."
  "corpus/defmulti")

(defn- install-task!
  "Register `source-lint` in the `bb.edn` file of `project-dir`.

   `task-options` is the argument of the task."
  [project-dir task-options]
  (spit (fs/file project-dir "bb.edn")
        (pr-str
         {:deps  {'io.github.hugoduncan/clj-coding-standard
                  {:local/root (str (fs/absolutize "."))}}
          :tasks {'source-lint
                  {:requires '([clj-standards.source-lint :as source-lint])
                   :task     (list 'source-lint/run task-options)}}})))

(defn- run-source-lint
  "Install the task in `project-dir`, run it and return `:exit`, `:out` and `:err`.

   `args` are the arguments on the command line."
  [project-dir task-options & args]
  (install-task! project-dir task-options)
  (select-keys (apply process/shell
                      {:dir      (str project-dir)
                       :out      :string
                       :err      :string
                       :continue true}
                      "bb" "source-lint" args)
               [:exit :out :err]))

(deftest source-lint-reports-each-finding-and-fails
  ;; A commit hook needs the exit code. A person or an agent needs the location,
  ;; the correction, and the rule identifier for an opt-out.
  (testing "source-lint in a project with violations"
    (with-consumer-project [project-dir {:example-dir failing-example}]
      (let [{:keys [exit out]} (run-source-lint project-dir {})
            lines              (str/split-lines out)]
        (testing "exits with the code for errors"
          (is (= 3 exit)))
        (testing "writes one line for each finding, and a summary"
          (is (= 8 (count lines)))
          (is (= (str "test/missing_intention_comment/failing_test.clj:6:12: "
                      "error: Give the intention of the test in a comment "
                      "before its first form. "
                      "[:clj-standards/missing-intention-comment]")
                 (nth lines 3)))
          (is (= "errors: 7, warnings: 0" (peek lines))))))))

(deftest source-lint-without-violations-succeeds
  ;; A project that obeys the rules must pass its commit hook.
  (testing "source-lint in a project without violations exits with 0"
    (with-consumer-project [project-dir {:example-dir passing-example}]
      (is (= {:exit 0 :out "errors: 0, warnings: 0\n" :err ""}
             (run-source-lint project-dir {}))))))

;;; Configuration

(defn- configured-findings
  "Return the findings, as pairs of type and level, for a file with violations.

   The file is a long test with one violation of each check. The options are:
   - `:local-config`, the clj-kondo configuration of the project
   - `:ns-metadata`, text of the attribute map of the namespace
   - `:hint`, text before the namespace, and before the comment and the test"
  [{:keys [local-config ns-metadata hint]}]
  (with-consumer-project [project-dir {:example-dir  passing-example
                                       :local-config local-config}]
    (let [file (fs/file project-dir "test" "example" "word_test.clj")]
      (fs/create-dirs (fs/parent file))
      (spit file
            (str hint
                 "\n(ns example.word-test " ns-metadata
                 " (:require [clojure.test :as t]))\n"
                 hint
                 "\n;; ----\n"
                 "(t/deftest a (t/testing \"a\" (t/is (= 1 1))))\n"
                 (str/join (repeat 800 "\n"))))
      (into #{}
            (map (juxt :type :level))
            (source-lint/findings
             {:paths      [(str file)]
              :config-dir (str (fs/path project-dir ".clj-kondo"))})))))

(def ^:private default-findings
  "Findings of the example file when a project changes nothing."
  #{[:clj-standards/decorated-comment :error]
    [:clj-standards/long-file :error]
    [:clj-standards/missing-intention-comment :error]})

(deftest each-clj-kondo-mechanism-disables-only-the-specified-check
  ;; D13: an author disables a source check in the same way as a clj-kondo linter,
  ;; and D6 requires that the other checks stay on.
  (testing "without configuration, the file has a finding of each check"
    (is (= default-findings (configured-findings {})))
    (is (= (into #{} (map key) source-lint/default-linters)
           (into #{} (map first) default-findings))))
  (doseq [linter       (keys source-lint/default-linters)
          :let         [off {:linters {linter {:level :off}}}]
          [label options]
          {":linters in the project"
           {:local-config off}
           ":ignore in the project"
           {:local-config {:ignore [linter]}}
           ":config-in-ns for the namespace"
           {:local-config {:config-in-ns {'example.word-test off}}}
           ":ignore in :config-in-ns"
           {:local-config {:config-in-ns {'example.word-test {:ignore [linter]}}}}
           "a group of namespaces by name"
           {:local-config {:ns-groups    [{:name 'examples :pattern "^example\\."}]
                           :config-in-ns {'examples off}}}
           "a group of namespaces by file"
           {:local-config {:ns-groups    [{:name             'words
                                           :filename-pattern "word_test"}]
                           :config-in-ns {'words off}}}
           "configuration in the metadata of the namespace"
           {:ns-metadata (str "{:clj-kondo/config '" (pr-str off) "}")}
           ":clj-kondo/ignore in the metadata of the namespace"
           {:ns-metadata (str "{:clj-kondo/ignore [" linter "]}")}
           "a hint before the form"
           {:hint (str "#_{:clj-kondo/ignore [" linter "]}")}}]
    (testing (str label " disables only " linter)
      (is (= (disj default-findings [linter :error])
             (configured-findings options))))))

(deftest clj-kondo-mechanisms-without-linter-names-disable-all-checks
  ;; clj-kondo permits this notation, and a source check must not be different.
  (doseq [[label options]
          {":ignore in the project" {:local-config {:ignore true}}
           "the metadata of the namespace"
           {:ns-metadata "{:clj-kondo/ignore true}"}
           "a hint before the form"  {:hint "#_:clj-kondo/ignore"}
           ":exclude-files"          {:local-config {:exclude-files "word_test"}}}]
    (testing (str label " disables all checks")
      (is (= #{} (configured-findings options))))))

(deftest configuration-for-a-namespace-has-priority-over-the-project
  ;; A project can turn off a check, and then correct one namespace at a time.
  (testing "a level for a namespace replaces the level of the project"
    (let [at-level (fn [level]
                     {:linters {:clj-standards/decorated-comment {:level level}}})]
      (is (= (conj (disj default-findings
                         [:clj-standards/decorated-comment :error])
                   [:clj-standards/decorated-comment :warning])
             (configured-findings
              {:local-config (assoc (at-level :off)
                                    :config-in-ns
                                    {'example.word-test (at-level :warning)})}))))))

(deftest configuration-for-another-namespace-has-no-effect
  ;; An opt-out must stay as narrow as its author wrote it.
  (testing "configuration of a different namespace and group changes nothing"
    (is (= default-findings
           (configured-findings
            {:local-config {:ns-groups    [{:name 'others :pattern "^other"}]
                            :config-in-ns {'other.word-test {:ignore true}
                                           'others          {:ignore true}}}})))))

(deftest source-lint-exit-code-obeys-the-configured-level
  ;; D6 uses the exit code to stop a commit.
  (doseq [[level exit-code] {:off 0 :info 0 :warning 2 :error 3}]
    (testing (str "the level " level " gives the exit code " exit-code)
      (with-consumer-project
        [project-dir {:example-dir  failing-example
                      :local-config {:linters
                                     {:clj-standards/missing-intention-comment
                                      {:level level}}}}]
        (is (= exit-code (:exit (run-source-lint project-dir {}))))))))

;;; Long files

(defn- long-file-locations
  "Return the `[row col]` of each long-file finding in a file with `content`.

   `filename` is the name of the file, and `local-config` is the clj-kondo
   configuration of the project."
  [filename content local-config]
  (with-consumer-project [project-dir {:example-dir  passing-example
                                       :local-config local-config}]
    (let [file (fs/file project-dir "src" filename)]
      (spit file content)
      (into []
            (comp (filter #(= :clj-standards/long-file (:type %)))
                  (map (juxt :row :col)))
            (source-lint/findings
             {:paths      [(str file)]
              :config-dir (str (fs/path project-dir ".clj-kondo"))})))))

(def ^:private blank-lines
  "Text that makes each file longer than the limit."
  (str/join (repeat 800 "\n")))

(deftest long-file-finding-is-at-the-first-form
  ;; The location controls which hints apply. A hint for one form must not permit
  ;; a long file, and a script without a namespace must also have a location.
  (doseq [[label expected filename content]
          [["the ns form after a comment" [[2 1]] "a.clj"
            (str ";; Licence\n(ns a)" blank-lines)]
           ["the first form of a script" [[3 1]] "a.bb"
            (str "#!/usr/bin/env bb\n\n(println 1)" blank-lines)]
           ["the first line without forms" [[1 1]] "a.clj"
            (str ";; Empty\n" blank-lines)]
           ["the ns form, if the last line has no newline" [[1 1]] "a.clj"
            (str "(ns a)" blank-lines ";; End")]
           ["the ns form, despite a hint for the last form" [[1 1]] "a.clj"
            (str "(ns a)" blank-lines "#_:clj-kondo/ignore\n(def b 1)")]]]
    (testing (str "a long file has one finding at " label)
      (is (= expected (long-file-locations filename content {}))))))

(deftest long-file-permits-an-excluded-file
  ;; Some files cannot be split, such as generated data. The author needs an
  ;; opt-out for one file or a group of files.
  (doseq [[label filename content local-config]
          [["a hint before the ns form" "a.clj"
            (str ";; Data\n#_{:clj-kondo/ignore [:clj-standards/long-file]}\n(ns a)"
                 blank-lines)
            {}]
           ["a hint before the first form of a script" "a.bb"
            (str "#!/usr/bin/env bb\n"
                 "#_{:clj-kondo/ignore [:clj-standards/long-file]}\n(println 1)"
                 blank-lines)
            {}]
           ["a group by file, for a script without a namespace" "a.bb"
            (str "(println 1)" blank-lines)
            {:ns-groups    [{:name 'long-files :filename-pattern "src/a\\.bb$"}]
             :config-in-ns {'long-files
                            {:linters {:clj-standards/long-file {:level :off}}}}}]]]
    (testing (str label " permits a long file")
      (is (= [] (long-file-locations filename content local-config))))))

;;; Input

(deftest source-lint-examines-only-the-selected-paths
  ;; A person can examine one file, and a project can have other directories.
  (with-consumer-project [project-dir {:example-dir failing-example}]
    (let [script  "test/missing_intention_comment/failing_script_test.bb"
          summary (fn [result] (peek (str/split-lines (:out result))))]
      (testing "paths on the command line replace the default paths"
        (is (= "errors: 1, warnings: 0"
               (summary (run-source-lint project-dir {} script)))))
      (testing "the notation of a path does not change the findings"
        (doseq [paths [["."] ["./test"] ["test/"] ["test/../test"]
                       ["test" "./test" script]]]
          (testing (str "for " paths)
            (is (= (:out (run-source-lint project-dir {}))
                   (:out (apply run-source-lint project-dir {} paths)))))))
      (testing "a path can be absolute, for a tool that gives such paths"
        (is (= "errors: 7, warnings: 0"
               (summary (run-source-lint project-dir {}
                                         (str (fs/path project-dir "test")))))))
      (testing "the option :default-paths replaces the built-in paths"
        (is (= "errors: 1, warnings: 0"
               (summary (run-source-lint project-dir {:default-paths [script]})))))
      (testing "a project without the default paths has nothing to check"
        (is (= {:exit 0 :out "No paths to check.\n" :err ""}
               (run-source-lint project-dir {:default-paths ["absent"]})))))))

(deftest source-lint-examines-each-file-once-at-any-depth
  ;; The checker gives clj-kondo the directories that contain files, which can be in
  ;; each other. A file must not be absent from the result, or be there two times.
  (with-consumer-project [project-dir {:example-dir passing-example}]
    (let [filenames ["root_test.clj" "test/a_test.clj" "test/b/c/d_test.clj"
                     "test/b/c/script_test.bb"]]
      (doseq [filename filenames
              :let     [file (fs/file project-dir filename)]]
        (fs/create-dirs (fs/parent file))
        (spit file (str "(ns example (:require [clojure.test :as t]))\n"
                        "(t/deftest a (t/is (= 1 1)))\n")))
      (testing "the current directory gives one finding for each file"
        (let [lines (str/split-lines (:out (run-source-lint project-dir {} ".")))]
          (is (= filenames
                 (into [] (map #(first (str/split % #":"))) (pop lines)))))))))

(deftest source-lint-does-not-examine-the-siblings-of-a-selected-file
  ;; A person who corrects one file must not get the errors of other files.
  (with-consumer-project [project-dir {:example-dir passing-example}]
    (spit (fs/file project-dir "src" "broken.clj") "(ns broken")
    (spit (fs/file project-dir "src" "selected.clj") "(ns selected)\n")
    (testing "a syntax error in a sibling file has no effect"
      (is (= {:exit 0 :out "errors: 0, warnings: 0\n" :err ""}
             (run-source-lint project-dir {} "src/selected.clj"))))))

(deftest source-lint-succeeds-for-a-directory-without-source-files
  ;; A new project can have an empty source directory.
  (with-consumer-project [project-dir {:example-dir passing-example}]
    (fs/create-dirs (fs/path project-dir "empty"))
    (testing "an empty directory has no findings"
      (is (= {:exit 0 :out "errors: 0, warnings: 0\n" :err ""}
             (run-source-lint project-dir {} "empty"))))))

(deftest source-lint-fails-for-input-that-it-cannot-check
  ;; If the checker ignored this input, a project would pass without a check.
  (with-consumer-project [project-dir {:example-dir passing-example}]
    (testing "a file with a syntax error gives an error"
      (spit (fs/file project-dir "src" "broken.clj") "(ns broken")
      (let [{:keys [exit out]} (run-source-lint project-dir {})]
        (is (= 3 exit))
        (is (str/includes? out "src/broken.clj:1:1: error: "))))
    (testing "a path that does not exist gives an error"
      (let [{:keys [exit out]} (run-source-lint project-dir {} "absent")]
        (is (= 3 exit))
        (is (str/includes? out "absent:0:0: error: "))))
    (testing "an option is not a path"
      (is (= {:exit 1 :out "" :err "Invalid argument: --fix\n"}
             (run-source-lint project-dir {} "--fix"))))))
