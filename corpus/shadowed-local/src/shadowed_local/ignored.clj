(ns shadowed-local.ignored
  "Examples of an opt-out for the shadowed-local rule.")

(defn scale-all
  "Return `amounts` multiplied by the factor of each entry."
  [_factor amounts factor]
  ;; The name of the key in the data is the same as the name of the parameter.
  #_{:clj-kondo/ignore [:clj-standards/shadowed-local]}
  (mapv (fn [{:keys [amount factor]}]
          (* amount factor))
        (conj amounts {:amount 1 :factor factor})))
