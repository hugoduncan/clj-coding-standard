(ns var-alias.passing-test
  "Examples for the var-alias rule."
  (:require
   [clojure.test :refer [deftest is testing]]
   [var-alias.passing :as passing]))

;; `words` is private, so the test needs its var.
(def ^:private words #'passing/words)

(deftest words-returns-each-word
  ;; The number of words is correct only if each word is separate.
  (testing "words returns each word"
    (is (= ["a" "word"] (words "a word")))))
