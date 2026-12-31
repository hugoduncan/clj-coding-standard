(ns long-sentence.failing
  "Example of long sentences.")

;; This sentence is short. This sentence has twenty-six words, because the example must
;; have one word more than the limit permits, and a reader can count them to make sure.
(def limit
  "Largest number of items.

   - This item of the list also has twenty-six words, because the check must examine each
     item, and a reader can count these words to find errors."
  10)
