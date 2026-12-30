# Implementation log

- A trial hook in a temporary project found the methods without docstrings. It gave no
  finding for methods with two argument vectors, a return type hint, or
  `:extend-via-metadata true`.
- `value-type` (19), `metara` (7) and `iknoda` (4) have the most lines with `defprotocol`
  of the projects on the computer of the owner. Use them for the measurement.
- The finished check gives 21 findings in seven projects: 9 in `metara`, 8 in `value-type` and
  4 in `closed-record`. An examination of all of them found no incorrect findings.
- An independent count found three more methods in `value-type`. They are in quoted forms, so
  clj-kondo does not call the hook. This is correct, because the forms are data.
- The methods in `metara` have names that start with `-`. The check reports them, because
  `:missing-docstring` also reports functions with such names.
