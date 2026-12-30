(ns macro-syntax.macros
  "Macros for the examples of the macro-syntax rule.")

(defmacro with-undeclared-counter
  "Evaluate `body` with `counter` bound to a new counter that has value `start`."
  [[counter start] & body]
  `(let [~counter (atom ~start)] ~@body))

(defmacro with-counter
  "Evaluate `body` with `counter` bound to a new counter that has value `start`."
  {:clj-kondo/lint-as 'clojure.core/let}
  [[counter start] & body]
  `(let [~counter (atom ~start)] ~@body))

(defn- counter-symbol
  "Return the symbol for the counter of `item`."
  {:clj-kondo/macroexpand-hook true}
  [item]
  (symbol (str item "-counter")))

(defmacro with-counter-of
  "Evaluate `body` with a new counter bound to the name of `item` and `-counter`."
  {:clj-kondo/macroexpand-hook true}
  [item & body]
  `(let [~(counter-symbol item) (atom 0)] ~@body))
