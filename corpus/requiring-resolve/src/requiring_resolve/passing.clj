(ns requiring-resolve.passing
  "Examples for the requiring-resolve rule."
  (:require
   [clojure.string :as str]))

(defn blank?
  "Return true if `text` has only whitespace."
  [text]
  (str/blank? text))
