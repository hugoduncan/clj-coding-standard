(ns missing-method-docstring.failing
  "Examples for the missing-method-docstring rule.")

(defprotocol Store
  "Keep values by their keys."
  :extend-via-metadata true
  (fetch [store k] [store k default])
  (save! [store k v]
    "Keep `v` as the value of `k`.")
  (^String describe [store]))
