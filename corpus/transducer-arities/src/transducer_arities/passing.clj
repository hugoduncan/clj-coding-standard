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

(defn regroup
  "Return a vector of groups made from `numbers`."
  [numbers]
  (into []
        (comp (mapcat list)
              (map-indexed +)
              (keep-indexed +)
              (distinct)
              (dedupe)
              (interpose 0)
              (drop 2)
              (take-while odd?)
              (drop-while odd?)
              (take-nth 2)
              (partition-by odd?)
              (partition-all 2))
        numbers))
