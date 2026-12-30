(ns test-docstring.failing-test
  "Examples for the test-docstring rule."
  (:require
   [clojure.test :refer [deftest deftest- is testing]]))

(deftest inc-returns-the-next-number
  ;; The comment does not make the docstring correct.
  "The next number is one more than the argument."
  (testing "inc returns the next number"
    (is (= 2 (inc 1)))))

(deftest- dec-returns-the-previous-number
  ;; A private test obeys the same rules.
  "A private test must also have no docstring."
  (testing "dec returns the previous number"
    (is (= 0 (dec 1)))))
