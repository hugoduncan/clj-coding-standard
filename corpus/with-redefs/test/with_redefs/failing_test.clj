(ns with-redefs.failing-test
  "Examples for the with-redefs rule."
  (:require
   [clojure.test :refer [deftest is testing]]))

(deftest random-choice-returns-an-item
  ;; A random choice must not return an item that is not in the collection.
  (testing "a random choice returns an item of the collection"
    (with-redefs [rand-nth first]
      (is (= 1 (rand-nth [1 2]))))))

(deftest random-integer-is-less-than-the-limit
  ;; The function form replaces the var too.
  (testing "a random integer is less than the limit"
    (with-redefs-fn {#'rand-int dec}
      #(is (= 1 (rand-int 2))))))

(deftest random-number-is-less-than-one
  ;; This change continues after the test.
  (testing "a random number is less than one"
    (alter-var-root #'rand constantly)
    (is (> 1 (rand)))))
