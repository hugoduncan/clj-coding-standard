(ns missing-test-assertion.passing-test
  "Examples for the missing-test-assertion rule."
  (:require
   [clojure.test :refer [deftest is testing]]))

(deftest adding-zero-returns-the-number
  ;; Zero is the identity value for addition.
  (testing "adding zero returns the same number"
    (is (= 1 (+ 1 0)))))
