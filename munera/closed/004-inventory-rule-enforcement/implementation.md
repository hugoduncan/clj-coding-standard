# Implementation log

## Tests of clj-kondo 2026.12.07

- Hooks load from a `:config-paths` directory, and work on `def`, `ns`, `deftest` and
  `is`. The built-in linters continue to work if the hook returns nil.
- A project hook for the same var replaces the shared hook without a warning.
- Hooks do not receive comments, and `slurp` is not available in them.
- `api/resolve` gives the namespace `"java.lang"` for `String`, so a check for local
  aliases can exclude classes.
- `:unused-value` reports a docstring in `deftest` by default.

## Measurements

Eight local projects: 1,121 files, 194,878 lines and 3,257 tests.

| Candidate | Findings | Projects with findings |
| --- | --- | --- |
| Test name with the suffix `-test` or `-works` | 3,017 | 8 |
| No intention comment | 2,029 | 7 |
| Eight more lazy functions | 1,909 | 8 |
| Local that hides a local | 494 | 8 |
| No namespace docstring | 454 | 8 |
| More dynamic resolution functions | 235 | 5 |
| Local alias of a var | 115 | 5 |
| `declare` without mutual recursion | 38 | 4 |
| File longer than 800 lines | 16 | 4 |
| `with-redefs-fn` or `alter-var-root` | 13 | 4 |
| Docstring in `deftest` | 1 | 1 |

Samples of test names, aliases and namespace docstrings contained no incorrect findings.
No sample was taken of the others. The count of local aliases can include classes. The
count of intention comments looks only at the line after the test name.

## Recommendation

Make the generic suffix of a test name the first custom check, as a hook on `deftest`.

- Correctness: the name alone gives the answer. It finds 93% of the measured tests, so
  the written rule alone is not sufficient.
- Complection: the hook examines one form, and does not change the other linters.
- Optionality: it gives later hooks a tested method of distribution. A project can turn it
  off by its own linter name.
- Scope: one hook, one example, and a change to the installation instructions, because the
  README copies only one file. Leave other rules for `deftest` for later.
- Risk: an existing project gets many findings. The owner must select the level.

Alternatives:

- Namespace docstring, a hook on `ns`: equally precise, with the same change to the
  installation, but fewer findings. It is a good second check.
- More functions in `:discouraged-var`: the smallest change, with no hook. It improves
  partial checks, but does not start the custom checks.
- Intention comment: many findings, but it needs a new tool in addition to clj-kondo.
