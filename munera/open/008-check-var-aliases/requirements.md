# Check var aliases

## Goal

A project that installs the standard gets an error for each `def` that only gives another
name to an existing var.

## Context

The skill says not to `def` a local alias, and no check finds one. In
[task 004](../../closed/004-inventory-rule-enforcement/implementation.md), a first version
gave 115 findings, some possibly for classes. The project owner selected this rule as the
third custom check, with a forwarding function as the preferred fix.

## Constraints

- Do not report a value that is not a var: a class, a static member, a local or a computed
  value.
- Do not report a `^:dynamic` var with another var as its default value, or a `def` that
  keeps the current value of a dynamic var. These are not aliases.
- If the hook cannot know that a symbol is a var, do not report it.
- Obey D2, D4, D6, D8 and D9.

## Acceptance criteria

- A `def` of a qualified, aliased or referred var, or of a var in the same namespace, gives
  an error at the name. A var quote, such as `#'str/join`, also gives an error.
- The permitted values give no findings.
- The skill tells the reader to write a forwarding function.
- Samples from real projects contain no incorrect findings.
- `bb test` and `bb pre-commit` pass.
