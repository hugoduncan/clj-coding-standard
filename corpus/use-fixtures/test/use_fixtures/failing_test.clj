(ns use-fixtures.failing-test
  "Examples for the use-fixtures rule."
  (:require
   [clojure.test :as t]))

(t/use-fixtures :each (fn [run-test] (run-test)))
