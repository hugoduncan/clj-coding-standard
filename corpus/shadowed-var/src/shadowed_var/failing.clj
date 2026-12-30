(ns shadowed-var.failing
  "Examples for the shadowed-var rule.")

(def tax-rate
  "Fraction of an amount that is tax."
  1/5)

(defn label
  "Return the label for `name`."
  [name]
  (str "Name: " name))

(defn tax
  "Return the tax on `amount`."
  [amount]
  (let [tax-rate (+ tax-rate 1/100)]
    (* tax-rate amount)))
