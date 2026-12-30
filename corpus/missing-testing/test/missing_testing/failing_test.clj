(ns missing-testing.failing-test
  "Examples for the missing-testing rule."
  (:require
   [clojure.test :refer [deftest deftest- is testing]]))

(deftest inc-returns-the-next-number
  ;; The assertion alone does not describe the behaviour.
  (is (= 2 (inc 1))))

(deftest- dec-returns-the-previous-number
  ;; A blank description gives no information.
  (testing " "
    (is (= 0 (dec 1)))))

(deftest adding-zero-returns-the-number
  ;; The first argument must be a description, not an assertion.
  (testing
   (is (= 1 (+ 1 0)))))
