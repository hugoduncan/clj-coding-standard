(ns transducer-arities.passing
  "Examples for the transducer-arities rule.")

(defn select
  "Return a vector of items selected from `numbers`."
  [numbers]
  (into []
        (comp (map inc)
              (filter odd?)
              (remove zero?)
              (keep not-empty)
              (take 2))
        numbers))
