# Lint our own code

## Goal

A maintainer cannot commit code to this repository that breaks the checks of the standard.

## Context

The tests lint only the examples in `corpus/`. No check examines the hooks and the tests.
In [task 010](../../closed/010-extend-linter-settings/implementation.md), a new setting
found a violation in one of our own hooks, and only a manual run showed it.

## Constraints

- Use the shared configuration in `clj-kondo/clj-standards` directly, not a copy. A copy can
  become different from the original.
- Do not lint `corpus/`. Its examples break the rules on purpose.
- Give the same result in a new checkout as in a used one.
- Obey D2 and D6: turn off no rule.

## Acceptance criteria

- `bb code-lint` examines the hooks, the tests and `bb.edn`, and has no findings.
- `bb pre-commit` fails if one of these files breaks a rule, also at the level `:warning`.
- `bb pre-commit` passes in a new clone, on the first run.
- CI does the same check.
