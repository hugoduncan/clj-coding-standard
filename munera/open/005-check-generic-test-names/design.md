# Design

The check is a clj-kondo hook on `clojure.test/deftest` and `clojure.test/deftest-`. The
hook examines only the name and returns nothing, so the built-in linters continue to
analyse the form. It ignores a name that is not a symbol, such as a name in a macro
template.

The finding has its own linter name, `:clj-standards/generic-test-name`. A project turns
it off in the same way as a built-in linter. The message gives the suffix and the
correction.

The shared configuration becomes a directory that has the same layout as the installed
directory. The project copies the full directory, so later hooks do not change the
installation again. The test set-up copies the same directory.
