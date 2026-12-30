(ns missing-intention-comment.failing-portable-test
  "Examples for the missing-intention-comment rule in a portable file."
  (:require
   [clojure.test :refer [deftest is testing]]))

(deftest inc-returns-the-next-number
  (testing "inc returns the next number"
    (is (= 2 (inc 1)))))

#?(:clj
   (deftest dec-returns-the-previous-number
     (testing "dec returns the previous number"
       (is (= 0 (dec 1))))))
