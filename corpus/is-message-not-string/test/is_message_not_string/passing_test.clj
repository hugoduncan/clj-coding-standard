(ns is-message-not-string.passing-test
  "Examples for the is-message-not-string rule."
  (:require
   [clojure.test :refer [deftest is testing]]))

(deftest adding-zero-returns-the-number
  ;; Zero is the identity value for addition.
  (testing "adding zero returns the same number"
    (is (= 1 (+ 1 0)) "The number does not change.")))
