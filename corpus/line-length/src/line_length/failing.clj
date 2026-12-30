(ns line-length.failing
  "Examples of lines with more than 90 characters.")

(def greeting
  "Text for a new user."
  "Welcome to the example. Select a document from this list, or write the name of a file.")

(defn word-count
  "Return the number of words in `text`.

   A word is a sequence of letters, digits and underscores, so a hyphen separates 2 words."
  [text]
  ;; The regular expression engine of Java does not find accented letters without the flag.
  (count (re-seq #"\w+" text)))
