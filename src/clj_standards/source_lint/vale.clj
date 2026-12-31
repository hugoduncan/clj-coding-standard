(ns clj-standards.source-lint.vale
  "Check prose with Vale and the style of the standard.

   Each linter has a rule with the same name in the style. The levels in the style have
   no effect, because the source checker applies the configuration of clj-kondo."
  (:require
   [babashka.fs :as fs]
   [babashka.process :as process]
   [cheshire.core :as json]
   [clojure.java.io :as io]
   [clojure.string :as str]))

(def linters
  "Linters that use Vale."
  #{:clj-standards/contraction
    :clj-standards/long-sentence
    :clj-standards/semicolon
    :clj-standards/unapproved-word})

(def ^:private config-file
  "Name of the Vale configuration."
  "vale.ini")

(def ^:private config-files
  "Paths of the configuration and its rules, in the resources and in the copy."
  (into [config-file]
        (map #(str "styles/clj-standards/" (name %) ".yml"))
        linters))

(defn command
  "Return the path of the `vale` command, or nil if it is not on the `PATH`."
  []
  (some-> (fs/which "vale") (str)))

(defn- write-input!
  "Write the configuration, and a file for each of `paragraphs`, in `dir`.

   Vale cannot read a resource in a JAR file, so it needs a copy. The name of a file is
   the index of its paragraph. With separate files, the Markdown in one paragraph does
   not change the meaning of the next one."
  [dir paragraphs]
  (doseq [path config-files
          :let [file (fs/file dir path)]]
    (fs/create-dirs (fs/parent file))
    (spit file (slurp (io/resource (str "clj_standards/source_lint/vale/" path)))))
  (fs/create-dirs (fs/path dir "input"))
  (run! (fn [[index {:keys [lines]}]]
          (spit (fs/file dir "input" (str index ".md"))
                (str/join "\n" (eduction (map :text) lines))))
        (eduction (map-indexed vector) paragraphs)))

(defn- run-vale
  "Run the Vale command `vale` in `dir`, and return a map from file to alerts.

   Throw ExceptionInfo if Vale cannot complete."
  [vale dir]
  (let [{:keys [exit out err]}
        (process/shell {:dir (str dir) :out :string :err :string :continue true}
                       vale "--no-global" "--no-exit" "--output=JSON"
                       (str "--config=" config-file) "input")]
    (when-not (zero? exit)
      (throw (ex-info (str "Vale cannot check the prose: " (str/trim (str err out)))
                      {:exit exit})))
    (json/parse-string out)))

(defn- in-name?
  "Return true if the word that `alert` found in `text` is a part of a name.

   Examples are `:via`, `my-project/ensure` and `ensure!`, without backticks."
  [text alert]
  (let [[start end] (get alert "Span")]
    (boolean
     (or (re-find #"[\w:/.-]$" (subs text 0 (dec start)))
         ;; The words of one alert can be on two lines.
         (re-find #"^(?:[-/.]\w|[*!?])" (subs text (min end (count text))))))))

(defn- finding
  "Return the finding for `alert`, which Vale found in a paragraph, or nil for a name.

   The first argument is the paragraph."
  [{:keys [filename lines]} alert]
  (let [{:keys [row col text]} (get lines (dec (get alert "Line")))
        linter                 (keyword (str/replace-first (get alert "Check") "." "/"))]
    (when-not (and (= :clj-standards/unapproved-word linter) (in-name? text alert))
      {:type     linter
       :filename filename
       :row      row
       :col      (+ col (dec (first (get alert "Span"))))
       :message  (get alert "Message")})))

(defn findings
  "Return the findings of the Vale command `vale` in `paragraphs`, without levels.

   `paragraphs` is a vector of maps with the `:filename` and the `:lines` of a paragraph."
  [vale paragraphs]
  (let [dir (fs/create-temp-dir)]
    (try
      (write-input! dir paragraphs)
      (into []
            (mapcat (fn [[path alerts]]
                      (let [index (parse-long (fs/strip-ext (fs/file-name path)))]
                        (eduction (keep #(finding (get paragraphs index) %)) alerts))))
            (run-vale vale dir))
      (finally
        (fs/delete-tree dir)))))
