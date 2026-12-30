# Implementation log

- The CLI of clj-kondo does not write its configuration, but the pod returns it as `:config`.
- The analysis gives the metadata of a namespace, from both the attribute map and the name.
- The tests examine nine ways to disable a check, for each of the two checks. Examples in the
  corpus show the range of a hint, and that clj-kondo does not report it as redundant.
- With the path `.`, the checker silently lost the findings for tests, because clj-kondo gives
  `./a.clj` and Babashka gives `a.clj`. The tests did not show this, but a run on the real
  projects did. The checker now normalizes the names, and a test covers the notations.
- The findings in the eight projects of task 013 did not change: 1,516 for intention comments
  and 309 for decorated comments.
- clj-kondo does not read the notation `#:clj-kondo{:ignore [...]}` in the metadata of a
  namespace.
