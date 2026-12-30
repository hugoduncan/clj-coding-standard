(ns defmulti.passing
  "Examples for the defmulti rule.")

(defprotocol Shape
  "A shape with an area."
  (area [shape] "Return the area of `shape`."))
