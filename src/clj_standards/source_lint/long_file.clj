(ns clj-standards.source-lint.long-file
  "Check that a file does not have too many lines."
  (:require
   [clj-standards.source-lint.nodes :as nodes]
   [clojure.string :as str]
   [rewrite-clj.node :as node]))

(def ^:private max-lines
  "Largest number of lines that a file can have."
  800)

(defn- line-count
  "Return the number of lines in `content`, including blank lines at the end."
  [content]
  (let [line-ends (count (re-seq #"\n" content))]
    (if (or (= "" content) (str/ends-with? content "\n"))
      line-ends
      (inc line-ends))))

(defn- first-form-location
  "Return the `:row` and `:col` of the first form in `root`, or of its start."
  [root]
  (-> (into [] (comp (remove nodes/skipped?) (take 1)) (node/children root))
      (peek)
      (meta)
      (or {:row 1 :col 1})
      (select-keys [:row :col])))

(defn findings
  "Return a finding if the file with the text `content` is too long.

   `root` is the node of the file. The finding is at the first form, usually the
   `ns` form, so that a hint before this form permits the file."
  [root content]
  (let [lines (line-count content)]
    (if (< max-lines lines)
      [(assoc (first-form-location root)
              :type :clj-standards/long-file
              :message (str "Split the file, because it has " lines
                            " lines and the limit is " max-lines "."))]
      [])))
