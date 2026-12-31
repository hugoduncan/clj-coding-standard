(ns contraction.failing-test
  "Example of contractions in tests."
  (:require
   [clojure.test :as t :refer [deftest is]]))

(deftest limit-is-positive
  ;; An example must have an intention comment.
  (t/testing "a limit that isn't zero"
    (is (pos? 10) "The limit wasn't positive.")))
