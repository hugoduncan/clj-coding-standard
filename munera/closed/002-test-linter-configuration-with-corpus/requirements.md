# Test the linter configuration with a corpus

## Goal

Tests show that each rule in the
[linter configuration](../../../clj-kondo/clj-standards/config.edn) reports what it must report,
and does not report permitted code.

## Context

The configuration has no tests. The checks that come later need examples of correct and
incorrect code too. The project owner asked on 2026-12-30 for a corpus of rule examples,
with these tests as its first consumer.

## Constraints

- Test the configuration as a project that installs it with the instructions in
  `README.md`.
- The user's own clj-kondo configuration must not change the results.
- Do not change the rules in the configuration.
- Do not add custom checks, or examples for rules that have no check.

## Acceptance criteria

- Each configured rule has an example that fails and an example that passes.
- The tests compare all findings: rule, level, location and message. An unexpected
  finding is a failure.
- A test fails if a configured rule has no failing example.
- A test shows that a project can override a shared rule and keep the others.
- One command runs all the tests.
