# Implementation log

- A trial script examined eight local projects with 4,913 tests. 3,397 tests obey the rule,
  1,490 have no comment, and 26 have a comment above `deftest`. rewrite-clj found a form at
  each location that clj-kondo gave.
- 12 samples from four projects contained no incorrect findings. In `mcp-tasks`, some tests have the comment in
  a set-up macro, before the first `testing` form. These give a finding, as designed.
- `clj-kondo` gives each definition in a `.cljc` file one time for each language.
