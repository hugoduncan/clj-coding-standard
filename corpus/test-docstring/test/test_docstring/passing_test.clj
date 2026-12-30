(ns test-docstring.passing-test
  "Examples for the test-docstring rule."
  (:require
   [clojure.test :refer [deftest is testing]]))

(deftest inc-returns-the-next-number
  ;; The next number is one more than the argument.
  (testing "inc returns the next number"
    (is (= 2 (inc 1)))))
