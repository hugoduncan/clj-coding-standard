# Implementation log

- A temporary hook on ten local projects, with about 4,378 tests, found 883 tests without a
  described `testing` form, in eight of the projects. It found no docstrings.
- 16 samples contained no incorrect findings. Some tests put their assertions in a helper
  function. These also give a finding, because the test does not show the behaviour.
- clj-kondo does not call the hook for a `deftest` in a macro template.
