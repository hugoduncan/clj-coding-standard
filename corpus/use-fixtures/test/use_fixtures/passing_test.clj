(ns use-fixtures.passing-test
  "Examples for the use-fixtures rule."
  (:require
   [clojure.test :refer [deftest is testing]]))

(defmacro with-counter
  "Evaluate `body` with `counter` bound to a new counter that has value `start`."
  {:clj-kondo/lint-as 'clojure.core/let}
  [[counter start] & body]
  `(let [~counter (atom ~start)] ~@body))

(deftest incrementing-a-counter-returns-the-next-number
  ;; The caller uses the returned value as an identifier.
  (testing "incrementing a counter returns the next number"
    (with-counter [counter 0]
      (is (= 1 (swap! counter inc))))))
