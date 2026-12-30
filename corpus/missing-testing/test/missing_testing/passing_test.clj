(ns missing-testing.passing-test
  "Examples for the missing-testing rule."
  (:require
   [clojure.test :as t]))

(t/deftest inc-returns-the-next-number
  ;; An alias must not hide the description.
  (t/testing "inc returns the next number"
    (t/is (= 2 (inc 1)))))

(t/deftest adding-zero-returns-the-number
  ;; The description can be calculated, and inside other forms.
  (let [numbers [1 2]]
    (doseq [number numbers]
      (t/testing (str "adding zero to " number " returns the same number")
        (t/is (= number (+ number 0)))))))

(defmacro define-inc-test
  "Define a test of `inc` with the name `test-name` and the content `body`."
  [test-name & body]
  `(t/deftest ~test-name
     ~@body))
