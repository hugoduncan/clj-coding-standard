(ns docstring-no-summary.passing
  "Examples for the docstring-no-summary rule.")

(defn total
  "Return the sum of `amounts`.

   the lines after the summary have no restrictions"
  [amounts]
  (reduce + amounts))
