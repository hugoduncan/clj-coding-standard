(ns clj-standards.source-lint.ignore-hint
  "Find the clj-kondo ignore hints in a file, and apply them to findings.

   A hint is `#_:clj-kondo/ignore` or `#_{:clj-kondo/ignore [:linter]}`. It applies
   from its own location to the end of the next form. Thus it also applies to the
   comments between them. If there is more than one hint before a form, only the first
   one applies, as in clj-kondo."
  (:require
   [clj-standards.source-lint.configuration :as configuration]
   [clj-standards.source-lint.nodes :as nodes]
   [clojure.string :as str]
   [rewrite-clj.node :as node]))

(defn- hint-value
  "Return the value of the hint in `item`, or nil if `item` is not a hint."
  [item]
  (when (= :uneval (node/tag item))
    (let [content (first (into [] (remove nodes/skipped?) (node/children item)))
          text    (node/string content)]
      (cond
        (= ":clj-kondo/ignore" text)
        true

        (and (= :map (node/tag content)) (str/includes? text ":clj-kondo/ignore"))
        (:clj-kondo/ignore (node/sexpr content))))))

(defn- sibling-hints
  "Return the hints in `items`, the nodes in one form, with their ranges."
  [items]
  (:hints
   (reduce (fn [{:keys [pending] :as result} item]
             (cond
               (not (nodes/skipped? item))
               (cond-> (dissoc result :pending)
                 pending (update :hints conj
                                 (assoc pending
                                        :end ((juxt :end-row :end-col) (meta item)))))

               pending
               result

               :else
               (if-some [ignore (hint-value item)]
                 (assoc result :pending {:ignore ignore
                                         :start  ((juxt :row :col) (meta item))})
                 result)))
           {:hints []}
           items)))

(defn hints
  "Return the hints in `root`, the node of a file.

   A hint is a map with `:ignore`, true or a collection of linters, and with `:start`
   and `:end`, the `[row col]` of its range. The end is not in the range."
  [root]
  (into []
        (comp (filter node/inner?)
              (mapcat (comp sibling-hints node/children)))
        (nodes/all-nodes root)))

(defn ignored?
  "Return true if one of `file-hints` applies to `finding`."
  [file-hints {:keys [row col] :as finding}]
  (boolean
   (some (fn [{:keys [ignore start end]}]
           (and (<= (compare start [row col]) 0)
                (neg? (compare [row col] end))
                (configuration/ignores? ignore (:type finding))))
         file-hints)))
