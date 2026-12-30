# R1 Cover Only Language-Level Standards

Revision: 3

## Subject

The content of the coding standard: the coding skill and the tool configuration.

## Required outcome or constraint

The standard must contain only language-level rules for Clojure and Babashka. It must
not contain design rules or architecture rules.

A rule is language-level if a reader can judge it from the code and the semantics of
Clojure, without knowledge of the project's domain or intended structure.

Exception: the standard can contain the rule that macros declare their syntax for
clj-kondo. D5 gives the reason.

## Rationale/source

Source: the project owner, 2026-12-30. The owner accepted the test for a
language-level rule, and the exception for macros, on the same date.

Unknown: the owner did not state the reason.

## Satisfaction criterion

A review applies the test to each rule in the standard. Each rule
passes, or is the exception.
