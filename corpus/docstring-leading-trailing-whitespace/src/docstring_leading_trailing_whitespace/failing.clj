(ns docstring-leading-trailing-whitespace.failing
  "Examples for the docstring-leading-trailing-whitespace rule.")

(defn total
  "Return the sum of `amounts`.
  "
  [amounts]
  (reduce + amounts))
