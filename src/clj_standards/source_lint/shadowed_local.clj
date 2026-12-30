(ns clj-standards.source-lint.shadowed-local
  "Check that a local does not hide another local, unless it is a refinement.

   A refinement gets its value from the local that it hides, and no later code uses
   the hidden local. An example is `(let [id (or id :samples)] ...)`.

   `locals` and `usages` are the analysis data of clj-kondo for one file.")

(defn- start
  "Return the `[row col]` of the start of `item`, a local or a usage."
  [item]
  [(:row item) (:col item)])

(defn- scope-end
  "Return the `[row col]` of the end of the scope of `local`."
  [local]
  [(:scope-end-row local) (:scope-end-col local)])

(defn- before?
  "Return true if `location` is before `other-location`. Each is a `[row col]`."
  [location other-location]
  (neg? (compare location other-location)))

(defn- in-source?
  "Return true if the author wrote the name of `local`.

   A name that a macro makes has the location of the full call of the macro. The
   `:str` is the text in the source, such as `:id` in `{:keys [:id]}`. It is nil for a
   function in `letfn`."
  [{:keys [row end-row col end-col] :as local}]
  (and (= row end-row)
       (= (- end-col col) (count (or (:str local) (str (:name local)))))))

(defn- used?
  "Return true if code can use `local`. The name of an unused local starts with `_`."
  [local]
  (not= \_ (first (str (:name local)))))

(defn- in-scope?
  "Return true if `inner` is in the scope of `outer`, a local with the same name.

   clj-kondo gives an `:id` to the locals in the value of a binding before it gives
   one to the binding. These locals are not in the scope of the binding, but the data
   does not give the start of the scope."
  [outer inner]
  (and (before? (start outer) (start inner))
       (before? (start inner) (scope-end outer))
       (< (:id outer) (:id inner))))

(defn- refinement?
  "Return true if `inner` is a refinement of the local that has `outer-usages`.

   After the value of `inner`, the code in its scope cannot use the outer local. Thus
   a usage of the outer local in this range is in the value."
  [inner outer-usages]
  (let [after-scope? #(before? (scope-end inner) (start %))]
    (and (some #(before? (start inner) (start %)) outer-usages)
         (not-any? after-scope? outer-usages))))

(defn- hidden-local
  "Return the nearest of `same-name`, locals in order of location, that `inner` hides.

   Return nil if there is none."
  [same-name inner]
  (peek (into []
              (comp (take-while #(before? (start %) (start inner)))
                    (filter #(in-scope? % inner)))
              same-name)))

(defn findings
  "Return a finding for each of `locals` that hides another, and is not a refinement.

   `usages` are the usages of the locals. The data for a `.cljc` file has each local
   one time for each language, so return each finding one time."
  [locals usages]
  (let [usages-by-id (group-by :id usages)
        same-names   (vals (group-by (juxt :lang :name)
                                     (sort-by start
                                              (eduction (filter used?)
                                                        (filter in-source?)
                                                        locals))))]
    (into []
          (comp (mapcat (fn [same-name]
                          (eduction (keep #(when-let [outer (hidden-local same-name %)]
                                             [% outer]))
                                    same-name)))
                (remove (fn [[inner outer]]
                          (refinement? inner (get usages-by-id (:id outer)))))
                (map (fn [[inner outer]]
                       {:type    :clj-standards/shadowed-local
                        :row     (:row inner)
                        :col     (:col inner)
                        :message (str "Rename the local `" (:name inner)
                                      "`, because it hides the local on line "
                                      (:row outer) ".")}))
                (distinct))
          same-names)))
