# Implementation log

- A prototype examined this repository and ten projects of the owner. It found 878 candidates.
  In 61 of them, the inner local is in the value of the outer local, so it hides nothing.
- The other 817 are 676 refinements and 141 findings: 42 in `criterium`, 33 in `metara`,
  16 in `mcp-tasks`, 12 in `gordian`, 11 in `doxivra`, 8 in `nomenclator`, 6 in each of `scry`
  and `iknoda`, 5 in `value-type`, 2 in `structdelta`, and none in this repository.
- The finished check gives the same 141 findings, at the same locations.
- `source-lint` examines `criterium` and `metara`, with approximately 90,000 lines each, in 3 to
  4 seconds. Before this check, it took 2 seconds. Most of the difference is the additional
  analysis data. The checker now finds the real path of each file one time, and not for each
  item of the data.
- A macro with `:clj-kondo/macroexpand-hook` gives its names the location of the full call.
  Nested calls gave a false finding until the check compared the width of the location.
