(ns redundant-declare.failing
  "Examples for the redundant-declare rule.")

(defn total
  "Return the sum of `amounts`."
  [amounts]
  (reduce + amounts))

(declare total)
