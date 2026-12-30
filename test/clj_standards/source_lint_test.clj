(ns clj-standards.source-lint-test
  "Tests of the `source-lint` task in a project that installs it."
  (:require
   [babashka.fs :as fs]
   [babashka.process :as process]
   [clj-standards.consumer-project :refer [isolated-env source-findings
                                           with-consumer-project write-files!]]
   [clj-standards.source-lint :as source-lint]
   [clojure.string :as str]
   [clojure.test :refer [deftest is testing]]))

(def ^:private example-dir
  "Example project without findings of the source checker."
  "corpus/defmulti")

(def ^:private uncommented-test
  "Text of a file with one finding, a test without an intention comment."
  "(ns example (:require [clojure.test :as t]))\n(t/deftest a (t/is true))\n")

(def ^:private blank-lines
  "Text that makes each file longer than the limit."
  (str/join (repeat 800 "\n")))

;;; Task

(defn- install-task!
  "Register `source-lint` in the `bb.edn` file of `project-dir`.

   `task-options` is the argument of the task."
  [project-dir task-options]
  (spit (fs/file project-dir "bb.edn")
        (pr-str
         {:deps  {'io.github.hugoduncan/clj-coding-standard
                  {:local/root (str (fs/absolutize "."))}}
          :tasks {'source-lint
                  {:requires '([clj-standards.source-lint :as source-lint])
                   :task     (list 'source-lint/run task-options)}}})))

(defn- run-source-lint
  "Install the task in `project-dir`, run it and return `:exit`, `:out` and `:err`.

   `args` are the arguments on the command line."
  [project-dir task-options & args]
  (install-task! project-dir task-options)
  (select-keys (apply process/shell
                      {:dir       (str project-dir)
                       :out       :string
                       :err       :string
                       :continue  true
                       :extra-env (isolated-env project-dir)}
                      "bb" "source-lint" args)
               [:exit :out :err]))

(defn- reported-files
  "Return the filename in each finding of `result`, in the order of the output."
  [result]
  (into []
        (map #(first (str/split % #":")))
        (pop (str/split-lines (:out result)))))

(deftest source-lint-reports-each-finding-and-fails
  ;; A commit hook needs the exit code. A person or an agent needs the location,
  ;; the correction, and the rule identifier for an opt-out.
  (testing "source-lint writes the findings in order of location, and a summary"
    (with-consumer-project [project-dir {:example-dir example-dir}]
      (write-files! project-dir
                    {"test/a_test.clj" (str uncommented-test ";; ----\n")})
      (is (= {:exit 3
              :out  (str "test/a_test.clj:2:12: error: Give the intention of the "
                         "test in a comment before its first form. "
                         "[:clj-standards/missing-intention-comment]\n"
                         "test/a_test.clj:3:1: error: Separate sections with a ;;; "
                         "heading, without decoration. "
                         "[:clj-standards/decorated-comment]\n"
                         "errors: 2, warnings: 0\n")
              :err  ""}
             (run-source-lint project-dir {}))))))

(deftest source-lint-without-violations-succeeds
  ;; A project that obeys the rules must pass its commit hook.
  (testing "source-lint in a project without violations exits with 0"
    (with-consumer-project [project-dir {:example-dir example-dir}]
      (is (= {:exit 0 :out "errors: 0, warnings: 0\n" :err ""}
             (run-source-lint project-dir {}))))))

(deftest source-lint-result-obeys-the-configured-level
  ;; D6 uses the exit code to stop a commit.
  (doseq [[level exit-code summary] [[:off 0 "errors: 0, warnings: 0"]
                                     [:info 0 "errors: 0, warnings: 0"]
                                     [:warning 2 "errors: 0, warnings: 1"]
                                     [:error 3 "errors: 1, warnings: 0"]]]
    (testing (str "a finding with the level " level)
      (with-consumer-project
        [project-dir {:example-dir  example-dir
                      :local-config {:linters
                                     {:clj-standards/missing-intention-comment
                                      {:level level}}}}]
        (write-files! project-dir {"test/a_test.clj" uncommented-test})
        (let [{:keys [exit out]} (run-source-lint project-dir {})]
          (testing "gives the exit code"
            (is (= exit-code exit)))
          (testing "is in the count for its level"
            (is (= summary (peek (str/split-lines out))))))))))

(deftest source-lint-ignores-the-configuration-in-the-home-directory
  ;; A commit hook must give the same result for each author of a project.
  (testing "a check that is off in the home directory gives a finding"
    (with-consumer-project [project-dir {:example-dir example-dir}]
      (write-files! project-dir
                    {"test/a_test.clj" uncommented-test
                     ".xdg/clj-kondo/config.edn"
                     (pr-str {:linters {:clj-standards/missing-intention-comment
                                        {:level :off}}})})
      (is (= ["test/a_test.clj"]
             (reported-files (run-source-lint project-dir {})))))))

;;; Configuration

(defn- configured-findings
  "Return the findings, as pairs of type and level, for a file with violations.

   The file is a long test with one violation of each check. The options are:
   - `:local-config`, the clj-kondo configuration of the project
   - `:ns-metadata`, text of the attribute map of the namespace
   - `:hint`, text before the namespace, and before the comment and the test"
  [{:keys [local-config ns-metadata hint]}]
  (with-consumer-project [project-dir {:example-dir  example-dir
                                       :local-config local-config}]
    (let [path "test/example/word_test.clj"]
      (write-files! project-dir
                    {path (str hint
                               "\n(ns example.word-test " ns-metadata
                               " (:require [clojure.test :as t]))\n"
                               hint
                               "\n;; ----\n"
                               "(t/deftest a (t/testing \"a\"\n"
                               "  (t/is (fn [b] (fn [b] b)))))\n"
                               blank-lines)})
      (into #{}
            (map (juxt :type :level))
            (source-findings project-dir [path])))))

(def ^:private default-findings
  "Findings of the example file when a project changes nothing."
  #{[:clj-standards/decorated-comment :error]
    [:clj-standards/long-file :error]
    [:clj-standards/missing-intention-comment :error]
    [:clj-standards/shadowed-local :error]})

(deftest each-clj-kondo-mechanism-disables-only-the-specified-check
  ;; D13: an author disables a source check in the same way as a clj-kondo linter,
  ;; and D6 requires that the other checks stay on.
  (testing "without configuration, the file has a finding of each check"
    (is (= default-findings (configured-findings {})))
    (is (= (into #{} (map key) source-lint/default-linters)
           (into #{} (map first) default-findings))))
  (doseq [linter       (keys source-lint/default-linters)
          :let         [off {:linters {linter {:level :off}}}]
          [label options]
          {":linters in the project"
           {:local-config off}
           ":ignore in the project"
           {:local-config {:ignore [linter]}}
           ":config-in-ns for the namespace"
           {:local-config {:config-in-ns {'example.word-test off}}}
           ":ignore in :config-in-ns"
           {:local-config {:config-in-ns {'example.word-test {:ignore [linter]}}}}
           "a group of namespaces by name"
           {:local-config {:ns-groups    [{:name 'examples :pattern "^example\\."}]
                           :config-in-ns {'examples off}}}
           "a group of namespaces by file"
           {:local-config {:ns-groups    [{:name             'words
                                           :filename-pattern "word_test"}]
                           :config-in-ns {'words off}}}
           "configuration in the metadata of the namespace"
           {:ns-metadata (str "{:clj-kondo/config '" (pr-str off) "}")}
           ":clj-kondo/ignore in the metadata of the namespace"
           {:ns-metadata (str "{:clj-kondo/ignore [" linter "]}")}
           "a hint before the form"
           {:hint (str "#_{:clj-kondo/ignore [" linter "]}")}}]
    (testing (str label " disables only " linter)
      (is (= (disj default-findings [linter :error])
             (configured-findings options))))))

(deftest clj-kondo-mechanisms-without-linter-names-disable-all-checks
  ;; clj-kondo permits this notation, and a source check must not be different.
  (doseq [[label options]
          {":ignore in the project" {:local-config {:ignore true}}
           "the metadata of the namespace"
           {:ns-metadata "{:clj-kondo/ignore true}"}
           "a hint before the form"  {:hint "#_:clj-kondo/ignore"}
           "a hint with a space"     {:hint "#_ :clj-kondo/ignore"}
           ":exclude-files"          {:local-config {:exclude-files "word_test"}}}]
    (testing (str label " disables all checks")
      (is (= #{} (configured-findings options))))))

(deftest hint-without-a-value-has-no-effect
  ;; clj-kondo reads this incorrect hint and does not apply it. It must not stop the
  ;; checker, or hide a finding.
  (testing "a hint that is a map with only a key disables no check"
    (is (= default-findings
           (configured-findings {:hint "#_{:clj-kondo/ignore}"})))))

(deftest more-specific-configuration-has-priority
  ;; A project can turn off a check, and then correct one namespace at a time.
  ;; clj-kondo has the same order of priority.
  (let [linter       :clj-standards/decorated-comment
        at-level     (fn [level] {:linters {linter {:level level}}})
        with-group   (assoc (at-level :off)
                            :ns-groups    [{:name 'examples :pattern "^example"}]
                            :config-in-ns {'examples (at-level :info)})
        with-ns      (assoc-in with-group
                               [:config-in-ns 'example.word-test]
                               (at-level :warning))
        ;; clj-kondo also permits this configuration without a quote.
        with-ns-meta (str "{:clj-kondo/config " (pr-str (at-level :error)) "}")]
    (doseq [[label level options]
            [["a group of namespaces has priority over the project"
              :info {:local-config with-group}]
             ["a namespace has priority over its group"
              :warning {:local-config with-ns}]
             ["the metadata of a namespace has priority over the project files"
              :error {:local-config with-ns :ns-metadata with-ns-meta}]]]
      (testing label
        (is (= (conj (disj default-findings [linter :error]) [linter level])
               (configured-findings options)))))))

(deftest configuration-for-a-namespace-applies-to-its-part-of-a-file
  ;; A file can have more than one namespace. The comments above the first one,
  ;; such as a licence, have no other namespace.
  (doseq [[label namespace-name expected-rows]
          [["the first namespace, with the comments above it" 'example.one [5]]
           ["the second namespace" 'example.two [1 3]]]]
    (testing (str "a check that is off for " label)
      (with-consumer-project
        [project-dir {:example-dir  example-dir
                      :local-config {:config-in-ns
                                     {namespace-name
                                      {:linters {:clj-standards/decorated-comment
                                                 {:level :off}}}}}}]
        (write-files! project-dir
                      {"src/example.clj" (str ";; ----\n(ns example.one)\n"
                                              ";; ----\n(ns example.two)\n"
                                              ";; ----\n")})
        (is (= expected-rows
               (mapv :row (source-findings project-dir ["src/example.clj"]))))))))

(deftest configuration-for-another-namespace-has-no-effect
  ;; An opt-out must stay as narrow as its author wrote it.
  (testing "configuration of a different namespace and group changes nothing"
    (is (= default-findings
           (configured-findings
            {:local-config {:ns-groups    [{:name 'others :pattern "^other"}]
                            :config-in-ns {'other.word-test {:ignore true}
                                           'others          {:ignore true}}}})))))

;;; Tests from hooks

(deftest test-with-the-location-of-another-node-has-no-finding
  ;; A clj-kondo hook can give a test the location of its name. The checker then
  ;; cannot find the form of the test, so it must not report a missing comment.
  (with-consumer-project
    [project-dir {:example-dir  example-dir
                  :local-config {:hooks {:analyze-call
                                         {'example/define-test
                                          'hooks.example/define-test}}}}]
    (write-files!
     project-dir
     {".clj-kondo/hooks/example.clj"
      (pr-str '(ns hooks.example (:require [clj-kondo.hooks-api :as api]))
              '(defn define-test [{:keys [node]}]
                 (let [name-node (second (:children node))]
                   {:node (with-meta
                            (api/list-node
                             [(api/token-node 'clojure.test/deftest) name-node])
                            (meta name-node))})))
      "test/example.clj"
      (str "(ns example (:require [clojure.test :as t]))\n"
           "(defmacro define-test [n] `(t/deftest ~n))\n"
           "(define-test a)\n"
           "(t/deftest b)\n")})
    (testing "only the test with its own location has a finding"
      (is (= [4] (mapv :row (source-findings project-dir ["test/example.clj"])))))))

;;; Long files

(defn- long-file-locations
  "Return the `[row col]` of each long-file finding in a file with `content`.

   `filename` is the name of the file, and `local-config` is the clj-kondo
   configuration of the project."
  [filename content local-config]
  (with-consumer-project [project-dir {:example-dir  example-dir
                                       :local-config local-config}]
    (let [path (str "src/" filename)]
      (write-files! project-dir {path content})
      (into []
            (comp (filter #(= :clj-standards/long-file (:type %)))
                  (map (juxt :row :col)))
            (source-findings project-dir [path])))))

(deftest long-file-finding-is-at-the-first-form
  ;; The location controls which hints apply. A hint for one form must not permit
  ;; a long file, and a script without a namespace must also have a location.
  (doseq [[label expected filename content]
          [["the ns form after a comment and an ignored form" [[3 1]] "a.clj"
            (str ";; Licence\n#_ignored\n(ns a)" blank-lines)]
           ["the first form of a script" [[3 1]] "a.bb"
            (str "#!/usr/bin/env bb\n\n(println 1)" blank-lines)]
           ["the first line without forms" [[1 1]] "a.clj"
            (str ";; Empty\n" blank-lines)]
           ["the ns form, if the last line has no newline" [[1 1]] "a.clj"
            (str "(ns a)" blank-lines ";; End")]
           ["the ns form, despite a hint for the last form" [[1 1]] "a.clj"
            (str "(ns a)" blank-lines "#_:clj-kondo/ignore\n(def b 1)")]]]
    (testing (str "a long file has one finding at " label)
      (is (= expected (long-file-locations filename content {}))))))

(deftest long-file-permits-an-excluded-file
  ;; Some files cannot be split, such as generated data. The author needs an
  ;; opt-out for one file or a group of files.
  (doseq [[label filename content local-config]
          [["a hint before the ns form" "a.clj"
            (str ";; Data\n#_{:clj-kondo/ignore [:clj-standards/long-file]}\n(ns a)"
                 blank-lines)
            {}]
           ["a hint before the first form of a script" "a.bb"
            (str "#!/usr/bin/env bb\n"
                 "#_{:clj-kondo/ignore [:clj-standards/long-file]}\n(println 1)"
                 blank-lines)
            {}]
           ["a group by file, for a script without a namespace" "a.bb"
            (str "(println 1)" blank-lines)
            {:ns-groups    [{:name 'long-files :filename-pattern "src/a\\.bb$"}]
             :config-in-ns {'long-files
                            {:linters {:clj-standards/long-file {:level :off}}}}}]]]
    (testing (str label " permits a long file")
      (is (= [] (long-file-locations filename content local-config))))))

;;; Shadowed locals

(defn- shadowed-local-rows
  "Return the row of each shadowed-local finding for the file `path`.

   `contents` is a map from the path of each file in the project to its text. Run the
   checker two times, because clj-kondo uses the syntax of macros from the second run."
  [contents path]
  (with-consumer-project [project-dir {:example-dir example-dir}]
    (write-files! project-dir contents)
    (source-findings project-dir ["src"])
    (into []
          (comp (filter #(= :clj-standards/shadowed-local (:type %)))
                (filter #(= path (:filename %)))
                (map :row))
          (source-findings project-dir ["src"]))))

(deftest shadowed-local-in-a-portable-file-has-one-finding
  ;; clj-kondo analyses a .cljc file one time for each language. The locals of
  ;; different languages do not hide each other.
  (testing "a .cljc file has one finding, for the local in both languages"
    (is (= [2]
           (shadowed-local-rows
            {"src/a.cljc" (str "(ns a)\n"
                               "(defn b [c] [c (fn [c] c)])\n"
                               "(defn d [] #?(:clj (fn [e] e) :cljs (fn [e] e)))\n")}
            "src/a.cljc")))))

(deftest shadowed-local-ignores-the-names-that-a-macro-makes
  ;; An author cannot rename a local that is not in the source. Nested calls of a
  ;; macro make the same name two times.
  (testing "nested calls of a macro have a finding only for a name in the source"
    (is (= [5]
           (shadowed-local-rows
            {"src/a.clj" (str "(ns a)\n"
                              "(defmacro with-value\n"
                              "  {:clj-kondo/macroexpand-hook true}\n"
                              "  [[n v] & body] `(let [v# ~v ~n v#] ~@body))\n")
             "src/b.clj" (str "(ns b (:require [a]))\n"
                              "(defn c [d]\n"
                              "  (a/with-value [e d]\n"
                              "    [(a/with-value [f e] f)\n"
                              "     (a/with-value [e 1] e)\n"
                              "     e]))\n")}
            "src/b.clj")))))

;;; Input

(deftest source-lint-examines-only-the-selected-paths
  ;; A person can examine one file, and a project can have other directories.
  (with-consumer-project [project-dir {:example-dir example-dir}]
    (write-files! project-dir {"src/a.clj"  uncommented-test
                               "test/b.bb"  uncommented-test
                               "other/c.bb" uncommented-test})
    (doseq [[label expected task-options args]
            [["the default paths are src and test"
              ["src/a.clj" "test/b.bb"] {} []]
             ["the option :default-paths replaces the built-in paths"
              ["other/c.bb"] {:default-paths ["other"]} []]
             ["paths on the command line replace the default paths"
              ["test/b.bb"] {:default-paths ["other"]} ["test/b.bb"]]]]
      (testing label
        (is (= expected
               (reported-files
                (apply run-source-lint project-dir task-options args))))))))

(deftest source-lint-result-does-not-depend-on-the-notation-of-paths
  ;; A shell, a person and a commit hook write the same path differently.
  (with-consumer-project [project-dir {:example-dir example-dir}]
    (write-files! project-dir {"src/a.clj" uncommented-test
                               "test/b.bb" uncommented-test})
    (doseq [paths [["."]
                   ["test" "src"]
                   ["./src" "test/"]
                   ["src/../src" "test"]
                   ["./src/a.clj" "./test/b.bb"]
                   ["src" "./src" "test" "test/b.bb"]]]
      (testing (str "the paths " paths " give each file one time, in order")
        (is (= ["src/a.clj" "test/b.bb"]
               (reported-files (apply run-source-lint project-dir {} paths))))))
    (testing "an absolute path gives an absolute filename"
      (let [file (str (fs/path project-dir "src" "a.clj"))]
        (is (= [file] (reported-files (run-source-lint project-dir {} file))))))))

(deftest source-lint-examines-each-file-once-at-any-depth
  ;; The checker gives clj-kondo the directories that contain files, which can be in
  ;; each other. A file must not be absent from the result, or be there two times.
  (with-consumer-project [project-dir {:example-dir example-dir}]
    (let [filenames ["root_test.clj" "test/a_test.clj" "test/b/c/d_test.clj"
                     "test/b/c/script_test.bb"]]
      (write-files! project-dir (zipmap filenames (repeat uncommented-test)))
      (testing "the current directory gives one finding for each file"
        (is (= filenames
               (reported-files (run-source-lint project-dir {} "."))))))))

(deftest source-lint-does-not-examine-the-siblings-of-a-selected-file
  ;; A person who corrects one file must not get the errors of other files.
  (with-consumer-project [project-dir {:example-dir example-dir}]
    (write-files! project-dir {"src/broken.clj"   "(ns broken"
                               "src/selected.clj" "(ns selected)\n"})
    (testing "a syntax error in a sibling file has no effect"
      (is (= {:exit 0 :out "errors: 0, warnings: 0\n" :err ""}
             (run-source-lint project-dir {} "src/selected.clj"))))))

(deftest source-lint-ignores-errors-in-files-of-other-types
  ;; clj-kondo also reads the data files next to source files. An error in them is
  ;; not a finding of this checker.
  (with-consumer-project [project-dir {:example-dir example-dir}]
    (write-files! project-dir {"src/valid.clj"  "(ns valid)\n"
                               "src/broken.edn" "{:a"})
    (testing "a syntax error in a data file has no effect"
      (is (= {:exit 0 :out "errors: 0, warnings: 0\n" :err ""}
             (run-source-lint project-dir {} "src"))))))

(deftest source-lint-ignores-errors-in-files-that-it-does-not-select
  ;; clj-kondo reads the hidden directories next to a source file. The checker does
  ;; not select them, so their errors must not depend on such a file.
  (with-consumer-project [project-dir {:example-dir example-dir}]
    (write-files! project-dir {"root.clj"           "(ns root)\n"
                               ".hidden/broken.clj" "(ns broken"})
    (testing "a syntax error in a hidden directory has no effect"
      (is (= {:exit 0 :out "errors: 0, warnings: 0\n" :err ""}
             (run-source-lint project-dir {} "."))))))

(deftest source-lint-examines-linked-directories
  ;; A project can share source with a symbolic link. Without a check of the link,
  ;; the project would pass with violations.
  (with-consumer-project [project-dir {:example-dir example-dir}]
    (write-files! project-dir {"shared/a.clj" uncommented-test
                               "test/b.clj"   uncommented-test})
    (fs/create-sym-link (fs/path project-dir "linked") "shared")
    (fs/create-sym-link (fs/path project-dir "test" "nested") "../shared")
    ;; A link to its parent makes a cycle, which must not stop the checker.
    (fs/create-sym-link (fs/path project-dir "test" "cycle") ".")
    (testing "a path that is a link gives the findings of its files"
      (is (= ["linked/a.clj"]
             (reported-files (run-source-lint project-dir {} "linked")))))
    (testing "a link in a directory gives the findings of its files"
      (is (= ["test/b.clj" "test/nested/a.clj"]
             (reported-files (run-source-lint project-dir {} "test")))))))

(deftest linked-file-has-each-finding-one-time
  ;; clj-kondo examines a file one time, although links give it more than one name.
  ;; The checker must use the same name, or it cannot find the tests of the file.
  (with-consumer-project [project-dir {:example-dir example-dir}]
    (write-files! project-dir {"shared/a.clj" (str uncommented-test ";; ----\n")
                               "test/b.clj"   "(ns b)\n"})
    (fs/create-sym-link (fs/path project-dir "test" "nested") "../shared")
    (doseq [paths [["."] ["shared" "test"] ["test" "shared"]]]
      (testing (str "the paths " paths " give the findings for the name without a link")
        (is (= ["shared/a.clj" "shared/a.clj"]
               (reported-files (apply run-source-lint project-dir {} paths))))))))

(deftest exclusion-of-a-link-does-not-exclude-its-file
  ;; An opt-out must stay as narrow as its author wrote it.
  (with-consumer-project
    [project-dir {:example-dir  example-dir
                  :local-config {:exclude-files "^test/nested"}}]
    (write-files! project-dir {"shared/a.clj" uncommented-test
                               "test/b.clj"   "(ns b)\n"})
    (fs/create-sym-link (fs/path project-dir "test" "nested") "../shared")
    (testing "the file has a finding for its other name"
      (is (= ["shared/a.clj"]
             (reported-files (run-source-lint project-dir {} "test" "shared")))))
    (testing "the excluded name has no finding"
      (is (= [] (reported-files (run-source-lint project-dir {} "test")))))))

(deftest linked-file-has-findings-for-each-type-of-link
  ;; clj-kondo can use a name that the checker does not select. The checker must then
  ;; also find the tests of the file.
  (doseq [[label link target paths]
          [["a link to a file" "test/a.clj" "../shared/a.clj" ["shared" "test"]]
           ["a hidden link to a file" "test/.a.clj" "../shared/a.clj" ["shared" "test"]]
           ["a hidden link to a directory" "test/.link" "../shared" ["shared" "test"]]]]
    (testing label
      (with-consumer-project [project-dir {:example-dir example-dir}]
        (write-files! project-dir {"shared/a.clj" uncommented-test
                                   "test/b.clj"   "(ns b)\n"})
        (fs/create-sym-link (fs/path project-dir link) target)
        (testing "gives one finding"
          (is (= ["shared/a.clj"]
                 (reported-files (apply run-source-lint project-dir {} paths)))))))))

(deftest file-with-an-absolute-and-a-relative-path-has-one-finding
  ;; A script can combine paths from different sources.
  (with-consumer-project [project-dir {:example-dir example-dir}]
    (write-files! project-dir {"src/sub/a.clj" uncommented-test})
    (let [absolute (str (fs/path project-dir "src" "sub"))]
      (testing "the finding has the name from the first path"
        (is (= [(str (fs/path absolute "a.clj"))]
               (reported-files (run-source-lint project-dir {} absolute "src"))))))))

(deftest parent-of-a-linked-directory-is-in-the-target-of-the-link
  ;; If the checker removed `link/..` from the path, it would examine the project
  ;; directory, which contains a different file with the same name.
  (with-consumer-project [project-dir {:example-dir example-dir}]
    (write-files! project-dir {"a.clj"            "(ns a)\n;; ----\n"
                               "other/a.clj"      uncommented-test
                               "other/deep/b.clj" "(ns b)\n"})
    (fs/create-sym-link (fs/path project-dir "link") "other/deep")
    (doseq [path ["link/../a.clj" "link/.."]]
      (testing (str "the path " path " gives the finding of the file")
        (is (= [(str (fs/path (fs/real-path project-dir) "other" "a.clj"))]
               (reported-files (run-source-lint project-dir {} path))))))))

(deftest exclude-files-applies-to-all-the-checks-of-a-file
  ;; clj-kondo and the checker must compare the pattern with the same name.
  (with-consumer-project
    [project-dir {:example-dir  example-dir
                  :local-config {:exclude-files "/a\\.clj$"}}]
    (write-files! project-dir {"a.clj"     (str uncommented-test ";; ----\n")
                               "src/a.clj" (str uncommented-test ";; ----\n")})
    (testing "a pattern with a directory excludes no check of a file without one"
      (is (= ["a.clj" "a.clj"]
             (reported-files (run-source-lint project-dir {} ".")))))))

(deftest source-lint-ignores-a-directory-with-the-name-of-a-source-file
  ;; The extension of a directory does not make it a file.
  (with-consumer-project [project-dir {:example-dir example-dir}]
    (write-files! project-dir {"src/data.clj/a.clj" uncommented-test})
    (testing "only the file in the directory has a finding"
      (is (= ["src/data.clj/a.clj"]
             (reported-files (run-source-lint project-dir {} "src")))))))

(deftest exclude-files-permits-a-file-of-a-different-type
  ;; A commit hook can give all the changed files. An exclusion must not hide an
  ;; incorrect path.
  (with-consumer-project
    [project-dir {:example-dir  example-dir
                  :local-config {:exclude-files "notes|absent"}}]
    (write-files! project-dir {"notes.md" "# Notes\n"})
    (testing "only the path that does not exist has a finding, one time"
      (is (= ["absent"]
             (reported-files
              (run-source-lint project-dir {} "notes.md" "absent" "./absent")))))))

(deftest source-lint-checks-the-comments-of-a-file-with-a-syntax-error
  ;; clj-kondo gives the type `:syntax` also to errors in forms that it can read. An
  ;; author must see all the findings in one run.
  (with-consumer-project [project-dir {:example-dir example-dir}]
    (write-files! project-dir {"src/a.clj" "(ns a)\n(let [b] b)\n;; ----\n"})
    (testing "the file has the finding of clj-kondo and of the check"
      (is (= [[2 :syntax] [3 :clj-standards/decorated-comment]]
             (mapv (juxt :row :type) (source-findings project-dir ["src"])))))))

(defn- nested-calls
  "Return the text of a file that contains `depth` nested function calls."
  [depth]
  (str "(ns broken)\n(def a "
       (str/join (repeat depth "(inc ")) "0" (str/join (repeat depth ")")) ")\n"))

;; The depth that causes a stack overflow depends on the computer, from 300 calls on macOS
;; to more than 4,000 on Linux. Thus use a depth that is too large for all computers.
(def ^:private too-deep
  "Number of nested calls that no tool can read."
  100000)

(def ^:private deep-hook
  "Text of a clj-kondo hook that makes only clj-kondo fail, on a file that is not deep."
  (pr-str '(ns hooks.deep (:require [clj-kondo.hooks-api :as api]))
          (list 'defn 'expand '[_]
                {:node (list 'reduce
                             '(fn [node _]
                                (api/list-node [(api/token-node 'inc) node]))
                             '(api/token-node 0)
                             (list 'range too-deep))})))

(deftest unreadable-file-does-not-hide-the-findings-of-other-files
  ;; The checker must report each file that it or clj-kondo cannot read, at any level
  ;; of `:syntax`, because the file has no complete check.
  (doseq [[label level content location]
          [["a syntax error that clj-kondo does not report" :off
            "(ns broken)\n(foo" [2 5]]
           ["a syntax error with a level that does not stop a commit" :info
            "(ns broken)\n(foo" [2 5]]
           ["a token with a location in a different format" :off
            "(ns broken)\n(def a ::)" [2 10]]
           ["a symbol that prevents clj-kondo from returning its findings" :off
            "(ns broken)\n(def a b/)" [0 0]]
           ["a hint that the checker cannot read" :off
            "#_{:clj-kondo/ignore [{:a}]}\n(ns broken)\n" [0 0]]
           ["nested forms that only clj-kondo cannot read" :error
            "(ns broken)\n(declare deep)\n(deep)" [0 0]]
           ["nested forms that no tool can read" :error
            (nested-calls too-deep) [0 0]]]]
    (testing label
      (with-consumer-project [project-dir {:example-dir  example-dir
                                           :local-config
                                           {:linters {:syntax {:level level}}
                                            :hooks   {:analyze-call
                                                      {'broken/deep
                                                       'hooks.deep/expand}}}}]
        (write-files! project-dir {".clj-kondo/hooks/deep.clj" deep-hook
                                   "src/broken.clj"            content
                                   "src/valid.clj"             uncommented-test})
        (let [{broken "src/broken.clj" valid "src/valid.clj"}
              (group-by :filename (source-findings project-dir ["src"]))]
          (testing "gives an error for the file"
            (is (= [[:error location]]
                   (into []
                         (comp (filter #(= :file (:type %)))
                               (map (juxt :level (juxt :row :col))))
                         broken))))
          (testing "does not hide the finding of the other file"
            (is (= [:clj-standards/missing-intention-comment]
                   (mapv :type valid)))))))))

(deftest source-lint-succeeds-without-source-files
  ;; A new project can have no source files.
  (with-consumer-project [project-dir {:example-dir example-dir}]
    (fs/create-dirs (fs/path project-dir "empty"))
    (testing "an empty directory has no findings"
      (is (= {:exit 0 :out "errors: 0, warnings: 0\n" :err ""}
             (run-source-lint project-dir {} "empty"))))
    (testing "a project without the default paths has nothing to check"
      (is (= {:exit 0 :out "No paths to check.\n" :err ""}
             (run-source-lint project-dir {:default-paths ["absent"]}))))))

(deftest source-lint-fails-for-input-that-it-cannot-check
  ;; If the checker ignored this input, a project would pass without a check.
  (with-consumer-project [project-dir {:example-dir example-dir}]
    (write-files! project-dir {"src/broken.clj" "(ns broken"
                               "notes.md"       "# Notes\n"})
    (doseq [[label path location]
            [["a file with a syntax error" "src" "src/broken.clj:1:1: error: "]
             ["a file of a different type" "notes.md" "notes.md:0:0: error: "]
             ["a path that does not exist" "absent" "absent:0:0: error: "]
             ["a path through a directory that does not exist" "absent/../src"
              "absent/../src:0:0: error: "]]]
      (testing (str label " gives an error")
        (let [{:keys [exit out]} (run-source-lint project-dir {} path)]
          (is (= 3 exit))
          (is (str/includes? out location)))))
    (testing "an option is not a path"
      (is (= {:exit 1 :out "" :err "Invalid argument: --fix\n"}
             (run-source-lint project-dir {} "src" "--fix"))))))
