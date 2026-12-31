(ns semicolon.passing
  "Example without a semicolon. The code `a; b` is not prose.

   This code is also not prose:

   (inc limit) ; => 11
   (dec limit) ; => 9

   Options:
     :first   the first option; it is in a table
     :second  the second option")

;;; Section

;; Each comment starts with a semicolon, which is not in the text.
(def limit
  "Largest number."
  10)

(def text
  "Text for a person."
  "One; two")
