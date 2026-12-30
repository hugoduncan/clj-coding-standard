(ns generic-test-name.failing-test
  "Examples for the generic-test-name rule."
  (:require
   [clojure.test :as t :refer [deftest is testing]]))

(deftest inc-test
  ;; The suffix gives no information about the behaviour.
  (testing "inc returns the next number"
    (is (= 2 (inc 1)))))

(t/deftest- inc-works
  ;; An alias and a private test must not hide the suffix.
  (testing "inc returns the next number"
    (is (= 2 (inc 1)))))

(t/deftest- ^:slow private-inc-test
  ;; Metadata must not hide the suffix.
  (testing "inc returns the next number"
    (is (= 2 (inc 1)))))
