(ns misplaced-docstring.passing
  "Examples for the misplaced-docstring rule.")

(defn total
  "Return the sum of `amounts`."
  [amounts]
  (reduce + amounts))

(defn greeting
  "Return a greeting. A string that is the return value is not a docstring."
  []
  "Hello.")
