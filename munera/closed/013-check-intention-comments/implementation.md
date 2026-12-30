# Implementation log

- A trial script examined eight local projects with 4,913 tests. 3,397 tests obey the rule,
  1,490 have no comment, and 26 have a comment above `deftest`. rewrite-clj found a form at
  each location that clj-kondo gave.
- 12 samples from four projects contained no incorrect findings. In `mcp-tasks`, some tests have the comment in
  a set-up macro, before the first `testing` form. These give a finding, as designed.
- `clj-kondo` gives each definition in a `.cljc` file one time for each language.
- The finished checker gives 1,516 findings in the eight projects, the same number as the
  trial script. It also reports a syntax error in a fixture of `gordian`, correctly. The
  slowest project took 14 seconds.
- The analysis marks the ClojureScript copy of a test in a `.cljc` file as
  `cljs.test/deftest`, so the checker needs no removal of duplicates.
- The first version failed for an absolute path. A test now covers this.
- Changes to the code that broke the empty comment, ignored form, `.bb` file and syntax
  error cases made the tests fail.
- `bb cljdev check` needs `deps.edn`, which did not exist before. The `:dev` alias gives its
  REPL the libraries that Babashka contains.
- `bb pre-commit` failed in a new clone, because a task file had a link to `VISION.md`, which
  Git ignores. It passed after the removal of the link. The CI job did not run with act, because no
  container runtime was available, and did not run on GitHub yet.
