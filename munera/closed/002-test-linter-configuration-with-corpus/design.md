# Design

## Corpus

Each directory in `corpus/` contains the examples for one rule. It has the layout of a
small project, with `src/` and `test/` directories as necessary. The file `expected.edn`
maps each example file to its expected findings. A file that passes has an empty list,
so that a missing or additional file is visible.

Expected findings are not comments in the code, because later checks examine comments.

The corpus is not in the `test/` directory of this repository. The configuration applies
its test rules to paths that contain `test/`.

## Shared set-up

A macro makes a temporary project configuration for the duration of its body. It installs
the shared file in the same way as `README.md` does, with `:config-paths`. The caller can
give a local configuration, as a consumer project can. A function runs the clj-kondo
command on the `src` and `test` directories of one example project and returns the
findings.

The set-up isolates the run from the user's configuration and from the clj-kondo cache.

## Tests

- One test examines each directory in the corpus.
- One test derives the rules from the configuration, and finds each in the expected
  findings of the corpus.
- One test overrides a rule in the local configuration.

The tests run in Babashka with `bb test`.
