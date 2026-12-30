(ns missing-intention-comment.passing-test
  "Examples for the missing-intention-comment rule."
  (:require
   [clojure.test :as t :refer [deftest- is testing]]))

(t/deftest inc-returns-the-next-number
  ;; A caller uses the result as the next identifier.
  (testing "inc returns the next number"
    (is (= 2 (inc 1)))))

(deftest- dec-returns-the-previous-number ; A caller counts down to zero.
  (testing "dec returns the previous number"
    (is (= 0 (dec 1)))))

(t/deftest ^{:added "1.0"} adding-zero-returns-the-number
  #_(is (= 0 (+ 0 0)))
  ;;
  ;; An ignored form or an empty comment line can be before the text.
  (testing "adding zero returns the number"
    (is (= 1 (+ 1 0)))))

(defmacro define-test
  "Define a test with the name `test-name` and the content `body`."
  [test-name & body]
  `(t/deftest ~test-name
     ~@body))
