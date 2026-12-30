# D2 Prefer clj-kondo for Enforcement

Revision: 1

## Subject

The tool that enforces the rules of the coding standard.

## Alternatives

- Prefer clj-kondo, and use a different tool only for a rule that clj-kondo cannot
  enforce well.
- Select a tool for each rule, with no general preference.
- Write a separate checker for this standard.

The project owner stated only the first alternative. The other two are given for
comparison.

## Chosen alternative

Prefer clj-kondo. This is a preference, not a restriction: a different tool is
permitted when clj-kondo cannot enforce a rule well.

## Rationale

Source: the project owner, 2026-12-30. clj-kondo is a standard tool that is in very
common usage.

## Consequences

- Expected benefit: many projects can adopt the checks without a new tool.
- Expected cost: checks that the built-in linters cannot express need clj-kondo hooks
  or a different tool.
- Limit: clj-kondo is not designed to check comments and layout, so some rules can
  need a different tool.
- Observed: the shared configuration uses only built-in linters at this time.

## Relationships

- Addresses: [R2@1 — Make Rules Enforceable by Tools](../requirements/R2-make-rules-enforceable-by-tools.md)
