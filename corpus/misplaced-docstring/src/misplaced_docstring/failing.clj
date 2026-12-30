(ns misplaced-docstring.failing
  "Examples for the misplaced-docstring rule.")

(defn total
  [amounts]
  "Return the sum of `amounts`."
  (reduce + amounts))
