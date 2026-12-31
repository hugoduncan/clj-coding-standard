# Enforcement of the documentation rules

This inventory shows the checks for the rules about comments and docstrings.
The [index](../rule-enforcement.md) gives the meaning of each status.

## Comments and documentation

| Rule | Status | Check, or reason |
| --- | --- | --- |
| Simplified Technical English | Partial | `:clj-standards/long-sentence`, `:clj-standards/contraction`, `:clj-standards/semicolon` and `:clj-standards/unapproved-word`, in `source-lint` with Vale. Review the other rules, such as the active voice |
| `;;;` for sections, without decoration | Partial | `:clj-standards/decorated-comment`, in `source-lint`. It cannot find a heading with `;;`, but finds decoration |
| Docstring for each public function and protocol method | Checked | `:missing-docstring`, and `:clj-standards/missing-method-docstring`, a hook on `defprotocol` |
| Docstring for each namespace | Checked | `:clj-standards/missing-namespace-docstring`, a hook on `ns` |
| Docstring format | Partial | Three `:docstring-*` linters. Review the content |
| Comments give the reason, and only when necessary | Review | Needs the meaning |
| Comments for non-obvious algorithms, edge cases and known issues | Review | Needs a reader who knows what is not obvious |
