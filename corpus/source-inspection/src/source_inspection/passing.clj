(ns source-inspection.passing
  "Examples for the source-inspection rule."
  (:require
   [clojure.repl :as repl]))

(defn show-source
  "Print the source of `inc`. The rule applies only to tests."
  []
  (repl/source inc))

(defn source-text
  "Return the source of `inc`, as text."
  []
  (repl/source-fn 'inc))
