# Documentation index

Start here. Then read only the documents that apply to the current question.

## Documents

- [Project overview](../README.md): purpose, status, installation and usage.
- [Coding skill](../skills/clojure-coding-standards/SKILL.md): the rules of the
  coding standard.
- [clj-kondo configuration](../clj-kondo/clj-standards.edn): the rules that the
  built-in linters check.
- [Rule enforcement](rule-enforcement.md): the tool check for each rule, or the reason for
  no check.
- [Vision](../VISION.md): the planned checks and their delivery order.
- [Continuous integration](continuous-integration.md): the GitHub Actions workflow, and
  how to run it locally.
- [Rule corpus](rule-corpus.md): the examples that test the rules, and how to add one.

## Add a document

Put the document in `ramora/`, give it a descriptive name, and add a link here. Keep
each file at or below 1,000 words. Split a longer file into a directory with the same
base name, and make the original file an index of its sections.
