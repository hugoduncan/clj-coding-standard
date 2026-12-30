(ns var-alias.failing
  "Examples for the var-alias rule."
  (:require
   [clojure.set :refer [union]]
   [clojure.string :as str]))

(def join
  "Join strings, through a namespace alias."
  str/join)

(def ^:private combine union)

(def combine-sets
  "Combine sets, through a var in the same namespace."
  combine)

(def split
  "Split a string, through a var quote."
  #'str/split)
