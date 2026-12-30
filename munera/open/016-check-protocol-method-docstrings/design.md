# Design

The check is a clj-kondo hook on `clojure.core/defprotocol`, in its own file next to the
other hooks. It returns nothing, so clj-kondo analyses the original form. The linter is
`:clj-standards/missing-method-docstring`. Its level is `:warning`, the same as
`:missing-docstring`, because the two linters check the same rule.

Each list in the body of the protocol is a method. A method has a docstring if a string
comes after its name. The hook reports a method without a string at the name of the method.
It ignores a method if the metadata of the method or of the protocol contains `:private`.

The message tells the author to add a docstring after the argument vectors.

The skill gets one sentence about protocol methods, next to its rule about the position of
docstrings.
