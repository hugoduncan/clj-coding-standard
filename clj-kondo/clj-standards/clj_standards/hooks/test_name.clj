(ns clj-standards.hooks.test-name
  "Check the names of tests, as a clj-kondo hook."
  (:require
   [clj-kondo.hooks-api :as api]))

(defn- generic-suffix
  "Return the generic suffix of `test-name`, or nil if it has none."
  [test-name]
  (second (re-find #"(-test|-works)$" (str test-name))))

(defn check-deftest
  "Report a finding if the name in a `deftest` form has a generic suffix.

   Return nil, so that clj-kondo analyses the original form."
  [{:keys [node]}]
  (let [name-node (second (:children node))]
    (when (api/token-node? name-node)
      (when-let [suffix (generic-suffix (api/sexpr name-node))]
        (api/reg-finding!
         (assoc (meta name-node)
                :type :clj-standards/generic-test-name
                :message (str "Name the behaviour that the test verifies. "
                              "Do not use the suffix " suffix ".")))))
    nil))
