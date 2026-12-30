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
