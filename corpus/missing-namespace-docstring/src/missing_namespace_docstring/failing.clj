(ns missing-namespace-docstring.failing
  (:require
   [clojure.string :as str]))

(defn shout
  "Return `text` in upper case."
  [text]
  (str/upper-case text))
