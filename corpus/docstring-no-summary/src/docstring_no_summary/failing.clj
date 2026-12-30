(ns docstring-no-summary.failing
  "Examples for the docstring-no-summary rule.")

(defn total
  "Return the sum
   of `amounts`."
  [amounts]
  (reduce + amounts))

(defn largest
  "return the largest of `amounts`."
  [amounts]
  (reduce max amounts))
