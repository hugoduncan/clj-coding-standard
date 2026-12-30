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
          (is (= 7 (count lines)))
          (is (= (str "test/missing_intention_comment/failing_test.clj:6:12: "
                      "error: Give the intention of the test in a comment "
                      "before its first form. "
                      "[:clj-standards/missing-intention-comment]")
                 (nth lines 3)))
          (is (= "errors: 6, warnings: 0" (peek lines))))))))

(deftest source-lint-without-violations-succeeds
  ;; A project that obeys the rules must pass its commit hook.
  (testing "source-lint in a project without violations exits with 0"
    (with-consumer-project [project-dir {:example-dir passing-example}]
      (is (= {:exit 0 :out "errors: 0, warnings: 0\n" :err ""}
             (run-source-lint project-dir {}))))))

(deftest source-lint-options-change-the-level-of-a-check
  ;; D6 lets a project turn off each check, and D12 puts the option in the task.
  (with-consumer-project [project-dir {:example-dir failing-example}]
    (let [exit-at-level
          (fn [level]
            (:exit (run-source-lint
                    project-dir
                    {:linters {:clj-standards/missing-intention-comment
                               {:level level}}})))]
      (testing "the level :off removes the findings"
        (is (= 0 (exit-at-level :off))))
      (testing "the level :warning gives the exit code for warnings"
        (is (= 2 (exit-at-level :warning)))))))

(deftest source-lint-options-turn-off-each-check-independently
  ;; D6 lets a project turn off one check and keep the others. The example for a
  ;; check has the same name as the check.
  (doseq [linter (keys source-lint/default-linters)]
    (with-consumer-project [project-dir {:example-dir (str "corpus/"
                                                           (name linter))}]
      (let [reported (fn [linters]
                       (into #{}
                             (map :type)
                             (source-lint/findings {:dir     project-dir
                                                    :paths   ["."]
                                                    :linters linters})))
            others   (dissoc source-lint/default-linters linter)]
        (testing (str linter " reports findings by default")
          (is (= #{linter} (reported {}))))
        (testing (str linter " reports findings when the other checks are off")
          (is (= #{linter} (reported (update-vals others
                                                  (constantly {:level :off}))))))
        (testing (str linter " reports no findings when it is off")
          (is (= #{} (reported {linter {:level :off}}))))))))

(deftest source-lint-examines-only-the-selected-paths
  ;; A person can examine one file, and a project can have other directories.
  (with-consumer-project [project-dir {:example-dir failing-example}]
    (let [script  "test/missing_intention_comment/failing_script_test.bb"
          summary (fn [result] (peek (str/split-lines (:out result))))]
      (testing "paths on the command line replace the default paths"
        (is (= "errors: 1, warnings: 0"
               (summary (run-source-lint project-dir {} script)))))
      (testing "a path can be absolute, for a tool that gives such paths"
        (is (= "errors: 6, warnings: 0"
               (summary (run-source-lint project-dir {}
                                         (str (fs/path project-dir "test")))))))
      (testing "the option :default-paths replaces the built-in paths"
        (is (= "errors: 1, warnings: 0"
               (summary (run-source-lint project-dir {:default-paths [script]})))))
      (testing "a project without the default paths has nothing to check"
        (is (= {:exit 0 :out "No paths to check.\n" :err ""}
               (run-source-lint project-dir {:default-paths ["absent"]})))))))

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
