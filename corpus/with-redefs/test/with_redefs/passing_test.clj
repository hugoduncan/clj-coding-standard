(ns with-redefs.passing-test
  "Examples for the with-redefs rule."
  (:require
   [clojure.test :refer [deftest is testing]]))

(deftest random-choice-returns-an-item
  ;; A random choice must not return an item that is not in the collection.
  (testing "a random choice returns an item of the collection"
    (is (contains? #{1 2} (rand-nth [1 2])))))
