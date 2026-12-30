💡 clj-kondo analysis with `:locals true` gives the end of the scope of a local, but not the
start. clj-kondo gives an `:id` to the locals in the value of a binding before it gives one to
the binding. Thus, in `(let [e (try ... (catch Exception e e))] ...)`, the inner `e` has the
smaller `:id` and is not in the scope of the outer one. This order is not documented, but it
agreed with the source for 878 candidates in eleven projects (clj-kondo 2026.12.07).

A name that a macro makes, through a hook or `:clj-kondo/macroexpand-hook`, has the location of
the full call. Nested calls also make the same name, such as `v__7__auto__`. To find the names
that the author wrote, compare the width of the location with the length of `:str`, or of
`:name` if `:str` is nil, as for a function in `letfn`.

Find the real path of each file one time, not for each item, because there are many locals.
See `src/clj_standards/source_lint/shadowed_local.clj`.
