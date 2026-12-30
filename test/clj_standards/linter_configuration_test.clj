(ns clj-standards.linter-configuration-test
  "Tests of the shared clj-kondo configuration on the example corpus."
  (:require
   [babashka.fs :as fs]
   [clj-standards.consumer-project :refer [lint with-consumer-project]]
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

(deftest each-example-reports-exactly-the-expected-findings
  ;; A consumer must see each violation at its location, and must not see
  ;; findings for permitted code.
  (testing "the shared configuration"
    (doseq [example-dir (example-dirs)]
      (testing (str "reports the expected findings for " example-dir)
        (with-consumer-project [project-dir example-dir {}]
          (is (= (expected-findings example-dir) (lint project-dir))))))))
