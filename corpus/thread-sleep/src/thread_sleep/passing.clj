(ns thread-sleep.passing
  "Examples for the thread-sleep rule.")

(defn pause
  "Wait for `milliseconds`. The rule applies only to tests."
  [milliseconds]
  (Thread/sleep milliseconds))
