(ns clj-standards.linter-configuration-test
  "Tests of the shared checks on the example corpus."
  (:require
   [babashka.fs :as fs]
   [clj-standards.consumer-project :refer [lint shared-config-file
                                           with-consumer-project
                                           write-files!]]
   [clj-standards.source-lint :as source-lint]
   [clojure.edn :as edn]
   [clojure.test :refer [deftest is testing]]))

(def ^:private expected-file
  "Name of the file with the expected findings of an example project."
  "expected.edn")

(defn- example-dirs
  "Return the example projects in the corpus, in order of name."
  []
  (into []
        (filter fs/directory?)
        (sort-by str (fs/list-dir "corpus"))))

(defn- expected-findings
  "Return the expected findings of `example-dir`, by relative file path."
  [example-dir]
  (edn/read-string (slurp (fs/file example-dir expected-file))))

(defn- lint-example
  "Return the findings in a copy of `example-dir`, by relative file path."
  [example-dir]
  (with-consumer-project [project-dir {:example-dir example-dir}]
    (lint project-dir)))

;;; Configured rules

(defn- linter-rules
  "Return the rules in `linters`, a clj-kondo `:linters` map.

   A rule is a map of the properties that identify its findings. Linters for
   discouraged vars and methods have one rule for each message."
  [linters]
  (into #{}
        (mapcat (fn [[linter config]]
                  (if (contains? config :level)
                    [{:type linter :level (:level config)}]
                    (into []
                          (comp (filter map?)
                                (filter :message)
                                (map #(-> (select-keys % [:level :message])
                                          (assoc :type linter))))
                          (tree-seq map? vals config)))))
        linters))

(defn- configured-rules
  "Return the rules in `config`, including those for groups of namespaces."
  [config]
  (into (linter-rules (:linters config))
        (mapcat (comp linter-rules :linters))
        (vals (:config-in-ns config))))

