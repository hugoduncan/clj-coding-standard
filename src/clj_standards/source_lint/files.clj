(ns clj-standards.source-lint.files
  "Select the files to check, and the paths that make clj-kondo examine them.

   A file can have more than one name, because of symbolic links. Select one name,
   and make clj-kondo use the same name. Otherwise, the checker cannot find the
   definitions of the file."
  (:require
   [babashka.fs :as fs]
   [clj-standards.source-lint.configuration :as configuration]
   [clojure.string :as str]))

(defn- same-file?
  "Return true if `path` and `other-path` exist and are the same file."
  [path other-path]
  (and (fs/exists? path)
       (fs/exists? other-path)
       (fs/same-file? path other-path)))

(defn normalized
  "Return `path` as a string that is the same for each notation of the path.

   clj-kondo and Babashka can give different names to a file, such as `./a.clj` and
   `a.clj`. Do not change a path with `..` if the result is a different file, which
   occurs after a symbolic link."
  [path]
  (let [short-path (fs/normalize path)]
    (str (if (or (not (str/includes? (str path) ".."))
                 (same-file? path short-path))
           short-path
           path))))

(defn- source-file?
  "Return true if `path` is a Clojure or Babashka file."
  [path]
  (and (contains? #{"clj" "cljc" "bb"} (fs/extension path))
       (fs/regular-file? path)))

(defn- source-files
  "Return the names of the source files in `paths`.

   `follow-links` tells if directories that are symbolic links are included."
  [paths follow-links]
  (into []
        (comp (mapcat #(if (fs/directory? %)
                         (fs/glob % "**.{clj,cljc,bb}" {:follow-links follow-links})
                         [%]))
              (filter source-file?)
              (map normalized))
        paths))

(defn- real-path
  "Return the name of the file `filename` without symbolic links."
  [filename]
  (str (fs/real-path filename)))

(defn- one-name-for-each-file
  "Return `filenames` with only the first name of each file."
  [filenames]
  (:names
   (reduce (fn [{:keys [seen] :as result} filename]
             (let [file (real-path filename)]
               (if (contains? seen file)
                 result
                 (-> result
                     (update :seen conj file)
                     (update :names conj filename)))))
           {:seen #{} :names []}
           filenames)))

(defn- paths-to-lint
  "Return the paths that make clj-kondo examine `filenames` in parallel.

   `by-name?` tells if clj-kondo must get the name of a file. One thread of clj-kondo
   examines all these files, and one thread examines each directory. Thus give the
   directories of the other files."
  [filenames by-name?]
  (let [;; Put a directory before its parent, because clj-kondo gives a file to the
        ;; first directory that contains it. The parent of a file in the current
        ;; directory is the empty string, so that it is last in this order.
        directories (into (sorted-set-by (comp - compare))
                          (comp (remove by-name?)
                                (map (comp str fs/parent)))
                          filenames)]
    ;; clj-kondo skips a file that comes after its directory.
    (into (filterv by-name? filenames)
          (map #(if (= "" %) "." %))
          directories)))

(defn- path-problem
  "Return the message for a `path` that the checker cannot check, or nil.

   Permit a file of a different type if `config` excludes it."
  [config path]
  (cond
    (not (fs/exists? path))
    "Give a path that exists."

    (not (or (fs/directory? path)
             (source-file? path)
             (configuration/excluded-file? config path)))
    "Give a directory, or a .clj, .cljc or .bb file."))

(defn select
  "Return the files in `paths` that `config` does not exclude, as a map.

   The keys are:
   - `:filenames`, one normalized name for each source file. Prefer a name without a
     symbolic link in a directory of `paths`
   - `:lint-paths`, the paths for clj-kondo
   - `:problems`, a map from each path that the checker cannot check to a message"
  [config paths]
  (let [paths     (into [] (map normalized) paths)
        direct    (source-files paths false)
        linked    (into [] (remove (set direct)) (source-files paths true))
        filenames (one-name-for-each-file
                   (eduction (remove #(configuration/excluded-file? config %))
                             (into direct linked)))
        named     (set paths)
        linked-to (into #{} (map real-path) linked)]
    {:filenames  filenames
     ;; clj-kondo does not examine `.bb` files in directories, and it could use an
     ;; excluded name for a linked file. For a file in `paths`, do not make it
     ;; examine the other files of the directory.
     :lint-paths (paths-to-lint filenames
                                #(or (= "bb" (fs/extension %))
                                     (contains? named %)
                                     (contains? linked-to (real-path %))))
     :problems   (into {}
                       (keep #(when-let [message (path-problem config %)]
                                [% message]))
                       paths)}))
