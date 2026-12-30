(ns decorated-comment.passing
  "Examples for the decorated-comment rule.")

;;; Reading

;; A reader needs only the first word -- the others are noise.
;; -- Two characters are not decoration --
;; ***Emphasis*** is not decoration, and can also be at the ***end***
;;
;; - A list item
;; * Another item
;;
;; ### Markdown heading
;;
;; | Text  | Word |
;; |-------|------|
;; | "a b" | "a"  |
;;
;; ```clojure
;; (first-word "a b") ; => "a"
;; ```
(defn first-word
  "Return the first word of `text`.

   ---------------------------------"
  [text]
  (re-find #"\w+" text)) ; The options --all and a---b are not decoration.

;;; Writing

(def separator
  "Text between two parts of a report."
  ";;; ------------------------------")
