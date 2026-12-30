(ns clj-standards.source-lint.intention-comment
  "Check that each test starts with a comment that gives its intention."
  (:require
   [rewrite-clj.node :as node]
   [rewrite-clj.parser :as parser]))

(defn- comment-text?
  "Return true if `item` is a comment that contains more than semicolons."
  [item]
  (and (= :comment (node/tag item))
       (boolean (re-find #"[^;\s]" (node/string item)))))

(defn- skipped?
  "Return true if the Clojure reader skips `item`."
  [item]
  (or (node/whitespace-or-comment? item)
      (= :uneval (node/tag item))))

(defn- intention-comment?
  "Return true if `test-form` has a comment between its name and its first form."
  [test-form]
  (let [after-macro (rest (node/children test-form))
        after-name  (comp (drop-while skipped?) (drop 1) (take-while skipped?))]
    (boolean (some comment-text? (eduction after-name after-macro)))))

(defn- forms-by-location
  "Return a map from `[row col]` to each list in the text `source`."
  [source]
  (into {}
        (comp (filter #(= :list (node/tag %)))
              (map (juxt (comp (juxt :row :col) meta) identity)))
        (tree-seq node/inner? node/children (parser/parse-string-all source))))

(defn findings
  "Return a finding for each test in `source` without an intention comment.

   `source` is the text of a file. `definitions` are the definitions of its
   tests, from the analysis data of clj-kondo. Ignore a definition without a form
   at its location, because a macro made it and there is no place for a comment."
  [source definitions]
  (let [forms (forms-by-location source)]
    (into []
          (comp (filter (fn [{:keys [row col]}]
                          (when-let [test-form (get forms [row col])]
                            (not (intention-comment? test-form)))))
                (map (fn [{:keys [name-row name-col]}]
                       {:type    :clj-standards/missing-intention-comment
                        :row     name-row
                        :col     name-col
                        :message (str "Give the intention of the test in a "
                                      "comment before its first form.")})))
          definitions)))
