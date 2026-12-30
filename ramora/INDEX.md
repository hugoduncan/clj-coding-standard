# Documentation index

Start here. Then read only the documents that apply to the current question.

## Documents

- [Project overview](../README.md): purpose, status, installation and usage.
- [Coding skill](../skills/clojure-coding-standards/SKILL.md): the rules of the
  coding standard.
- [clj-kondo configuration](../clj-kondo/clj-standards/config.edn): the rules that
  clj-kondo checks, with built-in linters and hooks.
- [Source checker](../src/clj_standards/source_lint.clj): the rules that clj-kondo cannot
  check. The [README](../README.md) tells you how to install and use it.
- [Rule enforcement](rule-enforcement.md): the tool check for each rule, or the reason for
  no check.
- [Continuous integration](continuous-integration.md): the GitHub Actions workflow, and
  how to run it locally.
- [Rule corpus](rule-corpus.md): the examples that test the rules, and how to add one.
- [Ideas](ideas.md): proposals for future checks and work, which are not commitments.

## Add a document

Put the document in `ramora/`, give it a descriptive name, and add a link here. Keep
each file at or below 1,000 words. Split a longer file into a directory with the same
base name, and make the original file an index of its sections.
