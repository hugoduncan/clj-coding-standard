(ns line-length.passing
  "Examples of lines that obey the limit, or that an author cannot split.")

(def greeting
  "Text for a new user."
  "Welcome to the example. Select a document from the list, or write the name of a file.")

(def documents
  "Address of the documents."
  "https://example.com/documents/regular-expressions/character-classes/words-and-digits/index")

(defn word-count
  "Return the number of words in `text`."
  [text]
  ;; See https://example.com/documents/regular-expressions/character-classes/words-and-digits.
  (count (re-seq #"\w+" text)))

#_{:clj-kondo/ignore [:line-length]}
(def table-header
  "Header of a table, which must be one line."
  "| Name                 | Address              | Telephone            | Language             |")
