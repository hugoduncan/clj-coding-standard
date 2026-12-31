(ns clj-standards.source-lint.nodes
  "Functions that the checks share, for the rewrite-clj nodes of a file."
  (:require
   [rewrite-clj.node :as node]))

(defn all-nodes
  "Return `root` and all the nodes in it, in the order of the source."
  [root]
  (tree-seq node/inner? node/children root))

(defn skipped?
  "Return true if the Clojure reader skips `item`."
  [item]
  (or (node/whitespace-or-comment? item)
      (= :uneval (node/tag item))))

(defn forms-by-location
  "Return a map from `[row col]` to each list in `root`."
  [root]
  (into {}
        (comp (filter #(= :list (node/tag %)))
              (map (juxt (comp (juxt :row :col) meta) identity)))
        (all-nodes root)))

(defn first-form-location
  "Return the `:row` and `:col` of the first form in `root`, or of its start."
  [root]
  (-> (into [] (comp (remove skipped?) (take 1)) (node/children root))
      (peek)
      (meta)
      (or {:row 1 :col 1})
      (select-keys [:row :col])))
