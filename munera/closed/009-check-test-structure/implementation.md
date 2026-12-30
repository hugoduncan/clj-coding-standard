# Implementation log

- A temporary hook on ten local projects, with about 4,378 tests, found 883 tests without a
  described `testing` form, in eight of the projects. It found no docstrings.
- 13 samples contained no incorrect findings. Some tests put their assertions in a helper
  function. These also give a finding, because the test does not show the behaviour.
- clj-kondo does not call the hook for a `deftest` in a macro template.
- The new examples failed before the hook existed, and passed with the hook.
- clj-kondo does not report the docstring of a `deftest-` form as an unused value.
- The finished hook gives the same 883 findings as the temporary hook, and no docstrings.
- The opt-out test accepted only findings of the custom linter. It now also permits findings
  of built-in linters, because of `:unused-value`. The corpus test still compares all
  findings exactly.
- The hook accepts a call to a local function with the name `testing`. `:shadowed-var`
  already reports a local with that name.
