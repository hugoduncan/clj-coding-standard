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

(defn run
  "Run the tests in the directory `test`, and exit with 1 if one fails.

   Throw ExceptionInfo if there are no tests, because they would seem to pass."
  []
  (let [namespaces (test-namespaces "test")]
    (when (empty? namespaces)
      (throw (ex-info "No test namespaces found" {:test-dir "test"})))
    (run! require namespaces)
    (let [{:keys [fail error]} (apply t/run-tests namespaces)]
      (when (pos? (+ fail error))
        (System/exit 1)))))
