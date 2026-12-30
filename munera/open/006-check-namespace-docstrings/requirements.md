# Check namespace docstrings

## Goal

A project that installs the standard gets a finding for each namespace without a
docstring.

## Context

The skill says that each namespace gets a docstring, and `:missing-docstring` checks only
vars. In [task 004](../../closed/004-inventory-rule-enforcement/implementation.md), 454 of
1,121 files had no namespace docstring. The project owner selected this rule as the second
custom check.

## Constraints

- Check only that a docstring exists. The `:docstring-*` linters check its content.
- Apply the rule to namespaces of source and tests, because the skill has no exception.
- Obey D2, D4 and D6.

## Acceptance criteria

- An `ns` form without a docstring gives a finding at the name.
- A docstring gives no finding if it is a string, `:doc` in the attribute map, or `:doc` in
  the metadata of the name.
- A project can turn off the check by its linter name.
- `bb test` and `bb pre-commit` pass.
