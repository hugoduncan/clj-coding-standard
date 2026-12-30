# Implementation log

## Evidence for the test set-up

With one run, `macro-syntax` reported false errors in `passing.clj`. With two runs, all
findings agreed with the expected findings that were written before the test.

A new clone that contained the generated files, but no cache, gave correct findings on
its first run.
