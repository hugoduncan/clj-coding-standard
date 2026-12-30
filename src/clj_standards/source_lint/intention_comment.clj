(ns clj-standards.source-lint.intention-comment
  "Check that each test starts with a comment that gives its intention."
  (:require
   [clj-standards.source-lint.nodes :as nodes]
   [rewrite-clj.node :as node]))

(defn- comment-text?
  "Return true if `item` is a comment that contains more than semicolons."
  [item]
  (and (= :comment (node/tag item))
       (boolean (re-find #"[^;\s]" (node/string item)))))

(defn- intention-comment?
  "Return true if `test-form` has a comment between its name and its first form."
  [test-form]
  (let [after-macro (rest (node/children test-form))
        after-name  (comp (drop-while nodes/skipped?)
                          (drop 1)
                          (take-while nodes/skipped?))]
    (boolean (some comment-text? (eduction after-name after-macro)))))

(defn- forms-by-location
  "Return a map from `[row col]` to each list in `root`."
  [root]
  (into {}
        (comp (filter #(= :list (node/tag %)))
              (map (juxt (comp (juxt :row :col) meta) identity)))
        (nodes/all-nodes root)))

(defn findings
  "Return a finding for each test in `root` without an intention comment.

   `root` is the node of a file. `definitions` are the definitions of its
   tests, from the analysis data of clj-kondo. For a `.cljc` file, these can include
   the same test for two languages, so return each finding one time. Ignore a
   definition without a form at its location, because a clj-kondo hook can give it the
   location of a different node."
  [root definitions]
  (let [forms (forms-by-location root)]
    (into []
          (comp (filter (fn [{:keys [row col]}]
                          (when-let [test-form (get forms [row col])]
                            (not (intention-comment? test-form)))))
                (map (fn [{:keys [name-row name-col]}]
                       {:type    :clj-standards/missing-intention-comment
                        :row     name-row
                        :col     name-col
                        :message (str "Give the intention of the test in a "
                                      "comment before its first form.")}))
                (distinct))
          definitions)))
