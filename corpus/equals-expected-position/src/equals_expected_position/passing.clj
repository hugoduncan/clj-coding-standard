(ns equals-expected-position.passing
  "Examples for the equals-expected-position rule.")

(defn one?
  "Return true if `number` is 1. The rule applies only to assertions."
  [number]
  (= number 1))
