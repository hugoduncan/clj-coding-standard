(ns clj-standards.consumer-project
  "Lint example projects that install the standard.

   The set-up follows the installation instructions in README.md. Thus the tests use the
   tools of the standard in the same way as a consumer project."
  (:require
   [babashka.fs :as fs]
   [babashka.process :as process]
   [clj-standards.source-lint :as source-lint]
   [clojure.edn :as edn]))

(def ^:private shared-config-dir
  "Path of the directory with the shared clj-kondo configuration and its hooks."
  "clj-kondo/clj-standards")

(def shared-config-file
  "Path of the shared clj-kondo configuration."
  (str shared-config-dir "/config.edn"))

(def ^:private installed-config
  "Local configuration that installs the shared configuration."
  {:config-paths ["clj-standards"]})

(defn install!
  "Install the shared configuration in `project-dir`.

   Merge `local-config` into the project's own configuration."
  [project-dir local-config]
  (let [config-dir (fs/path project-dir ".clj-kondo")]
    (fs/create-dirs config-dir)
    (fs/copy-tree shared-config-dir (fs/path config-dir "clj-standards"))
    (spit (fs/file config-dir "config.edn")
          (pr-str (merge installed-config local-config)))))

(defn call-with-consumer-project
  "Call `f` with the path of a temporary copy of `example-dir`.

   The copy has the shared configuration and `local-config` installed. Delete
   the copy when `f` returns or throws."
  [{:keys [example-dir local-config]} f]
  (let [temp-dir (fs/create-temp-dir)]
    (try
      (let [project-dir (fs/path temp-dir "project")]
        (fs/copy-tree example-dir project-dir)
        (install! project-dir local-config)
        (f project-dir))
      (finally
        (fs/delete-tree temp-dir)))))

(defmacro with-consumer-project
  "Evaluate `body` with `project-dir` bound to a temporary consumer project.

   `options` is a map with the keys:
   - `:example-dir`, the example project to copy
   - `:local-config`, optional, the project's own clj-kondo configuration"
  {:clj-kondo/lint-as 'clojure.core/let}
  [[project-dir options] & body]
  `(call-with-consumer-project ~options (fn [~project-dir] ~@body)))

(defn write-files!
  "Write files in `project-dir`, and make their directories.

   `contents` is a map from the relative path of each file to its text."
  [project-dir contents]
  (doseq [[path content] contents
          :let           [file (fs/file project-dir path)]]
    (fs/create-dirs (fs/parent file))
    (spit file content)))

(defn isolated-env
  "Return the environment variables that hide the user's home configuration.

   clj-kondo then reads `.xdg/clj-kondo/config.edn` in `project-dir` in its place."
  [project-dir]
  {"XDG_CONFIG_HOME" (str (fs/path project-dir ".xdg"))})

(defn- run-clj-kondo
  "Run clj-kondo on `paths` in `project-dir` and return its findings.

   Throw ExceptionInfo if clj-kondo cannot complete."
  [project-dir paths]
  (let [{:keys [exit out err]}
        (apply process/shell
               {:dir       (str project-dir)
                :out       :string
                :err       :string
                :continue  true
                :extra-env (isolated-env project-dir)}
               "clj-kondo" "--config" "{:output {:format :edn}}" "--lint" paths)]
    ;; clj-kondo exits with 2 for warnings and with 3 for errors.
    (if (contains? #{0 2 3} exit)
      (:findings (edn/read-string out))
      (throw (ex-info "clj-kondo failed" {:exit exit :out out :err err})))))

(defn- source-files
  "Return the relative paths of the Clojure files in `paths` of `project-dir`."
  [project-dir paths]
  (into []
        (comp (mapcat #(fs/glob (fs/path project-dir %) "**.{clj,cljc,bb}"))
              (map #(str (fs/relativize project-dir %))))
        paths))

(defn source-findings
  "Return the findings of the source checker for `paths` in `project-dir`.

   The filenames are relative to the project, as those of clj-kondo."
  [project-dir paths]
  (into []
        (map (fn [finding]
               (update finding :filename
                       #(str (fs/relativize project-dir %)))))
        (:findings
         (source-lint/check
          {:paths      (mapv #(str (fs/path project-dir %)) paths)
           :config-dir (str (fs/path project-dir ".clj-kondo"))}))))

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

(defn run-source-lint-with-env
  "Install the task in `project-dir`, run it and return `:exit`, `:out` and `:err`.

   `env` is a map of additional environment variables, and `args` are the arguments on
   the command line."
  [env project-dir task-options & args]
  (install-task! project-dir task-options)
  (select-keys (apply process/shell
                      {:dir       (str project-dir)
                       :out       :string
                       :err       :string
                       :continue  true
                       :extra-env (merge (isolated-env project-dir) env)}
                      (str (fs/which "bb")) "source-lint" args)
               [:exit :out :err]))

(defn run-source-lint
  "Do `run-source-lint-with-env` without additional environment variables."
  [project-dir task-options & args]
  (apply run-source-lint-with-env {} project-dir task-options args))

(defn lint
  "Lint the `src` and `test` directories of `project-dir`.

   Also give the path of each `.bb` file, because clj-kondo does not examine
   these files in directories. Give the files first, because clj-kondo skips a
   file if it comes after its directory.

   Run clj-kondo two times and use the second result. The first run stores the
   syntax that macros declare, and the second run uses it.

   Add the findings of the source checker.

   Return a map from the relative path of each file to a vector of its findings,
   in order of location. A file without findings has an empty vector."
  [project-dir]
  (let [dirs     (into []
                       (filter #(fs/exists? (fs/path project-dir %)))
                       ["src" "test"])
        files    (source-files project-dir dirs)
        bb-files (into [] (filter #(= "bb" (fs/extension %))) files)
        paths    (into bb-files dirs)
        no-finds (into {} (map #(vector % [])) files)]
    (run-clj-kondo project-dir paths)
    (->> (source-findings project-dir dirs)
         (into (run-clj-kondo project-dir paths))
         (sort-by (juxt :filename :row :col :type))
         (reduce (fn [by-file finding]
                   (update by-file (:filename finding) (fnil conj [])
                           (select-keys finding
                                        [:type :level :row :col :message])))
                 no-finds))))
