# Follow the project tooling instructions

## Goal

This repository has the tools that the project tooling instructions of the owner ask for in
a Clojure project, and later sessions know that the instructions exist.

## Context

The [instructions](https://github.com/hugoduncan/project-tooling-setup) ask for a formatter
with a commit gate, and for a report of outdated dependencies. This repository has neither,
and no file refers to the instructions.

## Constraints

- Use the tasks of `bb-task-lib`.
- Do not add `style-lint`. It needs a selection of Vale rules, which is a separate decision.
- Do not add a Polylith layout, releases or API documentation. We do not publish a library.

## Acceptance criteria

- `bb code-format` checks all our code and the corpus, and `bb code-format fix` corrects it.
- `bb pre-commit` fails if a file has incorrect formatting, locally and in CI.
- `bb outdated` reports outdated dependencies.
- `AGENTS.md` refers to the instructions.
