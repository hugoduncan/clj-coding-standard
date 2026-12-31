# Check the prose in code

## Goal

A project that installs the standard gets an error from `bb source-lint` for prose in its
code that breaks a rule of Simplified Technical English, and can permit one.

## Context

The skill tells authors to write docstrings, comments and test descriptions in Simplified
Technical English. No tool checks this rule. The [ideas](../../../ramora/ideas.md) document
proposed to use Vale. The project owner asked for the check on 2026-12-30.

## Constraints

- If Vale is not available, skip the check and give a warning. The warning does not change
  the exit code.
- Obey D4, D6, D8 and D13.
- Do not copy the dictionary of ASD-STE100, which has a copyright.

## Acceptance criteria

- The check examines comments, docstrings, the descriptions in `testing` and the messages in
  `is`. It does not examine other strings or code examples.
- Each finding has the row and column of the problem in the source file.
- Each rule has its own linter, and all the opt-outs of D13 apply to it.
- Without Vale, `source-lint` reports the findings of the other checks and one warning. There
  is no warning if the check has nothing to do.
- If Vale is available but fails, `source-lint` fails.
- The Vale configuration of the user or the project does not change the result.
- The skill states the rules.
- `bb test` and `bb pre-commit` pass, and CI has Vale.
