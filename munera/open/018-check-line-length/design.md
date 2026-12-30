# Design

Set the built-in clj-kondo linter `:line-length` in the shared configuration, with the level
`:warning`, a maximum of 90 and the exception for URLs. clj-kondo merges the configuration of
a project into the shared one, so a project can give only the key that it changes.

The corpus example shows the limit. One more test shows that a project can change it.
