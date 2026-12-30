(ns missing-docstring.passing
  "Examples for the missing-docstring rule.")

(defn- double-amount
  [amount]
  (* 2 amount))

(defn total
  "Return two times the sum of `amounts`."
  [amounts]
  (double-amount (reduce + amounts)))
