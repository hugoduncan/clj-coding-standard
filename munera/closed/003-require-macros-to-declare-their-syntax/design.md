# Design

The rule goes in the skill as a section on macros, and the rule for `with-xxx` test
macros refers to it.

The corpus gets one example project, `macro-syntax`. It defines the macros in one
namespace and uses them in others, because that is the difficult case: clj-kondo stores
a declaration in the project configuration and uses it from the next run.

The shared test set-up therefore runs clj-kondo two times and returns the findings of the
second run. This is the state of a project that commits the generated files.

The rule for hand-written hooks has no example. Its purpose is to handle macros that
clj-kondo cannot expand, and the hook API is not part of this standard.
