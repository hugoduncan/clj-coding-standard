# D13 Control Source Checks with the clj-kondo Configuration

Revision: 1

## Subject

How a project changes the level of a check in the source checker, or turns it off for all
its code, a namespace or a form.

## Alternatives

- Use the configuration files, the namespace metadata and the ignore hints of clj-kondo.
- Copy the mechanism, with a different file name and hint, such as
  `#_{:clj-standards/ignore [...]}`.
- Keep the options of the task in `bb.edn`, as D12 specified.

## Chosen alternative

Use the mechanism of clj-kondo. The source checker gets the merged configuration from
clj-kondo and obeys these parts of it, for its own linters:

- `:linters`, with `:level`
- `:ignore`
- `:config-in-ns`, including groups from `:ns-groups`
- `:clj-kondo/config` and `:clj-kondo/ignore` in the metadata of a namespace
- `#_:clj-kondo/ignore` and `#_{:clj-kondo/ignore [...]}` before a form
- `:exclude-files`

The options of the task do not change the checks.

## Rationale

Source: the project owner, 2026-12-30, who asked for a mechanism to disable the linters,
preferably one that mirrors clj-kondo. The agent selected the first alternative.

- Correctness: the clj-kondo pod returns the configuration after all merges. D12 assumed that
  clj-kondo does not give it to other tools, which was incorrect.
- Non-complection: a rule has one opt-out, and its user does not need to know which tool
  does the check. The cost is that the checker depends on the format of the clj-kondo
  configuration.
- Optionality: if a check moves between a hook and the source checker, projects do not
  change their configuration or hints.
- Scope: clj-kondo supports hints for other tools, through the option `:exclude` of its
  linter `:redundant-ignore`. clojure-lsp uses the same method.

## Consequences

- Expected benefit: an author who knows clj-kondo knows how to disable a source check.
- Expected cost: the checker applies the configuration itself, so a new feature of the
  clj-kondo configuration does not apply until the checker supports it.
- Limit: `:config-in-call` and hints for one language of a `.cljc` file have no effect.
- Limit: a hint needs a form after it. For a comment at the end of a file, use the
  metadata of the namespace.
- Limit: the hint must name the linter. For a hint without names, clj-kondo can report
  `:redundant-ignore`, with the level `:info`, which does not stop a commit.
- Observed: clj-kondo 2026.12.07 accepts linter names that it does not know.

## Relationships

- Replaces: [D12 — Configure Source Checks in the Babashka Task](archived/D12-configure-source-checks-in-the-babashka-task.md)
- Related to: [D2 — Prefer clj-kondo for Enforcement](D2-prefer-clj-kondo-for-enforcement.md)
- Related to: [D6 — Enforce Rules Strictly by Default](D6-enforce-rules-strictly-by-default.md)
- Related to: [D11 — Distribute the Source Checker as a Babashka Library](D11-distribute-the-source-checker-as-a-babashka-library.md)
