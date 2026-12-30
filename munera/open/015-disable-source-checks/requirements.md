# Disable source checks as in clj-kondo

## Goal

A project can disable a check of `source-lint` in the same ways, and in the same places, as
a check of clj-kondo.

## Context

The project owner asked for a mechanism to disable the linters of the source checker,
preferably one that mirrors clj-kondo. At this time, a project can only turn off a check
for all its code, with an option in `bb.edn`.

## Constraints

- Do not write a second implementation of the merge of clj-kondo configurations.
- Have only one mechanism. Remove the `:linters` option of the task.
- Obey D4, D6, D8 and D13.

## Acceptance criteria

- A project can change the level of a check in `.clj-kondo/config.edn`.
- A project can disable a check for a namespace, a group of namespaces and a form.
- A hint for one linter does not disable another linter, or affect code outside its form.
- The checker does not examine files that `:exclude-files` selects.
- With the shared configuration, clj-kondo does not report a hint for a source check as
  redundant.
- `bb test` and `bb pre-commit` pass.
