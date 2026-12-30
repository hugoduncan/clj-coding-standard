(ns var-alias.passing
  "Examples for the var-alias rule."
  (:require
   [clojure.string :as str])
  (:import
   (java.util Date)))

(defn join
  "Join `strings` with `separator`, with a forwarding function."
  [separator strings]
  (str/join separator strings))

(defn- words
  "Return the words in `text`."
  [text]
  (str/split text #" "))

(defn count-words
  "Return the number of words in `text`."
  [text]
  (count (words text)))

(def join-lines
  "Join strings with a new line. The value is computed."
  (partial str/join "\n"))

(def ^:dynamic *format-name*
  "Function that formats a name. A caller can bind a different function."
  str/capitalize)

(def ^{:dynamic true} *parse-name*
  "Function that reads a name. The declaration has a different notation."
  str/trim)

#_{:clj-kondo/ignore [:uninitialized-var]}
(def ^{:dynamic true, :doc "Name in use. It has no initial value."}
  *current-name*)

(def loading-namespace
  "Namespace that was current when this file was loaded."
  *ns*)

(def date-class
  "Class of the dates."
  Date)

(def text-class
  "Class of the text."
  String)

(def largest-count
  "Largest permitted count."
  Long/MAX_VALUE)

(def join-symbol
  "Symbol that names a function."
  'str/join)

;; A caller can replace `str/trim`, so keep the original function.
#_{:clj-kondo/ignore [:clj-standards/var-alias]}
(def original-trim
  "Original function to remove spaces."
  str/trim)
