(ns defmulti.failing
  "Examples for the defmulti rule.")

(defmulti area
  "Return the area of a shape."
  :shape)
