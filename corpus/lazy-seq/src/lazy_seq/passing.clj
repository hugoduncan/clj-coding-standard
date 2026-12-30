(ns lazy-seq.passing
  "Examples for the lazy-seq rule.")

(defn count-between
  "Return a vector of the integers from `start` to before `end`."
  [start end]
  (into [] (range start end)))

(defn squares
  "Return an eduction of the squares of `numbers`.

   It calculates the squares each time that a caller reduces it."
  [numbers]
  (eduction (map #(* % %)) numbers))
