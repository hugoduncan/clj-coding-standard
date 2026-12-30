(ns shadowed-local.failing
  "Examples for the shadowed-local rule.")

(defn scale-all
  "Return `amounts` multiplied by `factor` and by the factor of each entry."
  [factor amounts]
  (mapv #(* factor %)
        (mapv (fn [{:keys [amount factor]}]
                (* amount factor))
              amounts)))

(defn total
  "Return the sum of `amounts` and `extra`, and the number of amounts."
  [amounts extra]
  [(reduce + extra amounts)
   (let [extra (count amounts)]
     extra)])

(defn difference
  "Return twice `amount` minus `amount`. Later code uses the old value."
  [amount]
  (- (let [amount (* 2 amount)]
       amount)
     amount))

(defn countdown
  "Return `limit` and the numbers from 3 to 1."
  [limit]
  [limit
   (loop [numbers [] limit 3]
     (if (pos? limit)
       (recur (conj numbers limit) (dec limit))
       numbers))])

(defn negate
  "Return `amount` and the negative of 1."
  [amount]
  [amount
   (letfn [(amount [number] (- number))]
     (amount 1))])

(defn nearest
  "Return `amount` in a list. The message gives the line of the nearest local."
  [amount]
  [amount
   (fn [amount]
     [amount (fn [amount] amount)])])
