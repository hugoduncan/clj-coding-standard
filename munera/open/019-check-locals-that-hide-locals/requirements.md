# Check locals that hide locals

## Goal

A project that installs the standard gets an error from `bb source-lint` for each local that
hides a different local, and can permit one.

## Context

The skill tells authors to keep the names of locals unambiguous. The linter
`:shadowed-fn-param` finds only a name that occurs two times in the parameters of one
function. clj-kondo has no linter for other locals. The [ideas](../../../ramora/ideas.md)
document proposed this check.

## Constraints

- Permit a refinement of a local, as D16 specifies.
- Obey D4, D6, D8, D13 and D14.

## Acceptance criteria

- Each type of binding gives an error if it hides a local: function parameters, `let`,
  `loop`, destructuring and `letfn`.
- A refinement gives no error, unless code after it uses the old value.
- These give no error: names that start with `_`, locals with separate scopes, a local in the
  value of the other local, and names that a macro makes.
- The message gives the fix and the line of the hidden local.
- A `.cljc` file has each finding one time.
- The skill states the rule and the exception.
- `bb test` and `bb pre-commit` pass.
