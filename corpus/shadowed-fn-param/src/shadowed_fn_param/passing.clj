(ns shadowed-fn-param.passing
  "Examples for the shadowed-fn-param rule.")

(defn total
  "Return the sum of two amounts."
  [amount other-amount]
  (+ amount other-amount))

(defn negate
  "Return the negative of `amount`. Functions can use the same parameter name."
  [amount]
  (- amount))
