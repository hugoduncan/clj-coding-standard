(ns dynamic-resolution.passing
  "Examples for the dynamic-resolution rule."
  (:require
   [clojure.string :as str]))

(def separator
  "Text between two items."
  ", ")

(defn blank?
  "Return true if `text` has only whitespace."
  [text]
  (str/blank? text))
