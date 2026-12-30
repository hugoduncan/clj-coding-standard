(ns docstring-blank.passing
  "Examples for the docstring-blank rule.")

(defn total
  "Return the sum of `amounts`."
  [amounts]
  (reduce + amounts))
