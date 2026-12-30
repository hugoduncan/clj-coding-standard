# Check the length of lines

## Goal

A project that installs the standard gets a finding for each line with more than 90
characters, and can change this limit.

## Context

The project owner asked for the check, with a default of 90 characters. The standard has a
limit for the length of a file, but none for the length of a line.

## Constraints

- Obey D2, D4, D6 and D15.

## Acceptance criteria

- A line with 91 characters gives a finding. A line with 90 characters gives none.
- The check examines code, docstrings and comments.
- A line that contains a URL gives no finding.
- A project can change the limit, or turn off the check, in its own configuration.
- The skill gives the rule, and `README.md` tells users how to change the limit.
- `bb pre-commit` passes.
