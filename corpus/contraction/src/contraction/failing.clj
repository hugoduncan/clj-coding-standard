(ns contraction.failing
  "Example that doesn't have the full words.")

;; The first line isn't correct.
;; It's the same for the second line.
(def limit
  "Largest number that a caller can’t change."
  10) ; We'll change this number later.

(defprotocol Store
  "Place for values."
  (fetch [store]
    "Return the value in `store`.

     - The value doesn't change."))
