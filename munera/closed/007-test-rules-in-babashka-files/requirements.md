# Test the rules in Babashka files

## Goal

The tests show that the shared configuration works in `.bb` files.

## Context

clj-kondo does not examine `.bb` files in directories. The test set-up gives it only
directories, but expects an entry for each `.bb` file. A `.bb` example with violations would
thus have no findings. The standard covers Babashka, and no example uses it.

## Constraints

- Give the `.bb` paths to clj-kondo, as `README.md` tells projects to do.
- Do not repeat each example for Babashka.

## Acceptance criteria

- A `.bb` example has the expected findings for a built-in linter, a hook, and a rule that
  applies only to tests.
- A `.bb` example without violations has no findings.
- The example fails if the test set-up does not give the `.bb` paths.
- `bb test` and `bb pre-commit` pass.
