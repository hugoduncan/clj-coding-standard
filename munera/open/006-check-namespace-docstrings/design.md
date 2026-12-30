# Design

The check is a clj-kondo hook on `clojure.core/ns`, in its own file next to the hook for
test names. It returns nothing, so clj-kondo analyses the original form. The finding has
the linter name `:clj-standards/missing-namespace-docstring`.

The level is `:warning`, the same as `:missing-docstring`, because the two rules are the
same rule for different items. By D6, a warning also makes the run fail.

The test of the opt-out finds the custom checks in the configuration, and uses the example
with the same name. Each later custom check then gets the test automatically.
