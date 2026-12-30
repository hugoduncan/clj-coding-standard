# D12 Configure Source Checks in the Babashka Task

Revision: 2

## Subject

Where a project changes the level of a check in the source checker, or turns it off.

## Alternatives

- Options of the task in `bb.edn`.
- The `:linters` map in `.clj-kondo/config.edn`.
- A new configuration file.

## Chosen alternative

Options of the task in `bb.edn`. The `:linters` option has the same shape as the `:linters`
map of clj-kondo:

```clojure
(source-lint/run
 {:linters {:clj-standards/missing-intention-comment {:level :off}}})
```

## Rationale

Source: the agent, 2026-12-30, during task 013.

- Correctness: clj-kondo merges its configuration from many sources, and does not give the
  result to other tools. A partial copy of that behaviour would ignore some settings.
- Non-complection: the source checker does not depend on the configuration format of
  clj-kondo.
- Optionality: the same shape makes a later move to a file easy.
- Scope: the project already registers the task in `bb.edn`, so no new file is necessary.

## Consequences

- Expected benefit: the opt-out is explicit and near the task, as D6 requires.
- Expected cost: a project turns off hooks and source checks in different files.
- Limit: a project cannot change a level for only some files.
- Observed: the tests change the level to `:off` and `:warning` with this option.

## Relationships

- Related to: [D6 — Enforce Rules Strictly by Default](../D6-enforce-rules-strictly-by-default.md)
- Related to: [D11 — Distribute the Source Checker as a Babashka Library](../D11-distribute-the-source-checker-as-a-babashka-library.md)
