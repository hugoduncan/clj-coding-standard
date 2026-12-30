(ns redefined-var.passing
  "Examples for the redefined-var rule.")

(defn total
  "Return the sum of `amounts`, starting from `base` or from zero."
  ([amounts]
   (total 0 amounts))
  ([base amounts]
   (reduce + base amounts)))
