# Design

The linter is `:clj-standards/decorated-comment`, with the level `:error`. It reports a
comment line at its first semicolon if one of these conditions is true:

- The line starts with four or more semicolons.
- The text starts or ends with a run of three or more equal decoration characters. Spaces
  separate the run from the other text.

The decoration characters are `-`, `=`, `*`, `~`, `_`, `+`, `#`, `;` and the horizontal
characters for boxes. A run of `#` at the start is a Markdown heading if text follows it.
Table rows and code fences have other characters, so they do not agree with the conditions.

There is one message for all cases, because the correction is the same: a `;;;` heading
without decoration.

The checker must now examine files without tests. It makes its own list of source files,
and does not use the analysis data for this, because a file without definitions is not in
that data. It parses each file one time, and gives the result to both checks.
