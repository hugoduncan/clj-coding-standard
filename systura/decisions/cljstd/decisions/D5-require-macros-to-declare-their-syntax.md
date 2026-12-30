# D5 Require Macros to Declare Their Syntax

Revision: 1

## Subject

Macros that bind symbols or have their own syntax, and how linters read them.

## Alternatives

- Require the author to declare the syntax with the first applicable option:
  `:clj-kondo/lint-as`, `:clj-kondo/macroexpand-hook`, or a hand-written hook.
- Require `:clj-kondo/macroexpand-hook` or a hand-written hook for each macro.
- Tell the author to ignore `:unresolved-symbol` in calls of the macro.
- Give no rule.

## Chosen alternative

Require the author to declare the syntax with the first applicable option. The skill can
contain this rule although it is about a tool. R1 has an exception for it.

## Rationale

Source: the project owner proposed a rule for macros on 2026-12-30, and accepted this
order of options and the exception to R1 on the same date.

The standard recommends `with-xxx` macros, so without this rule it causes false findings.
`:clj-kondo/lint-as` is first because it is the smallest declaration and also finds
incorrect bindings. To ignore `:unresolved-symbol` also hides real errors.

A reader can see the declaration in the code, and does not need knowledge of the domain.

## Consequences

- Expected benefit: findings in calls of macros are real errors.
- Expected cost: `:clj-kondo/macroexpand-hook` needs clj-kondo 2026.05.25 or later. An
  older version ignores it without a warning.
- Observed: clj-kondo uses a declaration in other files only from the second run, after
  it writes files to the project configuration directory.
- Observed: one helper function without the marker stops all the generated hooks in its
  namespace, with a clear error.
- Observed: expansion can cause an `:unused-value` finding for a valid form in the body.

## Relationships

- Addresses: [R2@1 — Make Rules Enforceable by Tools](../requirements/R2-make-rules-enforceable-by-tools.md)
- Related to: [D2 — Prefer clj-kondo for Enforcement](D2-prefer-clj-kondo-for-enforcement.md)
- Related to: [R1 — Cover Only Language-Level Standards](../requirements/R1-cover-only-language-level-standards.md)
