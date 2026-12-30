(ns clj-standards.test-runner
  "Run all the tests of this project, as a Babashka task."
  (:require
   [babashka.fs :as fs]
   [clojure.main :as main]
   [clojure.string :as str]
   [clojure.test :as t]))

(defn- test-namespaces
  "Return the names of the test namespaces in `test-dir`, in order.

   Find them by filename, so that an author cannot forget to register one."
  [test-dir]
  (into []
        (map #(-> (str (fs/strip-ext (fs/relativize test-dir %)))
                  (str/replace fs/file-separator ".")
                  (main/demunge)
                  (symbol)))
        (sort (fs/glob test-dir "**_test.clj"))))

(defn- test-vars
  "Return the vars of the tests in `namespaces`."
  [namespaces]
  (into []
        (comp (mapcat (comp vals ns-interns)) (filter (comp :test meta)))
        namespaces))

(defn- run-test
  "Run the test in `test-var`, and return its `:counters` and its `:output`."
  [test-var]
  (let [output (java.io.StringWriter.)]
    (binding [t/*report-counters* (ref t/*initial-report-counters*)
              t/*test-out*        output]
      (t/test-vars [test-var])
      {:counters @t/*report-counters* :output (str output)})))

(defn run
  "Run the tests in the directory `test`, and exit with 1 if one fails.

   Run them in parallel, because they mostly wait for other processes. Thus each test
   must have its own files. Throw ExceptionInfo if there are no tests, because they
   would seem to pass."
  []
  (let [namespaces (test-namespaces "test")]
    (run! require namespaces)
    (let [tests   (test-vars namespaces)
          _       (when (empty? tests)
                    (throw (ex-info "No tests found" {:test-dir "test"})))
          results (into [] (pmap run-test tests))
          totals  (transduce (map :counters) (partial merge-with +) {} results)]
      (run! (comp print :output) results)
      (t/do-report (assoc totals :type :summary))
      (when-not (t/successful? totals)
        (System/exit 1)))))
