# Ideas

These are proposals for future work. They are not commitments, and no tool does them now.
To start one, create a task in the [board](../munera/board.md), then remove the idea from
this file.

The [rule enforcement](rule-enforcement.md) inventory shows the other missing checks.

## Checks

Requirement
[R1](../systura/decisions/cljstd/requirements/R1-cover-only-language-level-standards.md)
limits the standard to language-level rules. Decision
[D6](../systura/decisions/cljstd/decisions/D6-enforce-rules-strictly-by-default.md) makes
each check strict by default. Measure these checks on real projects before you add them,
because they can give many false findings.

- **Pipelines:** find specific patterns where a transducer or `eduction` prevents an
  intermediate lazy sequence. The current check finds only calls to listed functions.
- **Isolation of tests:** find known sources of shared state, side effects or
  nondeterminism in tests. The current checks find only some of these, such as
  `Thread/sleep`. A call that the tool cannot resolve does not show that a function is pure
  or impure.
- **Prose:** extract comments, docstrings, test descriptions and assertion messages, and
  use Vale to check them for Simplified Technical English. Give each finding its position
  in the original file. Exclude strings that are program data. `source-lint` already reads
  the comments, so it can possibly do the extraction.

## Changes to rules

When a shared rule changes, tell the projects that use it what the tools will now report,
and how to respond. This becomes important at the first release.

## Order of work

1. Prose, because `source-lint` already reads the source.
2. Relations between forms, which need clj-kondo analysis: forward declarations, locals
   that hide other locals, and reads of dynamic vars.
3. Uncertain checks: pipelines and the isolation of tests.
