(ns clj-standards.hooks.var-alias
  "Check that a `def` does not give a var another name, as a clj-kondo hook."
  (:require
   [clj-kondo.hooks-api :as api]))

(defn- class-name?
  "Return true if the last part of `s` starts with a capital letter.

   This is the convention for the names of Java classes."
  [s]
  (boolean (re-find #"(^|\.)[A-Z][^.]*$" (str s))))

(defn- earmuffed?
  "Return true if `var-name` is the name of a dynamic var by convention."
  [var-name]
  (boolean (re-find #"^\*.+\*$" (str var-name))))

(defn- dynamic?
  "Return true if the metadata of `name-node` declares a dynamic var."
  [name-node]
  (boolean (some #(let [metadata (api/sexpr %)]
                    (or (= :dynamic metadata)
                        (and (map? metadata) (:dynamic metadata))))
                 (:meta name-node))))

(defn- var-quote?
  "Return true if `node` is a var quote, such as `#'str/join`."
  [node]
  (= :var (api/tag node)))

(defn- allow-var-quotes?
  "Return true if `config` permits an alias of a var quote."
  [config]
  (boolean (get-in config [:linters :clj-standards/var-alias :allow-var-quotes])))

(defn- value-symbol
  "Return the symbol in `value-node`, a symbol or a var quote, or nil."
  [value-node]
  (let [node (if (var-quote? value-node)
               (first (:children value-node))
               value-node)]
    (when (api/token-node? node)
      (let [value (api/sexpr node)]
        (when (symbol? value)
          value)))))

(defn- names-var?
  "Return true if symbol `sym` names a var, and not a local, class or static member."
  [sym]
  (let [{var-ns :ns} (api/resolve {:name sym})]
    (and (some? var-ns)
         (not (class-name? (if (qualified-symbol? sym) var-ns sym))))))

(defn check-def
  "Report a finding if the value of a `def` form is only another var.

   Permit a dynamic var, because a caller can bind it to a different value.
   Permit the value of a dynamic var, because it can be different later. Permit
   a var quote if the linter has the option `:allow-var-quotes`. Return nil, so
   that clj-kondo analyses the original form."
  [{:keys [node config]}]
  (let [[name-node & args] (rest (:children node))]
    (when (seq args)
      (when-let [sym (value-symbol (last args))]
        (when (and (names-var? sym)
                   (not (earmuffed? (name sym)))
                   (not (dynamic? name-node))
                   (not (and (var-quote? (last args))
                             (allow-var-quotes? config))))
          (api/reg-finding!
           (assoc (meta name-node)
                  :type :clj-standards/var-alias
                  :message (str "Write a forwarding function, or use the var "
                                "directly, instead of an alias."))))))
    nil))
