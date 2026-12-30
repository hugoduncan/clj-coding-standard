# Design

Edit the skill in place. Keep the text of each rule that passes the test, delete the
content that does not pass, and shorten the rules that pass only in part.

## Rules kept in part

| Rule | Part kept | Part removed |
|---|---|---|
| Pure functions | Prefer pure functions | Isolate mutable state |
| Exceptional conditions | No exceptions for normal control flow | Decide which conditions are exceptional |
| `fix_arch_cycle` | No dynamic resolution in place of an explicit dependency | Diagnosis and relocation of ownership |
| Test names | Name the behaviour, conditions and expected property | Use the terms and meaning of the requirements |
| Namespace docstring | Each namespace has one | Architectural decisions, boundaries and dependency rules |
| Required comments | Non-obvious algorithms, edge cases, known issues | Domain rules and requirements |

## Rules that the requirements table does not name

- Keep: rules for assertions, test isolation, deterministic tests, mocks, source
  inspection, test-specific code in production code, and the location of test files.
- Keep: comment style, docstring format and namespace names.
- Remove: "fast tests by default" and "fix failing tests immediately". They are
  project configuration and workflow.

The linter configuration does not change. Each of its rules passes the test.
