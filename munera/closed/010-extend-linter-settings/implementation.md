# Implementation log

- Without `:only-in-test-assertion`, `:equals-expected-position` gave 301 findings in ten
  local projects, most of them for ordinary comparisons. With it, there are 4.
- The five changed or new examples failed before the settings existed, and passed with them.
- New findings in the ten projects:

| Rule | Findings |
| --- | --- |
| Transducer arities of the 12 new functions | 444 |
| Dynamic resolution, with `requiring-resolve` | 168 |
| Expected value first | 4 |
| `intern` | 2 |

- The rule for mocks gives 355 findings, almost all of them for `with-redefs`, which the
  configuration already reported.
- The `take-nth` setting found a violation in the hook for namespace docstrings. The hook now
  uses an `eduction`.
