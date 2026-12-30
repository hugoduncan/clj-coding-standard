(ns shadowed-var.passing
  "Examples for the shadowed-var rule.")

(defn label
  "Return the label for `full-name`."
  [full-name]
  (str "Name: " full-name))

(defn initial
  "Return the first character of `full-name`."
  [full-name]
  (first full-name))
