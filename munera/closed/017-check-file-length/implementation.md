# Implementation log

- clj-kondo 2026.12.07 has no linter for the length of a file. Its `:line-length` linter
  checks the width of a line.
- Before the check existed, `wc -l` found 50 or more long files in the projects of the owner.
  The longest has 3,657 lines.
- The finished check gives 52 findings in ten projects: 19 in `criterium`, 18 in `mcp-tasks`,
  6 in `scry`, 3 in each of `gordian` and `structdelta`, and 1 in each of `value-type`,
  `doxivra` and `nomenclator`. `metara` and `iknoda` have none.
- `wc -l` gives the same files. It counts one line fewer in a file without a newline at the
  end, and the check counts that line.