(defn- custom-linters
  "Return the linters in `config` that come from the hooks of the standard.

   The corpus example for a custom linter has the same name as the linter."
  [config]
  (into []
        (filter #(= "clj-standards" (namespace %)))
        (keys (:linters config))))

(defn- demonstrates?
  "Return true if `finding` has all the properties of `rule`."
  [finding rule]
  (= rule (select-keys finding (keys rule))))

;;; Tests

(deftest each-example-reports-exactly-the-expected-findings
  ;; A consumer must see each violation at its location, and must not see
  ;; findings for permitted code.
  (testing "the standard"
    (doseq [[example-dir actual] (pmap (juxt identity lint-example) (example-dirs))
            :let                 [expected (expected-findings example-dir)]]
      (testing (str "has expected findings for each file of " example-dir)
        (is (= (set (keys expected)) (set (keys actual)))))
      ;; Compare one file at a time, so that a failure shows only that file.
      (doseq [[path file-findings] expected]
        (testing (str "reports the expected findings for " example-dir "/" path)
          (is (= file-findings (get actual path))))))))

(deftest each-configured-rule-has-a-failing-example
  ;; Without this test, a new rule could be added without an example, and
  ;; nothing would show that the rule works.
  (testing "the corpus"
    (let [findings (into []
                         (comp (map expected-findings) (mapcat vals) cat)
                         (example-dirs))
          rules    (into (configured-rules
                          (edn/read-string (slurp shared-config-file)))
                         (linter-rules source-lint/default-linters))]
      (testing "has rules to demonstrate"
        (is (seq rules)))
      (doseq [rule rules]
        (testing (str "has a failing example for " rule)
          (is (some #(demonstrates? % rule) findings)))))))

(deftest clj-kondo-permits-a-hint-for-each-source-check
  ;; clj-kondo does not do these checks, so it would report that their hints are
  ;; redundant. A new check must be in the exclusions of `:redundant-ignore`.
  (doseq [linter (keys source-lint/default-linters)]
    (testing (str "a hint for " linter " gives no finding")
      (with-consumer-project [project-dir {:example-dir "corpus/defmulti"}]
        (write-files! project-dir
                      {"src/hinted.clj"
                       (str "#_{:clj-kondo/ignore [" linter "]}\n"
                            "(ns hinted\n  \"Example of a hint.\")\n")})
        (is (= [] (get (lint project-dir) "src/hinted.clj")))))))

(deftest local-configuration-turns-off-each-custom-check
  ;; D6 lets a project turn off each check independently. A custom check comes
  ;; from a hook, so it must obey the configuration as a built-in linter does.
  (let [linters  (custom-linters (edn/read-string (slurp shared-config-file)))
        findings (fn [linter local-config]
                   (with-consumer-project
                     [project-dir {:example-dir  (str "corpus/" (name linter))
                                   :local-config local-config}]
                     (into #{}
                           (comp cat (map :type))
                           (vals (lint project-dir)))))]
    (testing "the shared configuration has custom checks"
      (is (seq linters)))
    (doseq [linter linters]
      ;; Built-in linters can also report findings in an example.
      (testing (str linter " reports findings by default")
        (is (contains? (findings linter {}) linter)))
      (testing (str linter " reports no findings when a project turns it off")
        (is (not (contains? (findings linter {:linters {linter {:level :off}}})
                            linter)))))))

(deftest local-configuration-overrides-only-the-specified-rule
  ;; README.md tells consumers that they can change one rule in their own
  ;; configuration. The other shared rules must continue to apply.
  (testing "a local change of level"
    (let [local-config {:linters {:missing-docstring {:level :error}}}
          levels       (fn [example-dir]
                         (with-consumer-project
                           [project-dir {:example-dir  example-dir
                                         :local-config local-config}]
                           (into #{}
                                 (comp cat (map (juxt :type :level)))
                                 (vals (lint project-dir)))))]
      (testing "applies to the rule that it specifies"
        (is (= #{[:missing-docstring :error]}
               (levels "corpus/missing-docstring"))))
      (testing "does not change another shared rule"
        (is (= #{[:discouraged-var :warning]}
               (levels "corpus/defmulti")))))))

(deftest local-configuration-changes-the-line-length-limit
  ;; D15: a project can have its own limit. It gives only the limit, so the level
  ;; and the exception for URLs must continue to apply.
  (testing "a project with its own limit"
    (doseq [[label limit expected]
            [["a lower limit" 89
              {"src/line_length/failing.clj" [[6 :warning] [11 :warning] [13 :warning]]
               "src/line_length/passing.clj" [[6 :warning]]}]
             ["a higher limit" 91
              {"src/line_length/failing.clj" []
               "src/line_length/passing.clj" []}]]]
      (testing (str "gets a finding for each line that is longer than " label)
        (with-consumer-project
          [project-dir {:example-dir  "corpus/line-length"
                        :local-config {:linters
                                       {:line-length {:max-line-length limit}}}}]
          (is (= expected
                 (update-vals (lint project-dir)
                              #(mapv (juxt :row :level) %)))))))))

(deftest shared-deftest-hook-applies-to-a-macro-that-registers-it
  ;; clj-kondo does not apply the hook of `deftest` to a macro with `:lint-as`.
  ;; README.md tells a project to register the hook for its own macro.
  (testing "a test from a macro with the syntax of deftest"
    (doseq [[label local-config expected]
            [["without the hook has no finding of its name" {} []]
             ["with the hook has a finding of its name"
              {:hooks {:analyze-call
                       {'example.macros/define-test
                        'clj-standards.hooks.deftest/check-deftest}}}
              [:clj-standards/generic-test-name]]]]
      (testing label
        (with-consumer-project [project-dir {:example-dir  "corpus/defmulti"
                                             :local-config local-config}]
          (write-files!
           project-dir
           {"test/example/macros.clj"
            (str "(ns example.macros\n  \"Example.\"\n"
                 "  (:require [clojure.test :as t]))\n"
                 "(defmacro define-test\n  \"Define a test.\"\n"
                 "  {:clj-kondo/lint-as 'clojure.test/deftest}\n"
                 "  [test-name & body]\n  `(t/deftest ~test-name ~@body))\n")
            "test/example/word_test.clj"
            (str "(ns example.word-test\n  \"Example.\"\n"
                 "  (:require [clojure.test :as t] [example.macros :as m]))\n"
                 "(m/define-test word-test\n  ;; Intention.\n"
                 "  (t/testing \"a word\" (t/is (= 1 (inc 0)))))\n")})
          (is (= expected
                 (mapv :type (get (lint project-dir)
                                  "test/example/word_test.clj")))))))))
