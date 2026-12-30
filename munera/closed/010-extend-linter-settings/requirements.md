# Extend the linter settings

## Goal

A project that installs the standard gets findings for the violations that clj-kondo can
find with settings only, in the rules for dynamic resolution, lazy sequences, mocks, source
inspection and the order of assertions.

## Context

The [rule enforcement](../../../ramora/rule-enforcement.md) inventory shows that settings
can complete some partial checks. The project owner selected these additions, and the new
rule in D10.

## Constraints

- Add no hooks.
- Do not add `for`, `concat`, `repeat` and similar functions. They need a separate
  decision, because they gave about 950 findings in ten projects.
- Do not add `eval` and `load-string`. The skill does not name them.
- Permit the transducer arities of the lazy functions.
- Apply the rules for mocks and source inspection only to tests.
- Obey D2, D4, D6, D8 and D10.

## Acceptance criteria

- `resolve`, `ns-resolve`, `find-var` and `intern` give a finding.
- The lazy arities of `mapcat`, `map-indexed`, `keep-indexed`, `partition-all`,
  `partition-by`, `distinct`, `dedupe`, `interpose`, `drop`, `take-while`, `drop-while`
  and `take-nth` give a finding, and the transducer arities do not. `partition-all` with a
  step has no transducer arity, and gives no finding.
- `with-redefs-fn`, `alter-var-root` and `source-fn` give a finding in tests only.
- An assertion with a constant expected value in the second position gives a finding. An
  ordinary comparison does not.
- The corpus has a failing example for each function.
- `bb test` and `bb pre-commit` pass.
