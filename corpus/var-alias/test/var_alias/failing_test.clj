(ns var-alias.failing-test
  "Examples for the var-alias rule."
  (:require
   [clojure.test :refer [deftest is testing]]
   [var-alias.passing :as passing]))

;; Tests can use a var quote, but not an alias of the value.
(def ^:private count-words passing/count-words)

(deftest count-words-counts-each-word
  ;; A caller must get the number of words, not of characters.
  (testing "count-words counts each word"
    (is (= 2 (count-words "a word")))))
