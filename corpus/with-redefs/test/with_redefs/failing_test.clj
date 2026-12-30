(ns with-redefs.failing-test
  "Examples for the with-redefs rule."
  (:require
   [clojure.test :refer [deftest is testing]]))

(deftest random-choice-returns-an-item
  ;; A random choice must not return an item that is not in the collection.
  (testing "a random choice returns an item of the collection"
    (with-redefs [rand-nth first]
      (is (= 1 (rand-nth [1 2]))))))
