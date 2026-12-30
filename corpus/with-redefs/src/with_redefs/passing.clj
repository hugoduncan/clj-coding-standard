(ns with-redefs.passing
  "Examples for the with-redefs rule.")

(defn silently
  "Call `f` without output. The rule applies only to tests."
  [f]
  (with-redefs [println (constantly nil)]
    (f)))

(defn silently-with-function
  "Call `f` without output, with the function form."
  [f]
  (with-redefs-fn {#'println (constantly nil)} f))

(defn warn-on-reflection!
  "Make the compiler report reflection in all threads."
  []
  (alter-var-root #'*warn-on-reflection* (constantly true)))
