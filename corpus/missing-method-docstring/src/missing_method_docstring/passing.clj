(ns missing-method-docstring.passing
  "Examples for the missing-method-docstring rule.")

(defprotocol Store
  "Keep values by their keys."
  :extend-via-metadata true
  (fetch [store k] [store k default]
    "Return the value of `k`, or `default` if there is none.")
  (^:private compact! [store]))

(defprotocol Undescribed
  (size [store]
    "Return the number of values."))

(defprotocol ^{:private true} Internal
  (reset-store! [store]))

(defn compact-all!
  "Remove the unused space from each of `stores`."
  [stores]
  (run! compact! stores))

(defn reset-all!
  "Remove all values from each of `stores`, which obey `Internal`."
  [stores]
  (run! reset-store! (filterv #(satisfies? Internal %) stores)))
