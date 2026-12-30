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
