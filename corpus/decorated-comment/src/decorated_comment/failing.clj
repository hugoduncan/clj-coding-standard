(ns decorated-comment.failing
  "Examples for the decorated-comment rule.")

;; --------------------------------
;; Reading
;; --------------------------------

(defn first-word
  "Return the first word of `text`."
  [text]
  (re-find #"\w+" text))

;;; ── Writing ─────────────────────

(defn greeting
  "Return a greeting for `person`."
  [person]
  ;; === Punctuation
  (str "Hello " person "."))

;;;; Counting

(defn increment
  "Return the number after `number`."
  [number]
  (inc number)) ; ***

;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;;
;;; Comparing ;;;
;; ###
;; ~~~
;; ___
;; +++
;; ━━━
;; ═══
