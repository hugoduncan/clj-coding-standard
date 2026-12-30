(ns lazy-seq.failing
  "Examples for the lazy-seq rule.")

(defn count-from
  "Return the integers from `start`."
  [start]
  (lazy-seq (cons start (count-from (inc start)))))
