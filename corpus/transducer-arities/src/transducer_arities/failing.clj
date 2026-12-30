(ns transducer-arities.failing
  "Examples for the transducer-arities rule.")

(defn select
  "Return items selected from `numbers` with each lazy arity."
  [numbers]
  [(map inc numbers)
   (map + numbers numbers)
   (map + numbers numbers numbers)
   (map + numbers numbers numbers numbers)
   (filter odd? numbers)
   (remove odd? numbers)
   (keep not-empty numbers)
   (take 2 numbers)])

(defn threaded
  "Return the first odd number after each number is incremented."
  [numbers]
  (->> numbers
       (map inc)
       (filter odd?)
       first))

(defn regroup
  "Return `numbers` changed by each other lazy arity."
  [numbers]
  [(mapcat list numbers)
   (mapcat list numbers numbers)
   (map-indexed + numbers)
   (keep-indexed + numbers)
   (partition-all 2 numbers)
   (partition-by odd? numbers)
   (distinct numbers)
   (dedupe numbers)
   (interpose 0 numbers)
   (drop 2 numbers)
   (take-while odd? numbers)
   (drop-while odd? numbers)
   (take-nth 2 numbers)])
