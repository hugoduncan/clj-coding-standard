# Implementation log

- The new example failed before the hook existed, and passed with the hook.
- The first version of the example also gave an `:aliased-referred-var` finding, because it
  used `deftest` in two ways. The example was wrong, not the hook.
- Edge cases without a hook error: `(deftest)`, a string or a list as the name, a name in a
  macro template, an ignored form, and a `.cljc` file. Other linters still find errors in
  the body of a reported test.
- The README instructions, applied to a copy of `clj-dev-loop`, gave 29 findings for its 29
  tests, and no findings about the hook itself.
