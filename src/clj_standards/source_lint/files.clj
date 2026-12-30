(ns clj-standards.source-lint.files
  "Select the files to check, and the paths that make clj-kondo examine them.

   A file can have more than one name, because of symbolic links and absolute paths.
   Select one name for each file. clj-kondo also uses one name, which can be
   different, so use the real path to find the data of clj-kondo for a file."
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

(defn- normalized
  "Return `path` as a string that is the same for each notation of the path.

   A path such as `link/..` is in the target of the link. Thus return the real path
   if the path without `..` is a different file."
  [path]
  (let [short-path (fs/normalize path)]
    (str (cond
           (not (str/includes? (str path) "..")) short-path
           (same-file? path short-path)          short-path
           (fs/exists? path)                     (fs/real-path path)
           :else                                 path))))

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

(defn real-path
  "Return the name of the file `filename` without symbolic links."
  [filename]
  (str (fs/real-path filename)))

(defn- paths-to-lint
  "Return the paths that make clj-kondo examine `filenames` in parallel.

   `by-name?` tells if clj-kondo must get the name of a file. One thread of clj-kondo
   examines all these files, and one thread examines each directory. Thus give the
   directories of the other files."
  [filenames by-name?]
  (let [;; Put a directory before its parent, because clj-kondo gives a file to the
        ;; first directory that contains it.
        directories (into (sorted-set-by (comp - compare))
                          (comp (remove by-name?)
                                (map (comp str fs/parent)))
                          filenames)]
    ;; clj-kondo skips a file that comes after its directory.
    (into (filterv by-name? filenames) directories)))

(defn- path-problem
  "Return the message for a `path` that the checker cannot check, or nil.

   Permit a file of a different type if `config` excludes it."
  [config path]
  (cond
    (not (fs/exists? path))
    "Give a path that exists."

    (and (fs/directory? path) (not (fs/readable? path)))
    "Permit the checker to read the directory."

    (not (or (fs/directory? path)
             (source-file? path)
             (configuration/excluded-file? config path)))
    "Give a directory, or a .clj, .cljc or .bb file."))

(defn select
  "Return the files in `paths` that `config` does not exclude, as a map.

   The keys are:
   - `:filenames`, one normalized name for each source file. Prefer a name that is not
     in a linked directory
   - `:lint-paths`, the paths for clj-kondo
   - `:problems`, a map from each path that the checker cannot check to a message"
  [config paths]
  (let [paths     (into [] (map normalized) paths)
        names     (vals (group-by real-path
                                  (eduction (distinct)
                                            (into (source-files paths false)
                                                  (source-files paths true)))))
        excluded? #(configuration/excluded-file? config %)
        filenames (into [] (keep #(first (into [] (remove excluded?) %))) names)
        ;; clj-kondo could use a name that is excluded.
        ambiguous (into #{} (comp (filter next) cat) names)
        ;; Do not make clj-kondo examine the other files of the directory.
        named     (set paths)]
    {:filenames  filenames
     :lint-paths (paths-to-lint filenames
                                #(or (contains? ambiguous %)
                                     (contains? named %)
                                     ;; clj-kondo gives a different name to a file in
                                     ;; the directory `.`.
                                     (nil? (fs/parent %))
                                     ;; clj-kondo skips these files in directories.
                                     (= "bb" (fs/extension %))))
     :problems   (into {}
                       (keep #(when-let [message (path-problem config %)]
                                [% message]))
                       paths)}))
