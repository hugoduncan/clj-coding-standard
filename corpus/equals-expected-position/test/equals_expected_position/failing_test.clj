(ns equals-expected-position.failing-test
  "Examples for the equals-expected-position rule."
  (:require
   [clojure.test :refer [deftest is testing]]))

(deftest inc-returns-the-next-number
  ;; A reader looks for the expected value in the first position.
  (testing "inc returns the next number"
    (is (= (inc 1) 2))
    (is (not= (inc 1) 1))))
