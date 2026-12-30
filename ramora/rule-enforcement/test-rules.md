# Enforcement of the test rules

This inventory shows the checks for the rules about tests and their names.
The [index](../rule-enforcement.md) gives the meaning of each status.

The hook on `deftest` does not apply to a macro that declares `deftest` with
`:clj-kondo/lint-as`. A project can register the hook for its own macro, as the
[README](../../README.md) describes. `source-lint` finds the tests of these macros without
this.

## Tests

| Rule | Status | Check, or reason |
| --- | --- | --- |
| No docstring in `deftest` | Checked | `:clj-standards/test-docstring`, a hook on `deftest` |
| Start with an intention comment | Checked | `:clj-standards/missing-intention-comment`, in `source-lint`. Review the content |
| BDD-style forms | Partial | `:clj-standards/missing-testing`, a hook on `deftest`, requires `testing` with a description. Review the wording |
| Fixtures in `test-resources` | Review | A path can be calculated |
| Informative assertions | Partial | `:missing-test-assertion` and `:is-message-not-string`. A hook can find compound assertions |
| Expected value first | Partial | `:equals-expected-position` finds a constant in the second position |
| No `use-fixtures` | Checked | `:discouraged-var` |
| Independent tests | Review | Needs the behaviour at run time |
| Deterministic, without sleeps | Partial | `:discouraged-java-method` finds `Thread/sleep`, but not other sleeps |
| No test code in production code | Review | Needs the intent |
| No source inspection | Partial | `:discouraged-var` finds `source` and `source-fn` |
| Prefer testing without mocks | Partial | `:discouraged-var` finds `with-redefs`, `with-redefs-fn` and `alter-var-root` |

## Test names

| Rule | Status | Check, or reason |
| --- | --- | --- |
| No generic suffix | Checked | `:clj-standards/generic-test-name`, a hook on `deftest` |
| Name the behaviour, not the implementation | Review | Needs the meaning |
| The form `<subject>[-<condition>]-<expected-property>` | Review | A tool cannot identify the parts of a name |
| Requirement identifiers in metadata | None | Hook: needs the identifier pattern of the project |
