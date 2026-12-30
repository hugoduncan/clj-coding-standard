(ns clj-standards.hooks.method-docstring
  "Check that protocol methods have docstrings, as a clj-kondo hook."
  (:require
   [clj-kondo.hooks-api :as api]
   [clj-standards.hooks.metadata :as metadata]))

(defn- undocumented-name
  "Return the name node of `method` if it is public and has no docstring, or nil.

   Ignore a method that does not have a symbol as its name."
  [method]
  (let [[name-node & signature] (:children method)]
    (when (and (api/token-node? name-node)
               (not (metadata/flagged? name-node :private))
               (not-any? api/string-node? signature))
      name-node)))

(defn check-defprotocol
  "Report a finding for each public method without a docstring in a protocol.

   Permit all methods of a private protocol, because it is internal. Return nil,
   so that clj-kondo analyses the original form."
  [{:keys [node]}]
  (let [[protocol-name & body] (rest (:children node))]
    (when-not (metadata/flagged? protocol-name :private)
      (run! #(api/reg-finding!
              (assoc (meta %)
                     :type :clj-standards/missing-method-docstring
                     :message (str "Add a docstring to the method, "
                                   "after its argument vectors.")))
            (eduction (filter api/list-node?) (keep undocumented-name) body)))
    nil))
