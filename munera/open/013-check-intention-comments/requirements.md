# Check intention comments with a source checker

## Goal

A project that installs the standard can run `bb source-lint`, and gets an error for each
test that does not start with an intention comment.

## Context

The skill asks for an intention comment at the start of each test. clj-kondo discards
comments, so neither its linters nor its hooks can check this rule. The project owner asked
for a checker that is independent of clj-kondo. [VISION.md](../../../VISION.md) gives it the
name `source-lint`.

This task is the first slice of that checker. The rule for the length of a file is not the
first, because `file-lengths` in `bb-task-lib` can already check it.

## Constraints

- Do not judge the content of a comment. That needs a reviewer.
- Do not add other rules. Each one is a separate task.
- Do not write a second implementation of symbol resolution.
- Obey D2, D4, D6 and D8.

## Acceptance criteria

- A test without a comment between its name and its first form gives an error at the name.
  A comment without text is not an intention comment.
- The check finds tests that use an alias or a referred name of `deftest`, and tests in
  `.clj`, `.cljc` and `.bb` files.
- A finding shows the file, line, column, level, message and rule identifier.
- A finding gives a non-zero exit code. A project can turn off the check.
- A file that the checker cannot read gives an error.
- Samples from real projects contain no incorrect findings.
- This repository obeys the rule, in the commit hooks and in CI.
- `bb test` and `bb pre-commit` pass.
