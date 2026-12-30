# D14 Put Checks That clj-kondo Cannot Do in the Source Checker

Revision: 1

## Subject

The tool for a rule that clj-kondo cannot enforce, such as the limit of 800 lines in a file.

## Alternatives

- Add the check to the source checker, `source-lint`.
- Tell projects to install a different tool that has the check, such as `file-lengths` of
  `bb-task-lib`.

## Chosen alternative

Add the check to the source checker. The project owner selected this for the limit on the
length of a file, to have all the checks in one tool.

## Rationale

Source: the project owner, 2026-12-30. The agent supplied this analysis:

- Correctness: `file-lengths` counts all files in its paths. The source checker examines only
  Clojure and Babashka files, to which the rule applies.
- Non-complection: all rules have the same opt-out, as D13 specifies. `file-lengths` cannot
  exclude a file.
- Optionality: a project can turn off the check and use a different tool.
- Scope: the check is small. The source checker already finds and reads the files.

## Consequences

- Expected benefit: a project installs one task for all the rules that clj-kondo cannot check.
- Expected cost: the source checker does again some work that `file-lengths` can do.
- Limit: this decision does not exclude a special tool for a large problem, such as a prose
  linter for Simplified Technical English.

## Relationships

- Addresses: [R2@1 — Make Rules Enforceable by Tools](../requirements/R2-make-rules-enforceable-by-tools.md)
- Related to: [D2 — Prefer clj-kondo for Enforcement](D2-prefer-clj-kondo-for-enforcement.md)
- Related to: [D11 — Distribute the Source Checker as a Babashka Library](D11-distribute-the-source-checker-as-a-babashka-library.md)
- Related to: [D13 — Control Source Checks with the clj-kondo Configuration](D13-control-source-checks-with-the-clj-kondo-configuration.md)
