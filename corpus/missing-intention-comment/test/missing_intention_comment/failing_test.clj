(ns missing-intention-comment.failing-test
  "Examples for the missing-intention-comment rule."
  (:require
   [clojure.test :as t :refer [deftest- is testing]]))

(t/deftest inc-returns-the-next-number
  (testing "inc returns the next number"
    (is (= 2 (inc 1)))))

(deftest- dec-returns-the-previous-number
  ;;
  (testing "dec returns the previous number"
    (is (= 0 (dec 1)))))

;; A comment above the test is not part of the test.
(t/deftest ^:slow adding-zero-returns-the-number
  (testing "adding zero returns the number"
    ;; A comment in a nested form is about that form only.
    (is (= 1 (+ 1 0)))))
