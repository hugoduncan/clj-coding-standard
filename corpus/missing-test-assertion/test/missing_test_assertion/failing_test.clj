(ns missing-test-assertion.failing-test
  "Examples for the missing-test-assertion rule."
  (:require
   [clojure.test :refer [deftest testing]]))

(deftest adding-zero-returns-the-number
  ;; Zero is the identity value for addition.
  (testing "adding zero returns the same number"
    (= 1 (+ 1 0))))
