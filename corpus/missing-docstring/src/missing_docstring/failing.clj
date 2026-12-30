(ns missing-docstring.failing
  "Examples for the missing-docstring rule.")

(defn total
  [amounts]
  (reduce + amounts))
