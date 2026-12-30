# Design

`source-lint` calls clj-kondo as a Babashka pod and not as a command. The pod is the same
program, but its result also contains the merged configuration. Thus the files in
`:config-paths` and the configuration of the user apply without more code.

Two new namespaces are pure:

- `clj-standards.source-lint.configuration` calculates the level of a finding from the
  merged configuration and the namespace that contains the finding.
- `clj-standards.source-lint.ignore-hint` finds the hints in a file and the range of each.

The configurations apply in this order, and the last level is the result: the defaults of
the checker, the project, the groups of the namespace, the namespace, and its metadata. An
`:ignore` at any place disables the check.

A hint applies from its own location to the end of the next form. Thus it includes the
comments between them, because a hint cannot be directly before a comment. The first
namespace of a file also includes the comments above it.

The function `findings` gets the option `:config-dir`, as clj-kondo has, in place of `:dir`.
The tests need it to examine a project in another directory.

The shared configuration excludes the linters of the checker from `:redundant-ignore`.
