(ns clj-standards.source-lint.prose
  "Find the prose in a file: comments, docstrings, and the text in tests.

   The result is a vector of paragraphs, and a paragraph is a vector of lines. A line is a
   map with `:text`, and with the `:row` and `:col` of this text in the source.

   Layout such as code examples, tables and indented text is not prose, so omit it."
  (:require
   [clj-standards.source-lint.nodes :as nodes]
   [clojure.string :as str]
   [rewrite-clj.node :as node]))

;;; Paragraphs

(def ^:private code-start
  "Regular expression for the start of a paragraph that is code, or a result."
  #"^(?:[(\[{;]|=>|#[_({'])")

(def ^:private item-marker
  "Regular expression for the mark at the start of an item in a list."
  #"^(?:[-*+•]|\d+[.)])\s+(?=\S)")

(def ^:private table-row
  "Regular expression for a line with columns.

   Some authors put two spaces after a sentence, so permit them after punctuation."
  #"[^\s.!?:,)\"'`]\s{2,}\S")

(defn- indentation
  "Return the number of spaces at the start of `text`."
  [text]
  (count (re-find #"^\s*" text)))

(defn- measured
  "Return `lines` without the spaces around their text, and with their `:indent`.

   The indent is relative to the line that has the smallest indentation."
  [lines]
  (let [texts (eduction (map :text) (remove str/blank?) lines)
        base  (transduce (map indentation) min Integer/MAX_VALUE texts)]
    (mapv (fn [{:keys [text] :as line}]
            (let [spaces (indentation text)]
              (-> line
                  (assoc :text (str/trim text) :indent (- spaces base))
                  (update :col + spaces))))
          lines)))

(defn- without-marker
  "Return `line` without its first characters, `marker`."
  [line marker]
  (-> line
      (update :text subs (count marker))
      (update :col + (count marker))))

(defn- end-paragraph
  "Return `state` with its open paragraph, if any, in `:paragraphs`."
  [{:keys [open] :as state}]
  (cond-> (assoc state :open [])
    (seq open) (update :paragraphs conj open)))

(defn- start-paragraph
  "Return `state` with a new open paragraph that starts with `line`.

   The next lines of the paragraph must have the indent `indent`."
  [state line indent]
  (assoc (end-paragraph state) :open [line] :indent indent))

(defn- add-line
  "Return `state` after the next line of a text, `line`.

   The keys of `state` are:
   - `:paragraphs`, the paragraphs that are complete
   - `:open`, the lines of the current paragraph
   - `:indent`, the indent of the current paragraph or item
   - `:skipping`, `:code` until a blank line, or `:fence` until the end of a block"
  [{:keys [open indent skipping] :as state} {:keys [text] :as line}]
  (let [marker         (re-find item-marker text)
        introduces?    #(str/ends-with? (:text %) ":")
        possible-code? (or (empty? open) (introduces? (peek open)))]
    (cond
      (re-find #"^(?:```|~~~)" text)
      (assoc (end-paragraph state) :skipping (when-not (= :fence skipping) :fence))

      (= :fence skipping)
      state

      (= "" text)
      (assoc (end-paragraph state) :skipping nil)

      (= :code skipping)
      state

      (and possible-code? (re-find code-start text))
      (assoc (end-paragraph state) :skipping :code)

      marker
      (start-paragraph state
                       (without-marker line marker)
                       (+ (:indent line) (count marker)))

      (re-find table-row text)
      (end-paragraph state)

      (and (seq open) (= indent (:indent line)))
      (update state :open conj line)

      (or (zero? (:indent line)) (= indent (:indent line)))
      (start-paragraph state line (:indent line))

      :else
      (end-paragraph state))))

(defn- paragraphs-in
  "Return the paragraphs in `lines`, the measured lines of one text."
  [lines]
  (:paragraphs (end-paragraph (reduce add-line
                                      {:paragraphs [] :open [] :indent 0}
                                      lines))))

;;; Comments

(defn- comment-line
  "Return the line in `comment-node`, or nil if it does not start with a semicolon.

   Its `:start` is the same for all the lines of a comment."
  [comment-node]
  (let [{:keys [row col]} (meta comment-node)
        [_all mark text]  (re-find #"^(;+)(.*)" (node/string comment-node))]
    (when mark
      {:row row :col (+ col (count mark)) :text text :start [col mark]})))

(defn- add-to-comments
  "Add `line` to the last of `comments`, or start a new comment."
  [comments line]
  (let [previous (peek (peek comments))]
    (if (and previous
             (= (:start previous) (:start line))
             (= (inc (:row previous)) (:row line)))
      (conj (pop comments) (conj (peek comments) line))
      (conj comments [line]))))

(defn- licence?
  "Return true if `lines`, a comment, is a licence or a copyright notice."
  [lines]
  (boolean (some #(re-find #"(?i)\b(?:copyright|licen[cs]ed?|spdx)\b" (:text %))
                 lines)))

(defn- comment-paragraphs
  "Return the paragraphs in the comments of `root`.

   Omit a licence before the first form, because its author cannot change it."
  [root]
  (let [first-row (:row (nodes/first-form-location root))
        header?   #(< (:row (peek %)) first-row)]
    (into []
          (comp (remove #(and (header? %) (licence? %)))
                (mapcat (comp paragraphs-in measured)))
          (reduce add-to-comments
                  []
                  (eduction (filter #(= :comment (node/tag %)))
                            (keep comment-line)
                            (nodes/all-nodes root))))))

;;; Strings

(defn- string-node?
  "Return true if `item` is a string."
  [item]
  (and (contains? #{:token :multi-line} (node/tag item))
       (str/starts-with? (node/string item) "\"")))

(defn- without-escapes
  "Return `text`, from the source of a string, with spaces in place of its escapes.

   Keep the length, so that each character keeps its column. Also keep an escaped
   quotation mark."
  [text]
  (str/replace text
               #"\\(?:u[0-9a-fA-F]{4}|.)"
               #(if (= "\\\"" %) " \"" (str/join (repeat (count %) " ")))))

(defn- string-paragraphs
  "Return the paragraphs in `string-node`."
  [string-node]
  (let [{:keys [row col]} (meta string-node)
        source            (node/string string-node)
        texts             (str/split (subs source 1 (dec (count source))) #"\n" -1)
        lines             (into [{:row row :col (inc col) :text (first texts)}]
                                (map-indexed (fn [index text]
                                               {:row (+ row index 1) :col 1 :text text}))
                                (rest texts))]
    ;; The indentation of the first line is before the quotation mark.
    (into []
          (map (fn [paragraph] (mapv #(update % :text without-escapes) paragraph)))
          (paragraphs-in (into (measured (subvec lines 0 1))
                               (measured (subvec lines 1)))))))

(defn- docstring-nodes
  "Return the node of the docstring of each of `definitions`.

   `forms` is a map from location to form. A definition does not give the location of
   its docstring, so find the string with the same value."
  [forms definitions]
  (into []
        (comp (filter :doc)
              ;; A `.cljc` file has a definition for each language.
              (map (juxt (juxt :row :col) :doc))
              (distinct)
              (keep (fn [[location doc]]
                      (some #(when (and (string-node? %) (= doc (node/sexpr %))) %)
                            (some-> (get forms location) (nodes/all-nodes))))))
        definitions))

(defn- test-string-nodes
  "Return the descriptions in `testing` and the messages in `is`, if they are strings.

   `test-usages` are the usages of `clojure.test` in the file, each with its `:alias`."
  [forms test-usages]
  (let [prefixes  (into #{} (mapcat (fn [usage]
                                      ["" (str (:alias usage) "/")
                                       (str (:to usage) "/")]))
                        test-usages)
        names     (fn [function] (into #{} (map #(str % function)) prefixes))
        testing?  (names "testing")
        is?       (names "is")
        candidate (fn [form]
                    (let [[function argument message]
                          (into []
                                (comp (remove nodes/skipped?) (take 3))
                                (node/children form))
                          called (some-> function (node/string))]
                      (cond
                        (testing? called) argument
                        (is? called)      message)))]
    (into []
          (comp (keep candidate) (filter string-node?))
          (vals forms))))

(defn paragraphs
  "Return the paragraphs of prose in `root`, the node of a file.

   `definitions` are the definitions of the namespaces and vars in the file, and
   `test-usages` are its usages of `clojure.test`, from the analysis data of clj-kondo."
  [root definitions test-usages]
  (let [forms (nodes/forms-by-location root)]
    (into (comment-paragraphs root)
          (mapcat string-paragraphs)
          (into (docstring-nodes forms definitions)
                (test-string-nodes forms test-usages)))))
