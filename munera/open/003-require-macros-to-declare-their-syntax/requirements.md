# Require macros to declare their syntax

## Goal

The coding skill tells an author how to make each macro lint correctly, and the corpus
shows that the instructions work.

## Context

The skill recommends `with-xxx` macros. clj-kondo reports the symbols that such a macro
binds as unresolved, unless the macro declares its syntax. The project owner accepted the
rule and the exception to R1 on 2026-12-30.

## Constraints

- Add only the accepted rule to the skill.
- Do not add a check that finds macros without a declaration.
- The tests can require clj-kondo 2026.05.25 or later.

## Acceptance criteria

- The skill contains the rule, with the three options in order of preference.
- R1 permits the rule, and a decision gives the reason.
- The corpus has a macro without a declaration that causes false findings, and macros
  with each of the two markers that do not.
- An example shows that a real error in the body of a declared macro is still found.
- `README.md` gives the minimum version and tells projects to commit the generated files.
- `bb test` and `bb pre-commit` pass.
