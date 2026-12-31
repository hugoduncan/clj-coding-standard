# D18 Check Four Rules of Simplified Technical English

Revision: 1

## Subject

The rules of Simplified Technical English (ASD-STE100) that a tool enforces in the prose of
code.

## Alternatives

- A small set of rules that a tool can check with few false findings.
- The full specification, with its dictionary of approved words.
- A general style for technical prose, such as `proselint`.

## Chosen alternative

A small set. Each rule has its own linter in the source checker:

- `:clj-standards/long-sentence`: a sentence has a maximum of 25 words.
- `:clj-standards/contraction`: there are no contractions, such as `don't`.
- `:clj-standards/semicolon`: there are no semicolons.
- `:clj-standards/unapproved-word`: there are no words from a short list, such as `utilize`
  and `prior to`, that have a simple alternative.

## Rationale

Source: the agent, 2026-12-30, during task 020. A prototype examined approximately 25,000 texts
in six projects.

- Correctness: these rules do not depend on the meaning. Other rules, such as the rule for the
  passive voice, need grammar or have exceptions that a tool cannot find.
- Non-complection: each rule has its own opt-out, as D6 requires.
- Optionality: a new linter can add a rule later.
- Scope: the dictionary has a copyright, and it does not contain the terms of programming. The
  short list has only words for which one alternative is almost always correct.

## Consequences

- Expected benefit: an author gets the most frequent errors, each with its correction.
- Expected cost: an existing project can get hundreds of findings. It must correct them or opt
  out.
- Limit: prose without findings can still break other rules of Simplified Technical English.
- Limit: Vale does not count inline code as words, so a sentence with code can be longer.
- Limit: ASD-STE100 permits only 20 words in a sentence of a procedure. The check cannot
  identify a procedure, so it uses the limit for descriptions.

## Relationships

- Addresses: [R2@1 — Make Rules Enforceable by Tools](../requirements/R2-make-rules-enforceable-by-tools.md)
- Related to: [D6 — Enforce Rules Strictly by Default](D6-enforce-rules-strictly-by-default.md)
- Related to: [D17 — Check Prose with Vale](D17-check-prose-with-vale.md)
