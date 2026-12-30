(ns clj-standards.source-lint.configuration
  "Apply the configuration of clj-kondo to the findings of the source checker.

   `config` is the configuration that clj-kondo returns, after all its merges. A
   namespace definition comes from the analysis data of clj-kondo.")

(defn ignores?
  "Return true if `ignore` disables `linter`.

   `ignore` is the value of `:ignore` or `:clj-kondo/ignore`: true for all linters,
   or a collection of linters."
  [ignore linter]
  (or (true? ignore)
      (and (coll? ignore) (boolean (some #(= linter %) ignore)))))

(defn excluded-file?
  "Return true if `config` tells clj-kondo not to examine the file `filename`."
  [config filename]
  (let [pattern (:exclude-files config)]
    (and (some? pattern)
         (boolean (re-find (re-pattern pattern) filename)))))

(defn- in-group?
  "Return true if the namespace in `definition` is in the namespace group `group`."
  [{:keys [pattern filename-pattern]} definition]
  (boolean
   (or (and pattern
            (re-find (re-pattern pattern) (str (:name definition))))
       (and filename-pattern
            (re-find (re-pattern filename-pattern) (:filename definition))))))

(defn- unquoted
  "Return `form` without its quote. clj-kondo needs a quote in namespace metadata."
  [form]
  (if (and (seq? form) (= 'quote (first form)))
    (second form)
    form))

(defn- applicable-configs
  "Return the configurations for the namespace in `definition`.

   A later configuration has priority over an earlier one."
  [{:keys [config-in-ns ns-groups] :as config} definition]
  (let [metadata (:meta definition)]
    (-> [config]
        (into (comp (filter #(in-group? % definition))
                    (map #(get config-in-ns (:name %))))
              ns-groups)
        (conj (get config-in-ns (:name definition))
              (unquoted (:clj-kondo/config metadata))
              {:ignore (:clj-kondo/ignore metadata)}))))

(defn level
  "Return the level of `linter` in the namespace in `definition`.

   `default-linters` gives the levels that `config` does not change."
  [default-linters config definition linter]
  (let [configs (into [{:linters default-linters}]
                      (applicable-configs config definition))]
    (if (some #(ignores? (:ignore %) linter) configs)
      :off
      (peek (into []
                  (keep #(get-in % [:linters linter :level]))
                  configs)))))
