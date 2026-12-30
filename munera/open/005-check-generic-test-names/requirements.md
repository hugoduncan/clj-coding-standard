# Check generic test names

## Goal

A project that installs the standard gets an error for each test name that ends in a
generic suffix.

## Context

The skill tells authors to avoid suffixes such as `-test` and `-works`. In
[task 004](../../closed/004-inventory-rule-enforcement/implementation.md), 93% of the measured tests
had such a suffix. The project owner selected this rule as the first custom check, with
the level `:error`.

## Constraints

- Find only the suffixes that the skill names: `-test` and `-works`.
- Do not add other checks for `deftest`.
- Obey D2, D4 and D6: use clj-kondo, add corpus examples, and let a project turn off the
  check independently.

## Acceptance criteria

- `deftest` and `deftest-` with a generic suffix give an error at the name, also through an
  alias or a referred name.
- A name that contains `test` or `works` in a different position gives no finding.
- A project can turn off the check by its linter name, and other checks continue.
- The installation instructions in `README.md` install the hook.
- `bb test` and `bb pre-commit` pass.
