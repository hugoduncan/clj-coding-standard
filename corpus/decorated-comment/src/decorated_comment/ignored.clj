(ns decorated-comment.ignored
  "Examples of hints that permit decorated comments.")

#_{:clj-kondo/ignore [:clj-standards/decorated-comment]}
;; The hint applies to the comments before the next form, and in the form.
;; +------+     +------+
;; | text | --> | word |
;; ---------------------
(defn first-word
  "Return the first word of `text`."
  [text]
  ;; -------------
  (re-find #"\w+" text))

;; ---------------- The hint does not apply after the form.
(defn last-word
  "Return the last word of `text`."
  [text]
  #_{:clj-kondo/ignore [:clj-standards/missing-intention-comment]}
  ;; ---- The hint is for a different linter.
  (re-find #"\w+$" text))

;; ---------------- The hint does not apply to comments before it.
#_{:clj-kondo/ignore [:clj-standards/decorated-comment]}
(defn word-count
  "Return the number of words in `text`."
  [text]
  (count (re-seq #"\w+" text)))

(defn first-line
  "Return the first line of `text`."
  [text]
  #_{:clj-kondo/ignore [:clj-standards/decorated-comment]}
  #_{:clj-kondo/ignore [:clj-standards/missing-intention-comment]}
  ;; ---- A hint can be in a form, and before a different hint.
  (re-find #"[^\n]*" text))

(defn last-line
  "Return the last line of `text`."
  [text]
  #_{:clj-kondo/ignore [:clj-standards/missing-intention-comment]}
  #_{:clj-kondo/ignore [:clj-standards/decorated-comment]}
  ;; ---- Only the first hint before a form applies, as in clj-kondo.
  (re-find #"[^\n]*$" text))
