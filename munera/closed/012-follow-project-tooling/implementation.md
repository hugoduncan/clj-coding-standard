# Implementation log

- `cljfmt` found one incorrect line in the repository, and none in `corpus/`.
- `bb outdated` found no outdated dependencies.
- In a clone, the commit hook rejected a file with incorrect formatting.
- The CI job passed locally with act on Linux arm64. It did not run on GitHub yet.
- In a directory without a `mise` version for act, use `mise x act@0.2.99 -- bb act`.
