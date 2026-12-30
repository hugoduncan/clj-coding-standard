(ns shadowed-local.passing
  "Examples for the shadowed-local rule.")

(defn scale
  "Return `amount` multiplied by `factor`, or by 1 if `factor` is nil."
  [amount factor]
  (let [factor (or factor 1)]
    (* amount factor)))

(defn normalize
  "Return `amount` as a positive number that is not more than 100."
  [amount]
  (let [amount (abs amount)
        amount (min amount 100)]
    amount))

(defn total
  "Return the sum of the amounts in `order`."
  [order]
  (let [{:keys [order tax]} order]
    (+ order tax)))

(defn parse-error
  "Return the error from `f`, or nil. The local in `catch` hides nothing."
  [f]
  (let [error (try
                (f)
                nil
                (catch Exception error
                  error))]
    error))

(defn limits
  "Return the smallest and largest of `amounts`, in separate scopes."
  [amounts]
  [(let [limit (reduce min amounts)] limit)
   (let [limit (reduce max amounts)] limit)])

(defn constant
  "Return a function that always returns `amount`."
  [amount _]
  (fn [_] amount))
