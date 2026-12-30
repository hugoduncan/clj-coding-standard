(ns lazy-seq.passing
  "Examples for the lazy-seq rule.")

(defn count-between
  "Return a vector of the integers from `start` to before `end`."
  [start end]
  (into [] (range start end)))
