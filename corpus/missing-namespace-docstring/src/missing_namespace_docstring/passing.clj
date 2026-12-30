(ns missing-namespace-docstring.passing
  "Examples for the missing-namespace-docstring rule."
  (:require
   [clojure.string :as str]))

(defn shout
  "Return `text` in upper case."
  [text]
  (str/upper-case text))
