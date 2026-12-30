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

(t/deftest multiplying-by-one-returns-the-number
  (testing "multiplying by one returns the number"
    (is (= 2 (* 2 1))))
  ;; A comment after the first form is about the next form only.
  (testing "multiplying one by a number returns the number"
    (is (= 2 (* 1 2)))))

(defmacro define-test
  "Define a test with the name `test-name` and the content `body`."
  {:clj-kondo/lint-as 'clojure.test/deftest}
  [test-name & body]
  `(t/deftest ~test-name ~@body))

(define-test subtracting-zero-returns-the-number
  (testing "subtracting zero returns the number"
    (is (= 1 (- 1 0)))))
