# Design

The tasks have the names that the instructions give: `code-format` and `outdated`.

`code-format` uses the default rules of cljfmt. It includes `corpus/`, because its examples
break the rules of the standard, but not the usual layout. The commit hook only checks, and
does not change files, so that the author sees each change.

`outdated` is not a commit hook. It needs the network, and a new release of a dependency
must not stop a commit.

The CI workflow installs cljfmt with the action that already installs clj-kondo.
