(ns missing-namespace-docstring.failing-test
  (:require
   [clojure.test :refer [deftest is testing]]))

(deftest inc-returns-the-next-number
  ;; The rule also applies to the namespaces of tests.
  (testing "inc returns the next number"
    (is (= 2 (inc 1)))))
