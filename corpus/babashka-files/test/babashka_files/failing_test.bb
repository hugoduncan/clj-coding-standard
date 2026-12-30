#!/usr/bin/env bb
(ns babashka-files.failing-test
  "Examples of the rules for tests in Babashka files."
  (:require
   [clojure.test :refer [deftest is testing]]))

(deftest future-returns-its-value
  ;; A caller must get the value that the future calculates.
  (testing "a future returns its value"
    (let [result (future 1)]
      (Thread/sleep 10)
      (is (= 1 @result)))))
