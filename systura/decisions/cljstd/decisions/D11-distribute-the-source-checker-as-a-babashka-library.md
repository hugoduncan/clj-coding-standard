# D11 Distribute the Source Checker as a Babashka Library

Revision: 1

## Subject

How a project gets the source checker, `source-lint`, which checks the rules that
clj-kondo cannot check.

## Alternatives

- A library in this repository. A project adds it to `bb.edn` as a git dependency.
- A directory that a project copies, as D7 specifies for the clj-kondo configuration.
- A task in the `bb-task-lib` library.

## Chosen alternative

A library in this repository, with its source in `src/`. A project selects a version with a
commit SHA, and registers the task in its `bb.edn`.

## Rationale

Source: the agent, 2026-12-30, during task 013.

- Correctness: one SHA identifies all the source files. A copy can become incomplete or old.
- Non-complection: the checks stay with the rules that they implement. `bb-task-lib` contains
  general tasks that do not depend on a coding standard.
- Optionality: a project can use the clj-kondo configuration without the source checker. A
  library does not prevent a different method of distribution later.
- Scope: Babashka already gets git dependencies, so a release is not necessary.

D7 selected a copy because clj-kondo loads its configuration from the project. That reason
does not apply to a Babashka task.

## Consequences

- Expected benefit: an update changes one SHA.
- Expected cost: a project uses two installation methods, one for each tool.
- Limit: a project needs Babashka and Java. It does not need special access, because this
  repository became public on 2026-12-30.
- Observed: a separate project installed the library from a local Git repository, as
  `README.md` describes, and got the expected findings.

## Relationships

- Addresses: [R2@1 — Make Rules Enforceable by Tools](../requirements/R2-make-rules-enforceable-by-tools.md)
- Related to: [D2 — Prefer clj-kondo for Enforcement](D2-prefer-clj-kondo-for-enforcement.md)
- Related to: [D7 — Distribute the Linter Configuration as One Directory](D7-distribute-the-linter-configuration-as-one-directory.md)
