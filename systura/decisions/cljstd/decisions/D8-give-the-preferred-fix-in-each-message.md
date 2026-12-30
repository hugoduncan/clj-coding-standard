# D8 Give the Preferred Fix in Each Message

Revision: 1

## Subject

The text of the messages that the standard writes for its checks, in hooks and in settings
such as `:discouraged-var`. The messages of built-in linters are not included, because the
standard cannot change them.

## Alternatives

- State the preferred fix.
- State the rule.
- State the rule and the fix, in two or more sentences.

## Chosen alternative

The message of each custom check gives the preferred fix, in one short sentence. The fix
must satisfy the standard, not only stop the finding.

If a rule has no single correct fix, the message gives the preferred alternative, and the
skill gives the exceptions. A message can include a detail from the code, such as a suffix.

## Rationale

Source: the project owner, 2026-12-30, who asked for a terse message of one line, proposed
the preferred fix, and accepted this wording.

- The finding already shows where the problem is. The reader needs to know what to do.
- A coding agent can see the finding without the skill, and can follow a fix mechanically.
  For example, "Remove the suffix -test" changes `inc-test` to `inc`, which stops the
  finding but does not satisfy the standard.
- A good fix also implies the rule, so a second sentence is not necessary.

## Consequences

- Expected benefit: a reader can correct the code from the finding only.
- Expected cost: a change to a message also changes the expected findings in the corpus.
- Limit: a tool cannot check that a message gives a good fix. A reviewer must do it.
- Observed: none at this time.

## Relationships

- Addresses: [R2@1 — Make Rules Enforceable by Tools](../requirements/R2-make-rules-enforceable-by-tools.md)
- Related to: [D6 — Enforce Rules Strictly by Default](D6-enforce-rules-strictly-by-default.md)
