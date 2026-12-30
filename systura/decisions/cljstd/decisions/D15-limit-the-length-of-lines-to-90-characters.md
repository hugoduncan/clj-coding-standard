# D15 Limit the Length of Lines to 90 Characters

Revision: 1

## Subject

The largest number of characters in a line of Clojure or Babashka code, and the check for it.

## Alternatives

For the check:

- Configure the built-in clj-kondo linter `:line-length`.
- Add a check to the source checker, `source-lint`.

For a line that contains a URL:

- Permit the line.
- Report the line, as any other line.

## Chosen alternative

The limit is 90 characters, and a project can change it. Configure the built-in linter, with
`:max-line-length 90` and `:exclude-urls true`.

## Rationale

Source: the project owner, 2026-12-30, who asked for the check, the default of 90 and the
option to change it. The agent selected the linter and the exception for URLs:

- Correctness: the built-in linter counts characters, and examines code, comments, docstrings
  and `.bb` files. An author cannot split a URL.
- Non-complection: D2 prefers clj-kondo, and D14 applies only to checks that it cannot do.
- Optionality: a project changes the limit with one key of its own configuration.
- Scope: the check needs no code.

## Consequences

- Expected benefit: a project gets the check when it updates the shared configuration.
- Expected cost: existing projects get many findings. Eleven projects of the owner have from
  15 to 4,059 lines with more than 90 characters.
- Limit: clj-kondo 2026.12.07 does not obey the configuration of a namespace, or of a group
  of namespaces, for this linter. A project has one limit for all its code.
- Limit: a hint applies to a form and the comments in it, but not to a comment outside a form.
  The option `:exclude-pattern` can permit such a comment.
- Limit: the message comes from clj-kondo, so it does not give a fix as D8 specifies.

## Relationships

- Addresses: [R2@1 — Make Rules Enforceable by Tools](../requirements/R2-make-rules-enforceable-by-tools.md)
- Related to: [D2 — Prefer clj-kondo for Enforcement](D2-prefer-clj-kondo-for-enforcement.md)
- Related to: [D6 — Enforce Rules Strictly by Default](D6-enforce-rules-strictly-by-default.md)
- Related to: [D14 — Put Checks That clj-kondo Cannot Do in the Source Checker](D14-put-checks-that-clj-kondo-cannot-do-in-the-source-checker.md)
