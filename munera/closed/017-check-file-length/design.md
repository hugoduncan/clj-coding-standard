# Design

The linter is `:clj-standards/long-file`, with the level `:error`. It is a check of
`source-lint`, in its own namespace. The limit is a constant, 800.

The finding is at the first form of the file, which is usually the `ns` form. Thus a hint
before that form permits the file, and a hint for a form later in the file does not. A file
without forms has the finding at its first line.

All the opt-outs of D13 then apply without more code:

- a hint before the first form, or the metadata of the namespace, for one file
- a group of namespaces with a `:filename-pattern`, for a group of files
- `:linters`, for all files
