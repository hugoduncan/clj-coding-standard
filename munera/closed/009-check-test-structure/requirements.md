# Check test structure

## Goal

A project that installs the standard gets an error for each test that has a docstring, and
for each test that does not describe its expected behaviour with `testing`.

## Context

The skill permits no docstring in `deftest`, and asks for `testing` forms that read like a
specification. clj-kondo reports a docstring only as an unused value, and it reports
nothing for a test without `testing`. The project owner selected these two rules together,
because clj-kondo permits only one hook for `deftest`.

## Constraints

- Do not judge the wording of a description. That needs a reviewer.
- Do not check the intention comment. A hook cannot see comments.
- Keep the check of generic test names, with no change in its behaviour.
- Obey D2, D4, D6 and D8.

## Acceptance criteria

- A string at the start of the body of a test gives an error at the string.
- A test without a `testing` form that has a description and a body gives an error at the
  name. A blank string is not a description.
- A `testing` form can be at any depth, such as in `let` or `doseq`, and can use an alias or
  a calculated description.
- A project can turn off each check independently.
- Samples from real projects contain no incorrect findings.
- `bb test` and `bb pre-commit` pass.
