# D10 Put the Expected Value First in Assertions

Revision: 1

## Subject

The order of the arguments when a test compares an expected value with an actual value.

## Alternatives

- Put the expected value first, as in `(is (= 2 (inc 1)))`.
- Put the actual value first, as in `(is (= (inc 1) 2))`.
- Give no rule. Each project selects an order.

## Chosen alternative

Put the expected value first. The rule applies only to assertions in tests, not to
comparisons in other code.

## Rationale

Source: the project owner, 2026-12-30, who accepted the check that the agent proposed. The
agent added the alternatives and these reasons:

- One order lets a reader find the expected value without an analysis of the assertion.
- The examples in the skill already use this order.
- clj-kondo has a built-in linter for this order, but not for the opposite one.

## Consequences

- Expected benefit: assertions are consistent in all projects that use the standard.
- Expected cost: none of importance. Ten local projects gave 4 findings.
- Limit: the linter finds only an expected value that is a constant. It cannot know which
  of two locals or calls is the expected value.
- Limit: without the option `:only-in-test-assertion`, the linter also reports ordinary
  comparisons, which this rule permits.

## Relationships

- Addresses: [R2@1 — Make Rules Enforceable by Tools](../requirements/R2-make-rules-enforceable-by-tools.md)
- Related to: [D2 — Prefer clj-kondo for Enforcement](D2-prefer-clj-kondo-for-enforcement.md)
