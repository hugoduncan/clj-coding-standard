# Rule enforcement

This inventory shows how tools enforce each rule of the
[coding skill](../skills/clojure-coding-standards/SKILL.md). Requirement
[R2](../systura/decisions/cljstd/requirements/R2-make-rules-enforceable-by-tools.md)
asks for a check, or a reason, for each rule. Update the inventory when you
change a rule or a check.

| Status | Meaning |
| --- | --- |
| Checked | The shared configuration or `source-lint` finds the usual violations. |
| Partial | These tools, or a clj-kondo default, find some violations. |
| None | No check exists, but a tool can do one. |
| Review | A tool cannot decide. A reviewer must judge the meaning or the intent. |

## Sections

- [Code rules](rule-enforcement/code-rules.md): function structure, language constructs,
  macros, simplicity, consistency and namespace names.
- [Test rules](rule-enforcement/test-rules.md): the structure and the names of tests.
- [Documentation rules](rule-enforcement/documentation-rules.md): comments and docstrings.

## Tools for missing checks

Use the first tool that has the necessary information:

1. **Configuration:** built-in clj-kondo linters.
2. **Hook:** a clj-kondo hook, for a rule about one form. It resolves symbols, but it
   cannot see comments or read files.
3. **Analysis:** clj-kondo analysis data, for a rule about relations between forms.
   `source-lint` reads this data.
4. **Source:** `source-lint`, for a rule about comments, layout or a whole file. It reads the
   source with rewrite-clj.
5. **Prose:** Vale, for a rule about words or sentences. `source-lint` finds the prose and
   runs Vale with the [rules of the standard](../resources/clj_standards/source_lint/vale/).

A var can have only one hook. A hook of a project replaces the shared hook without a
warning.

## Checks without a rule

The configuration also sets `:namespace-name-mismatch` to `:error`. The skill has no rule
for this, because a namespace with a name that does not match its file is an error. Clojure
cannot find such a namespace when it loads it by name.
