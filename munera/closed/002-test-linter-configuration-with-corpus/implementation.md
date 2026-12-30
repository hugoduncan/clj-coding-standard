# Implementation log

## Examples obey the full standard

Except for the rule that an example breaks, the examples obey the rules that have no
check yet, such as namespace docstrings and intention comments. Later checks then do not
add unrelated findings.

## Macros that bind symbols

A `with-xxx` macro must declare how clj-kondo reads its bindings, or clj-kondo reports
unresolved symbols. `{:clj-kondo/lint-as 'clojure.core/let}` in the macro does this. In
other files, clj-kondo v2026.04.15 uses the declaration only from the second run, after
it stores the declaration in the `inline-configs` directory of the project configuration.

## Proof that the tests can fail

Seven temporary changes to the configuration each caused a failure: a rule set to off, a
changed level, an added arity, a lost arity, a test pattern that matches nothing, a test
pattern that matches all files, and new rules without examples.

## Known limits

- `:shadowed-fn-param` finds a repeated name in one parameter list. It does not find a
  parameter that hides a parameter of an enclosing function.
- `:missing-docstring` does not find a namespace without a docstring.
- `cljdev` needs a `deps.edn`, so it does not work in this repository.
