(ns thread-sleep.passing-test
  "Examples for the thread-sleep rule."
  (:require
   [clojure.test :refer [deftest is testing]]))

(deftest future-returns-its-value
  ;; A caller must get the value that the future calculates.
  (testing "a future returns its value"
    (is (= 1 (deref (future 1) 1000 :timeout)))))
