(ns dynamic-resolution.failing
  "Examples for the dynamic-resolution rule.")

(defn blank?
  "Return true if `text` has only whitespace."
  [text]
  ((requiring-resolve 'clojure.string/blank?) text))

(defn find-vars
  "Return the var of `inc`, found in three ways."
  []
  [(resolve 'inc)
   (ns-resolve 'clojure.core 'inc)
   (find-var 'clojure.core/inc)])

(defn define-separator
  "Define the var `separator` in the current namespace."
  []
  (intern *ns* 'separator ", "))
