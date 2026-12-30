# Check the length of files

## Goal

A project that installs the standard gets an error from `bb source-lint` for each file with
more than 800 lines, and can permit a file.

## Context

The skill gives a maximum of 800 lines for each file, but no check exists. The project owner
wants the check in our own tool, and expects that some files need an exclusion.

## Constraints

- Use the opt-outs of D13. Do not add a second mechanism.
- Count all lines, including comments and blank lines, because the skill has no exception.
- Obey D4, D6, D8, D13 and D14.

## Acceptance criteria

- A file with 801 lines gives one error. A file with 800 lines gives none.
- The check examines `.clj`, `.cljc` and `.bb` files, with or without a namespace.
- A project can permit one file, a group of files, or all files.
- An opt-out for this check does not disable another check.
- `README.md` tells users how to permit a file.
- `bb test` and `bb pre-commit` pass.
