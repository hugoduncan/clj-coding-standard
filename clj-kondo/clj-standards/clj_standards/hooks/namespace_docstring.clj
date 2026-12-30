(ns clj-standards.hooks.namespace-docstring
  "Check that namespaces have docstrings, as a clj-kondo hook."
  (:require
   [clj-kondo.hooks-api :as api]))

(defn- doc-key?
  "Return true if `node` is the keyword `:doc`."
  [node]
  (and (api/keyword-node? node) (= :doc (api/sexpr node))))

(defn- documented-map?
  "Return true if `node` is a map with the key `:doc`."
  [node]
  (and (api/map-node? node)
       (boolean (some doc-key? (eduction (take-nth 2) (:children node))))))

(defn check-ns
  "Report a finding if an `ns` form has no docstring.

   The docstring can be a string after the name, or the value of `:doc` in the
   attribute map or in the metadata of the name. Return nil, so that clj-kondo
   analyses the original form."
  [{:keys [node]}]
  (let [[name-node & args] (rest (:children node))]
    (when (and (api/token-node? name-node)
               (not (api/string-node? (first args)))
               (not (some documented-map? (cons (first args) (:meta name-node)))))
      (api/reg-finding!
       (assoc (meta name-node)
              :type :clj-standards/missing-namespace-docstring
              :message "Add a docstring to the namespace.")))
    nil))
