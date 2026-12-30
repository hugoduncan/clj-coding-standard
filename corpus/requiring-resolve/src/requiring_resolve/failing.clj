(ns requiring-resolve.failing
  "Examples for the requiring-resolve rule.")

(defn blank?
  "Return true if `text` has only whitespace."
  [text]
  ((requiring-resolve 'clojure.string/blank?) text))
