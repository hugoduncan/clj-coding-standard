# D16 Permit the Refinement of a Local

Revision: 1

## Subject

The locals that can have the name of another local that is in scope.

A local is a refinement if its value comes from the local that it hides, and no code after
its scope uses the hidden local. An example is `(let [id (or id :samples)] ...)`.

## Alternatives

- Report each local that hides a local, unless it is a refinement.
- Report each local that hides a local.

## Chosen alternative

Report each local that hides a local, unless it is a refinement. The check is
`:clj-standards/shadowed-local` in the source checker.

It does not apply to names that start with `_`, because code does not use them.

## Rationale

Source: the project owner, 2026-12-30, who selected this from the two alternatives. The agent
supplied this analysis:

- Correctness: the check reports the names that can mislead a reader. After a refinement, the
  old value has no use, so the name has only one meaning for the code that follows. A
  different name would keep the old value available for incorrect use.
- Non-complection: the check needs the usages of locals, and not only their scopes.
- Optionality: a change to the second alternative later gives projects new findings. The
  opposite change does not.
- Scope: the rule in the skill gets one exception.

## Consequences

- Expected benefit: few findings for a common idiom, as D6 recommends. In eleven projects of
  the owner, 676 of the 817 locals that hide a local are refinements.
- Expected cost: these projects get 141 findings to correct or permit.
- Limit: the check does not report many successive refinements of one name.
- Limit: the check uses the order in which clj-kondo gives identifiers to locals. clj-kondo
  does not document this order, so a new version can change it. A corpus example shows such a
  change.

## Relationships

- Addresses: [R2@1 — Make Rules Enforceable by Tools](../requirements/R2-make-rules-enforceable-by-tools.md)
- Related to: [D6 — Enforce Rules Strictly by Default](D6-enforce-rules-strictly-by-default.md)
- Related to: [D14 — Put Checks That clj-kondo Cannot Do in the Source Checker](D14-put-checks-that-clj-kondo-cannot-do-in-the-source-checker.md)
