(ns docstring-leading-trailing-whitespace.passing
  "Examples for the docstring-leading-trailing-whitespace rule.")

(defn total
  "Return the sum of `amounts`.

   Whitespace between paragraphs is permitted."
  [amounts]
  (reduce + amounts))
