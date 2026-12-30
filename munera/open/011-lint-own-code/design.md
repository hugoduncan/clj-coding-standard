# Design

The repository becomes a consumer of its own standard. The file `.clj-kondo/config.edn` has
a `:config-paths` entry that points to the shared directory, so a change to the standard
applies immediately. An editor uses the same file.

The task `code-lint` uses the clj-kondo task of `bb-task-lib`, which ignores the
configuration in the home directory. A commit hook runs it on all the paths each time,
because a change to the configuration can cause a finding in a file that did not change.
CI runs the commit hooks, so the workflow does not change.

clj-kondo uses the syntax of `with-consumer-project` only after it writes the declaration
to a file. The repository contains that file, so that the first run in a new checkout is
correct. The cache is not in the repository.
