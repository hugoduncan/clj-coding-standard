(ns redefined-var.failing
  "Examples for the redefined-var rule.")

(defn total
  "Return the sum of `amounts`."
  [amounts]
  (reduce + amounts))

(defn total
  "Return the sum of `amounts`, starting from `base`."
  [base amounts]
  (reduce + base amounts))
