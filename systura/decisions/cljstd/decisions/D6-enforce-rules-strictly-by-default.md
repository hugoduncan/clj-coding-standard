# D6 Enforce Rules Strictly by Default

Revision: 1

## Subject

The default enforcement of the tool checks in the standard, and how a project changes it.

## Alternatives

- Opt-out: each check is on and makes the tool fail, until a project turns it off.
- Opt-in: a project turns on each check that it wants.
- Advisory: each check is on, but only some findings make the tool fail.

## Chosen alternative

Opt-out. A project that installs the standard gets strict enforcement of all its checks.

- Each check is on by default, and a finding gives a non-zero exit code.
- In clj-kondo, each check has the level `:warning` or `:error`. The shared configuration
  does not use `:info` or `:off` for a rule.
- A project can turn off each check independently, in its own configuration.

## Rationale

Source: the project owner, 2026-12-30, who selected opt-out so that enforcement is strict
by default. The agent added the other alternatives for comparison, and these reasons:

- With opt-in or advisory checks, a project can miss a rule and not know it.
- An opt-out is explicit in the configuration of the project, so a reviewer can see it.

## Consequences

- Expected benefit: projects and coding agents get the full standard without more
  configuration.
- Expected cost: an existing project can get many findings when it installs or updates the
  standard. It must correct them or opt out.
- Expected cost: a check with many false findings makes projects fail, so measure a check
  on real code before you add it.
- Limit: a check that needs data from the project, such as a namespace prefix, cannot
  operate until the project supplies the data.
- Limit: a project that runs clj-kondo with `--fail-level error` does not fail on warnings.
- Observed: clj-kondo 2026.12.07 exits with 2 for warnings, 3 for errors, and 0 for
  `:info` findings. The two failing levels thus differ only in their label by default.
- Observed: all the rules in the shared configuration have a failing level.
- Observed: a project must turn off the rules for tests in `:config-in-ns`, not in
  `:linters`.

## Relationships

- Addresses: [R2@1 — Make Rules Enforceable by Tools](../requirements/R2-make-rules-enforceable-by-tools.md)
- Related to: [D2 — Prefer clj-kondo for Enforcement](D2-prefer-clj-kondo-for-enforcement.md)
