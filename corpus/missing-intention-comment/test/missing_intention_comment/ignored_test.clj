(ns missing-intention-comment.ignored-test
  "Examples of hints that permit tests without an intention comment."
  (:require
   [clojure.test :refer [deftest is testing]]))

#_{:clj-kondo/ignore [:clj-standards/missing-intention-comment]}
(deftest inc-returns-the-next-number
  (testing "inc returns the next number"
    (is (= 2 (inc 1)))))

#_{:clj-kondo/ignore [:clj-standards/decorated-comment]}
(deftest dec-returns-the-previous-number
  (testing "dec returns the previous number"
    (is (= 0 (dec 1)))))
