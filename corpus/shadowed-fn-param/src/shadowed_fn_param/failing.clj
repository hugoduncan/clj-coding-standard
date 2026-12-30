(ns shadowed-fn-param.failing
  "Examples for the shadowed-fn-param rule.")

(defn total
  "Return the sum of two amounts."
  [amount amount]
  (+ amount amount))
