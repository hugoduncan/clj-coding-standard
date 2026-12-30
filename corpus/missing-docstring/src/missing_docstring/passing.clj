(ns missing-docstring.passing)

(defn- add-tax
  [amount]
  (* 2 amount))

(defn total
  "Return the sum of `amounts` with tax."
  [amounts]
  (add-tax (reduce + amounts)))
