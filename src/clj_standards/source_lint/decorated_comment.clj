(ns clj-standards.source-lint.decorated-comment
  "Check that comments do not use decoration to separate sections."
  (:require
   [clj-standards.source-lint.nodes :as nodes]
   [rewrite-clj.node :as node]))

(def ^:private decoration
  "Regular expression for a run of decoration at an end of a comment.

   The groups are the characters of the run at the start, and at the end. A run
   of `#` before other text is a Markdown heading, so permit it."
  (let [run "([-=*~_+#;\\u2500\\u2501\\u2550])\\%d{2,}"]
    (re-pattern (str "^(?!#+\\s+\\S)" (format run 1) "(?:\\s|$)"
                     "|(?:^|\\s)" (format run 2) "$"))))

(defn- decorated?
  "Return true if `text`, a comment with its semicolons, contains decoration."
  [text]
  (let [[_all semicolons content] (re-find #"^(;+)\s*(.*?)\s*$" text)]
    (and (some? semicolons)
         (or (< 3 (count semicolons))
             (boolean (re-find decoration content))))))

(defn findings
  "Return a finding for each decorated comment in `root`, the node of a file."
  [root]
  (into []
        (comp (filter #(= :comment (node/tag %)))
              (filter (comp decorated? node/string))
              (map (fn [comment-node]
                     (assoc (select-keys (meta comment-node) [:row :col])
                            :type :clj-standards/decorated-comment
                            :message (str "Separate sections with a ;;; heading, "
                                          "without decoration.")))))
        (nodes/all-nodes root)))
