(ns macro-syntax.passing
  "Examples for the macro-syntax rule."
  (:require
   [macro-syntax.macros :as macros]))

(defn count-one
  "Return one, with a macro that has the syntax of `let`."
  []
  (macros/with-counter [counter 0]
    (swap! counter inc)))

(defn count-one-apple
  "Return one, with a macro that has its own syntax."
  []
  (macros/with-counter-of apple
    (swap! apple-counter inc)))
