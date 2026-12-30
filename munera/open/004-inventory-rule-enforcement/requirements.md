# Inventory the enforcement of rules

## Goal

A maintainer can see which tool check enforces each rule of the coding skill, or why no
tool can, and can select the first custom check from evidence.

## Context

R2 requires a tool check, or a reason, for each rule. No document gives this information.
`VISION.md` proposes custom checks and a delivery order, but does not list all the rules.

## Constraints

- Do not add or change a check, a rule or the configuration.
- Test the claims about clj-kondo. Do not rely only on its documentation.
- Only read the projects that supply measurements.

## Acceptance criteria

- A document lists each rule of the skill, with its check or the reason for no check.
- The document names the simplest tool that can do each missing check.
- The task records how often the candidate checks find something in real code.
- The task recommends one rule for the first custom check, and gives the alternatives.
- `bb pre-commit` passes.
