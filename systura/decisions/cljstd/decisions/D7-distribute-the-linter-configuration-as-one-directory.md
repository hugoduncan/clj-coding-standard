# D7 Distribute the Linter Configuration as One Directory

Revision: 1

## Subject

How a project gets the shared clj-kondo configuration and its hooks.

## Alternatives

- One directory, `clj-kondo/clj-standards/`, that a project copies into `.clj-kondo/`.
- A configuration file and a separate directory of hooks, with a copy command for each.
- A library with a clj-kondo export, which clj-kondo copies from the classpath.

## Chosen alternative

One directory that a project copies. It has the same layout in this repository and in the
project.

## Rationale

Source: the agent, 2026-12-30, during task 005. The first hook needs a file in addition to
the configuration.

- A second copy command is easy to miss. The configuration then refers to a hook that does
  not exist.
- A library needs a release and a dependency, and the project has no releases. The
  directory does not prevent this alternative later.

## Consequences

- Expected benefit: a new hook does not change the installation instructions.
- Expected cost: a project must copy the full directory again to get an update.
- Limit: a copy on top of an old directory does not remove files that the standard no
  longer has.
- Observed: clj-kondo 2026.12.07 loads hooks from a directory in `:config-paths`.

## Relationships

- Addresses: [R2@1 — Make Rules Enforceable by Tools](../requirements/R2-make-rules-enforceable-by-tools.md)
- Related to: [D2 — Prefer clj-kondo for Enforcement](D2-prefer-clj-kondo-for-enforcement.md)
