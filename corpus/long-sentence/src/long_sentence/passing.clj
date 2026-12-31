(ns long-sentence.passing
  "Example of short sentences.")

;; This sentence has twenty-five words, because the example must have as many words as
;; the limit, and a reader can count them to make sure.
(def limit
  "Largest number of items.

   A list has an item for each of these:
   - the first type of item, which is short
   - the second type of item, which is also short
   - the third type of item, which is also short

   Fields  Meaning of the field in the table
   first   the first type of item, which is short
   second  the second type of item, which is also short
   third   the third type of item, which is also short

   This code calculates the limit:

   (-> (range 10) (conj 1) (conj 2) (conj 3) (conj 4) (conj 5) (conj 6) (conj 7)
       (conj 8) (conj 9) (conj 10) (conj 11) (conj 12) (conj 13) (conj 14))

   ```
   one two three four five six seven eight nine ten one two three four five six seven
   eight nine ten one two three four five six seven
   ```"
  10)
