# D4 Test Rules with a Corpus of Examples

Revision: 1

## Subject

The code on which the project tests its tool checks.

## Alternatives

- Write small examples for each rule, with the exact findings that are expected.
- Use pinned versions of real Clojure projects.
- Write the examples as strings in the test code.

## Chosen alternative

Write small examples for each rule, with the exact findings that are expected. Keep the
examples in `corpus/`, and keep the expected findings in a data file, not in the code.

## Rationale

Source: the project owner, 2026-12-30, selected rule examples and not real projects. The
agent proposed the location and the data file. Real projects have no known correct
findings, so they can measure false positives but cannot give a pass or fail result.
The agent added the third alternative for comparison: strings hide the file paths, and
some rules use the paths.

## Consequences

- Expected benefit: checks from different tools can use the same examples.
- Expected cost: an edit to an example can change the expected locations.
- Limit: the corpus does not measure false positives in real code. That can be a
  separate activity.
- Observed: none at this time.

## Relationships

- Related to: [R2 — Make Rules Enforceable by Tools](../requirements/R2-make-rules-enforceable-by-tools.md)
