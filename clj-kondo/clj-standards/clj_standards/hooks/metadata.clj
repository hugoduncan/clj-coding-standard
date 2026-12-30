(ns clj-standards.hooks.metadata
  "Functions that the hooks share, for the metadata of names."
  (:require
   [clj-kondo.hooks-api :as api]))

(defn flagged?
  "Return true if the metadata of `name-node` sets `flag`, such as `:private`."
  [name-node flag]
  (boolean (some #(let [metadata (api/sexpr %)]
                    (or (= flag metadata)
                        (and (map? metadata) (get metadata flag))))
                 (:meta name-node))))
