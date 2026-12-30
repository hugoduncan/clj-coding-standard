# Design

`source-lint` is a Babashka task. It uses two tools, and each does what it is good at:

1. clj-kondo analyses the paths and gives the location of each test. It resolves aliases,
   referred names and macros that have the syntax of `deftest`.
2. rewrite-clj, which is part of Babashka, reads the same file with its comments. The
   checker finds the form at the location, and examines the nodes after the name.

The code has two namespaces. `clj-standards.source-lint` does the input and output: it runs
clj-kondo, reads files, writes findings and selects the exit code.
`clj-standards.source-lint.intention-comment` is pure: it receives the text of a file and
the definitions of its tests, and returns findings.

## Place of the comment

The comment must be before the first form of the test. A comment above `deftest`, or in a
nested form, does not satisfy the rule, because the skill says that a test starts with its
comment. Ignored forms, such as clj-kondo ignore comments, can be before the comment.

## Findings

The linter is `:clj-standards/missing-intention-comment`, with the level `:error`. The
location is the name of the test, as in the checks of the `deftest` hook. The exit codes
are those of clj-kondo: 0, 2 for warnings and 3 for errors. Other failures give 1.

If clj-kondo reports that it cannot read a file, the checker reports the same finding.
Without this, a file with a syntax error would pass.

## Tests

The corpus shows both tools. The test set-up adds the findings of `source-lint` to those of
clj-kondo, so each example must also obey the new rule. One more test runs the task in a
temporary project that installs it as `README.md` describes.
