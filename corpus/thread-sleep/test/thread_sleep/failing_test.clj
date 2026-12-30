(ns thread-sleep.failing-test
  "Examples for the thread-sleep rule."
  (:require
   [clojure.test :refer [deftest is testing]]))

(deftest future-returns-its-value
  ;; A caller must get the value that the future calculates.
  (testing "a future returns its value"
    (let [result (future 1)]
      (Thread/sleep 10)
      (is (= 1 @result)))))
