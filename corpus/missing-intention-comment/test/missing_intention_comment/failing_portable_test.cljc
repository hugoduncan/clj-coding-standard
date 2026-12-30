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

(defmacro define-test
  "Define a test with the name `test-name` and the content `body`."
  {:clj-kondo/lint-as 'clojure.test/deftest}
  [test-name & body]
  `(deftest ~test-name ~@body))

;; The test is in the Clojure and the ClojureScript code, but has one finding.
(define-test adding-zero-returns-the-number
  (testing "adding zero returns the number"
    (is (= 1 (+ 1 0)))))
