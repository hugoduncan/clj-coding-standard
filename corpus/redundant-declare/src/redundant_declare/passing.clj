(ns redundant-declare.passing
  "Examples for the redundant-declare rule.")

(declare odd-count?)

(defn even-count?
  "Return true if `items` has an even number of items."
  [items]
  (or (empty? items) (odd-count? (rest items))))

(defn odd-count?
  "Return true if `items` has an odd number of items."
  [items]
  (and (seq items) (even-count? (rest items))))
