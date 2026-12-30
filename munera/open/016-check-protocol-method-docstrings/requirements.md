# Check the docstrings of protocol methods

## Goal

A project that installs the standard gets a finding for each public protocol method without
a docstring.

## Context

The skill says that public functions get docstrings, and that protocols are better than
multimethods. `:missing-docstring` finds functions, macros and vars, but gives no finding
for a protocol or its methods. Thus the
[inventory](../../../ramora/rule-enforcement/documentation-rules.md) shows the rule as
Partial. The project owner selected this rule as the next one.

## Constraints

- Check only that a docstring exists. Do not check its content.
- Do not require a docstring for the protocol itself. The rule is about functions.
- Tell the author to put the docstring after the argument vectors. The syntax of
  `defprotocol` requires this, but the skill now says that docstrings always come before
  the argument vector.
- Obey D2, D4, D6 and D8.

## Acceptance criteria

- A method without a docstring gives a finding at its name.
- These methods give no finding: a method with a docstring after one or more argument
  vectors, a private method, and a method of a private protocol.
- Options of the protocol, such as `:extend-via-metadata true`, do not change the findings.
- A project can turn off the check by its linter name.
- The skill gives the position of the docstring in a protocol method.
- Samples from real projects contain no incorrect findings.
- The inventory shows the rule as Checked.
- `bb test` and `bb pre-commit` pass.
