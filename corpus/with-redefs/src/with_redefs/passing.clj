(ns with-redefs.passing
  "Examples for the with-redefs rule.")

(defn silently
  "Call `f` without output. The rule applies only to tests."
  [f]
  (with-redefs [println (constantly nil)]
    (f)))
