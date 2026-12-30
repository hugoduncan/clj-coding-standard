(ns transducer-arities.failing-test
  "Examples for the transducer-arities rule."
  (:require
   [clojure.test :refer [deftest is testing]]))

(deftest incrementing-each-number-adds-one
  ;; The rules for source code apply to tests too.
  (testing "incrementing each number adds one"
    (is (= [2 3] (map inc [1 2])))))
