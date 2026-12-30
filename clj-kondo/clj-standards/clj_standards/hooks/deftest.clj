(ns clj-standards.hooks.deftest
  "Check the names and the structure of tests, as a clj-kondo hook."
  (:require
   [clj-kondo.hooks-api :as api]
   [clojure.string :as str]))

(defn- report!
  "Report a finding of `linter` with `message` at the location of `node`."
  [node linter message]
  (api/reg-finding! (assoc (meta node) :type linter :message message)))

;;; Name

(defn- generic-suffix
  "Return the generic suffix of `test-name`, or nil if it has none."
  [test-name]
  (second (re-find #"(-test|-works)$" (str test-name))))

(defn- check-name
  "Report a finding if the name in `name-node` has a generic suffix."
  [name-node]
  (when-let [suffix (generic-suffix (api/sexpr name-node))]
    (report! name-node
             :clj-standards/generic-test-name
             (str "Name the test by the behaviour it verifies, "
                  "not with the suffix " suffix "."))))

;;; Docstring

(defn- check-docstring
  "Report a finding if `body`, the nodes after the name, starts with a string."
  [body]
  (when (api/string-node? (first body))
    (report! (first body)
             :clj-standards/test-docstring
             "Use an intention comment instead of a docstring.")))

;;; Description

(defn- names-testing?
  "Return true if `node` is a symbol that refers to `clojure.test/testing`."
  [node]
  (let [sym (when (api/token-node? node) (api/sexpr node))]
    (and (symbol? sym)
         (= {:ns 'clojure.test :name 'testing}
            (select-keys (api/resolve {:name sym}) [:ns :name])))))

(defn- blank-string?
  "Return true if `node` is a string without visible characters."
  [node]
  (and (api/string-node? node) (str/blank? (api/sexpr node))))

(defn- described-testing?
  "Return true if `node` is a `testing` form with a description and a body."
  [node]
  (and (api/list-node? node)
       (let [[head description & body] (:children node)]
         (and (names-testing? head)
              (not (blank-string? description))
              (some? body)))))

(defn- check-description
  "Report a finding at `name-node` if `body` has no described `testing` form."
  [name-node body]
  (when-not (some #(some described-testing? (tree-seq :children :children %))
                  body)
    (report! name-node
             :clj-standards/missing-testing
             "Describe the expected behaviour in a testing form.")))

;;; Hook

(defn check-deftest
  "Report findings for the name, the docstring and the description of a test.

   Ignore a form that does not have a symbol as its name. Return nil, so that
   clj-kondo analyses the original form."
  [{:keys [node]}]
  (let [[name-node & body] (rest (:children node))]
    (when (api/token-node? name-node)
      (check-name name-node)
      (check-docstring body)
      (check-description name-node body))
    nil))
