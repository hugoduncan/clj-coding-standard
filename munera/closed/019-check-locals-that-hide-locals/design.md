# Design

The linter is `:clj-standards/shadowed-local`, with the level `:error`. It is a check of
`source-lint`, in its own namespace. The opt-outs of D13 apply without more code.

The check uses only the analysis data of clj-kondo, with `:locals true`. For each local, the
data gives the name, the location, the end of the scope and an `:id`. Each usage has the
`:id` of its local.

An inner local is in the scope of an outer local if all of these are true:

- They have the same file, language and name.
- The inner local is after the outer local, and before the end of its scope.
- The `:id` of the inner local is larger. clj-kondo analyses the value of a binding before
  the binding, so a local in the value of the outer local has a smaller `:id`. The data does
  not give the start of a scope.

If there is more than one outer local, the inner local hides the nearest one.

The inner local is a refinement if a usage of the outer local is between the inner local and
the end of its scope, and no usage is after this end. Only the value of the inner local can
contain such a usage, because all later code in the scope sees the inner local.

A macro gives its names the location of the full call. Thus examine only the locals with a
location as wide as their text.

The finding is at the inner local, so a hint before the form that contains it permits it.
