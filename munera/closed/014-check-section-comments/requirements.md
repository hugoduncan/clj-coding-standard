# Check for decorated comments

## Goal

A project that installs the standard gets an error from `bb source-lint` for each comment
that uses decoration to separate sections.

## Context

The skill says that a section separator has the prefix `;;;` and no decorative lines.
`source-lint` can read comments, but has only one check. The project owner selected this
rule as the next one.

## Constraints

- Do not judge if a `;;` comment is a section heading. That needs a reviewer.
- Permit Markdown in comments, because notebooks such as those of Clerk use it.
- Do not change the behaviour of the check of intention comments.
- Obey D4, D6, D8 and D12.

## Acceptance criteria

- A line of decoration gives an error, with or without a heading in the same line.
- A comment with four or more semicolons gives an error.
- Markdown headings, tables and code fences give no findings.
- The check examines all `.clj`, `.cljc` and `.bb` files in the paths, not only tests.
- A project can turn off each source check independently.
- Samples from real projects contain no incorrect findings.
- `bb test` and `bb pre-commit` pass.
