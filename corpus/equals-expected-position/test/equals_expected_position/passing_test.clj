(ns equals-expected-position.passing-test
  "Examples for the equals-expected-position rule."
  (:require
   [clojure.test :refer [deftest is testing]]))

(deftest inc-returns-the-next-number
  ;; The order is the same for equality and inequality.
  (testing "inc returns the next number"
    (is (= 2 (inc 1)))
    (is (not= 1 (inc 1)))))
