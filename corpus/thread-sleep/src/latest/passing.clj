(ns latest.passing
  "Example of source code in a directory with a name that ends in `test`.")

(defn pause
  "Wait for `milliseconds`. The rule applies only to tests."
  [milliseconds]
  (Thread/sleep milliseconds))
