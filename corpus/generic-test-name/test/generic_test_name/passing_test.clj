(ns generic-test-name.passing-test
  "Examples for the generic-test-name rule."
  (:require
   [clojure.test :refer [deftest is testing]]))

(deftest inc-returns-the-next-number
  ;; The name gives the expected property.
  (testing "inc returns the next number"
    (is (= 2 (inc 1)))))

(deftest test-selector-finds-test-names
  ;; The rule applies only to the end of the name.
  (testing "a set of names contains a test name"
    (is (contains? #{"inc-test"} "inc-test"))))

(deftest latest-returns-the-last-contest
  ;; The rule applies to a full word, not to its last letters.
  (testing "peek returns the last item"
    (is (= :contest (peek [:race :contest])))))

(deftest peek-returns-latest
  ;; The last word contains the letters of a generic suffix.
  (testing "peek returns the last item"
    (is (= 2 (peek [1 2])))))

(defmacro define-inc-test
  "Define a test of `inc` with the name `test-name`."
  [test-name]
  `(deftest ~test-name
     (is (= 2 (inc 1)))))
