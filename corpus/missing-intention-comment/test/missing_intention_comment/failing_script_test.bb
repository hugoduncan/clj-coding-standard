#!/usr/bin/env bb
(ns missing-intention-comment.failing-script-test
  "Examples for the missing-intention-comment rule in a Babashka file."
  (:require
   [clojure.test :refer [deftest is testing]]))

(deftest inc-returns-the-next-number
  (testing "inc returns the next number"
    (is (= 2 (inc 1)))))
