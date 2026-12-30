(ns macro-syntax.failing
  "Examples for the macro-syntax rule."
  (:require
   [macro-syntax.macros :as macros]))

(defn count-one
  "Return one. The code is correct, but the macro does not declare its syntax."
  []
  (macros/with-undeclared-counter [counter 0]
    (swap! counter inc)))

(defn count-incorrect-name
  "Use an incorrect name in the body of a macro that declares its syntax."
  []
  (macros/with-counter [counter 0]
    (reset! counter 1)
    (swap! countr inc)))

(defn count-incorrect-generated-name
  "Use an incorrect name in the body of a macro that clj-kondo expands."
  []
  (macros/with-counter-of apple
    (reset! apple-counter 1)
    (swap! aple-counter inc)))
