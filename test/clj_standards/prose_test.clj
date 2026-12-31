(ns clj-standards.prose-test
  "Tests of the checks of prose in a project that installs the source checker."
  (:require
   [babashka.fs :as fs]
   [clj-standards.consumer-project :refer [run-source-lint run-source-lint-with-env
                                           source-findings
                                           with-consumer-project write-files!]]
   [clojure.string :as str]
   [clojure.test :refer [deftest is testing]]))

(def ^:private example-dir
  "Example project without findings of the source checker."
  "corpus/defmulti")

(def ^:private contraction-file
  "Text of a file with one finding of Vale."
  "(ns a)\n;; Don't.\n")

(defn- contraction-locations
  "Return the `[row col]` of each contraction in the prose of a file.

   `content` is the text of the file, and `extension` its type."
  [content extension]
  (with-consumer-project [project-dir {:example-dir example-dir}]
    (let [path (str "src/a." extension)]
      (write-files! project-dir {path content})
      ;; clj-kondo uses the syntax of macros from the second run.
      (source-findings project-dir [path])
      (into []
            (comp (filter #(= :clj-standards/contraction (:type %)))
                  (map (juxt :row :col)))
            (source-findings project-dir [path])))))

;;; Extraction

(deftest prose-check-examines-each-type-of-prose
  ;; Each form of documentation is prose. The location must be exact, because an author
  ;; and a hint use it.
  (doseq [[label expected lines]
          [["a docstring in metadata" [[1 14]]
            ["(def ^{:doc \"Don't.\"} b 1)"]]
           ["a docstring in the attributes of a namespace" [[1 14]]
            ["(ns a {:doc \"Don't.\"})"]]
           ["the docstring of a macro that declares its syntax" [[3 14]]
            ["(defmacro define {:clj-kondo/lint-as 'clojure.core/defn}"
             "  [& body] `(defn ~@body))"
             "(define b \"  Don't.\" [])"]]
           ["a docstring after an equal string" [[2 9]]
            ["(def b \"Other.\")"
             "(def c \"Don't.\" \"Don't.\")"]]
           ["a comment in a form" [[2 6]]
            ["(def b"
             "  ;; Don't."
             "  1)"]]
           ["a description and a message, with an alias" [[2 13] [2 35]]
            ["(ns a (:require [clojure.test :as t]))"
             "(t/testing \"don't\" (t/is (= 1 1) \"can't\"))"]]
           ["a description and a message, without an alias" [[2 11] [2 31]]
            ["(ns a (:require [clojure.test :refer [is testing]]))"
             "(testing \"don't\" (is (= 1 1) \"it's a\"))"]]
           ["a description with the full name of the function" [[2 24]]
            ["(ns a (:require [clojure.test]))"
             "(clojure.test/testing \"don't\")"]]
           ["text after an escaped character" [[1 16]]
            ["(def b \"The\\t\\\"Don't\\\".\" 1)"]]
           ["text after code, a table and a block" [[9 4]]
            [";; Call it:"
             ";; (b \"don't\")"
             ";;"
             ";; ~~~"
             ";; don't"
             ""
             ";; ~~~"
             ";; ~~~"
             ";; Don't."]]
           ["each item of a list, with its other lines" [[2 6] [3 6] [4 7] [5 4]]
            [";; The items are:"
             ";; - Don't,"
             ";;   don't"
             ";; 1. don't"
             ";; Don't."]]]]
    (testing (str "a contraction has a finding in " label)
      (is (= expected (contraction-locations (str/join "\n" lines) "clj"))))))

(deftest prose-check-omits-text-that-is-not-prose
  ;; A false finding makes a project turn off the check. An author cannot correct code,
  ;; data or a licence.
  (doseq [[label extension lines]
          [["a string" "clj"
            ["(def b \"Don't.\")"]]
           ["a string that code calculates" "clj"
            ["(ns a (:require [clojure.test :as t]))"
             "(t/testing (str \"don't\" 1))"]]
           ["the argument of another function with the same name" "clj"
            ["(defn testing [b] b)"
             "(testing \"don't\")"]]
           ["the expected value in an assertion" "clj"
            ["(ns a (:require [clojure.test :as t]))"
             "(t/is (= \"don't\" (str 1)))"]]
           ["a licence before the first form" "clj"
            [";; Copyright (c) A. Person."
             ";; Don't remove this."
             "(ns a)"]]
           ["the first line of a script" "bb"
            ["#!/usr/bin/env don't"
             "(ns a)"]]
           ["inline code" "clj"
            [";; The text `don't` is code."]]
           ["a paragraph that is code" "clj"
            [";; (b \"don't\")"
             ";; don't"]]
           ["indented text" "clj"
            [";; The result is:"
             ";;   don't"]]
           ["a table" "clj"
            [";; name   meaning"
             ";; don't  a word"]]
           ["a fenced block" "clj"
            [";; ```"
             ";; don't"
             ";;"
             ";; don't"
             ";; ```"]]]]
    (testing (str "a contraction has no finding in " label)
      (is (= [] (contraction-locations (str/join "\n" lines) extension))))))

(deftest prose-in-a-portable-file-has-each-finding-one-time
  ;; clj-kondo analyses a .cljc file one time for each language.
  (testing "a .cljc file has one finding for each docstring and description"
    (is (= [[2 9] [3 13]]
           (contraction-locations
            (str "(ns a (:require [clojure.test :as t]))\n"
                 "(def b \"Don't.\" 1)\n"
                 "(t/testing \"don't\")\n")
            "cljc")))))

(deftest finding-of-two-lines-is-at-its-first-line
  ;; An author can put any words of a sentence on the next line.
  (with-consumer-project [project-dir {:example-dir example-dir}]
    (write-files! project-dir {"src/a.clj" "(ns a)\n;; Do it prior\n;; to this.\n"})
    (testing "a phrase on two lines has the location of its first word"
      (is (= [[2 10 "Write `before` in place of `prior to`."]]
             (mapv (juxt :row :col :message)
                   (source-findings project-dir ["src/a.clj"])))))))

;;; Vale

(defn- commands-without-vale!
  "Make a directory in `project-dir` with the commands of the task, except `vale`.

   Return the path of the directory, for use as the `PATH`."
  [project-dir]
  (let [dir (fs/absolutize (fs/path project-dir ".commands"))]
    (fs/create-dirs dir)
    (doseq [command ["bb" "clj-kondo" "git" "java"]
            :let    [target (fs/which command)]
            :when   target]
      (fs/create-sym-link (fs/path dir command) target))
    (str dir)))

(deftest source-lint-without-vale-warns-and-does-the-other-checks
  ;; Vale is optional. An author without it must know that a check is missing, and the
  ;; warning must not stop a commit.
  (doseq [[label content expected]
          [["without other findings succeeds" contraction-file
            {:exit 0 :out "errors: 0, warnings: 0\n"}]
           ["with another finding fails" (str contraction-file "\n;; ----\n")
            {:exit 3
             :out  (str "src/a.clj:4:1: error: Separate sections with a ;;; heading, "
                        "without decoration. [:clj-standards/decorated-comment]\n"
                        "errors: 1, warnings: 0\n")}]]]
    (testing (str "a project " label ", with a warning")
      (with-consumer-project [project-dir {:example-dir example-dir}]
        (write-files! project-dir {"src/a.clj" content})
        (is (= (assoc expected
                      :err (str "Warning: The prose has no check, because Vale is not on "
                                "the PATH. Install it from https://vale.sh\n"))
               (run-source-lint-with-env
                {"PATH" (commands-without-vale! project-dir)}
                project-dir {} "src/a.clj")))))))

(deftest source-lint-without-vale-has-no-warning-if-there-is-no-prose-to-check
  ;; A project that does not want these checks does not need Vale.
  (doseq [[label content linters]
          [["that turns off all the linters for prose" contraction-file
            [:clj-standards/contraction :clj-standards/long-sentence
             :clj-standards/semicolon :clj-standards/unapproved-word]]
           ["without prose" "(ns a)\n" []]]]
    (testing (str "a project " label " has no warning")
      (with-consumer-project
        [project-dir {:example-dir  example-dir
                      :local-config {:linters (zipmap linters (repeat {:level :off}))}}]
        (write-files! project-dir {"src/a.clj" content})
        (is (= {:exit 0 :out "errors: 0, warnings: 0\n" :err ""}
               (run-source-lint-with-env
                {"PATH" (commands-without-vale! project-dir)}
                project-dir {} "src/a.clj")))))))

(deftest source-lint-fails-if-vale-fails
  ;; If the checker ignored the failure, a project would pass without a check.
  (testing "a Vale command that fails gives its error, and not a clean result"
    (with-consumer-project [project-dir {:example-dir example-dir}]
      (write-files! project-dir {"src/a.clj" contraction-file})
      (let [commands (commands-without-vale! project-dir)
            vale     (fs/file commands "vale")]
        (spit vale "#!/bin/sh\necho 'unknown flag' >&2\nexit 2\n")
        (fs/set-posix-file-permissions vale "rwxr-xr-x")
        (let [{:keys [exit err]} (run-source-lint-with-env {"PATH" commands}
                                                           project-dir {} "src/a.clj")]
          (is (not (zero? exit)))
          (is (str/includes? err "Vale cannot check the prose: unknown flag")))))))

(deftest vale-configuration-of-a-project-has-no-effect
  ;; A project can use Vale for its documents, with other rules. The checks of the
  ;; standard must give the same result in each project.
  (testing "a project that turns off a rule for Vale has the finding"
    (with-consumer-project [project-dir {:example-dir example-dir}]
      (write-files! project-dir {"src/a.clj" contraction-file
                                 ".vale.ini" (str "MinAlertLevel = error\n[*]\n"
                                                  "clj-standards.contraction = NO\n")})
      (is (= {:exit 3
              :out  (str "src/a.clj:2:4: error: Write the full words in place of "
                         "`Don't`. [:clj-standards/contraction]\n"
                         "errors: 1, warnings: 0\n")
              :err  ""}
             (run-source-lint project-dir {} "src/a.clj"))))))
