(ns docstring-blank.failing
  "Examples for the docstring-blank rule.")

(defn total
  ""
  [amounts]
  (reduce + amounts))
