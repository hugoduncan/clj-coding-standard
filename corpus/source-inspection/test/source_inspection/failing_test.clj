(ns source-inspection.failing-test
  "Examples for the source-inspection rule."
  (:require
   [clojure.repl :as repl]
   [clojure.string :as str]
   [clojure.test :refer [deftest is testing]]))

(deftest inc-has-source
  ;; This example examines source forms on purpose.
  (testing "inc has source"
    (is (str/includes? (with-out-str (repl/source inc)) "defn inc"))))

(deftest dec-has-source
  ;; The function form examines source forms too.
  (testing "dec has source"
    (is (str/includes? (repl/source-fn 'dec) "defn dec"))))
