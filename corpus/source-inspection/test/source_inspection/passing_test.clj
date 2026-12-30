(ns source-inspection.passing-test
  "Examples for the source-inspection rule."
  (:require
   [clojure.test :refer [deftest is testing]]))

(deftest inc-returns-the-next-number
  ;; The result shows the behaviour, not the source.
  (testing "inc returns the next number"
    (is (= 2 (inc 1)))))
