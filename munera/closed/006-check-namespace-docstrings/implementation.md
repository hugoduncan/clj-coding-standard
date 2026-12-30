# Implementation log

- The new example failed before the hook existed, and passed with the hook.
- Also tested: `(ns)`, a name in a macro template, `in-ns`, `.cljc` and `.bb` files, a
  script without an extension, and an ignore comment. None gave a hook error or a
  duplicate finding.
- `:docstring-blank` already reports an empty docstring of a namespace.
- `:clj-kondo/config` in an `ns` form does not turn off the check for that form. An ignore
  comment before the form does.
- The hook gave 454 findings in the eight projects of task 004, the same number as the
  first measurement. 315 are in test files.
- clj-kondo examines a `.bb` file only if its path is given. The test set-up gives
  directories, so a `.bb` example would pass without a check.
