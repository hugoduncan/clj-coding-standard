# Design

`lint` in the test set-up gives clj-kondo the directories and the path of each `.bb` file in
them. It already finds these files, to make an entry for each one.

One example project, `babashka-files`, has one violation for each way that the
configuration finds a violation: a built-in linter, a hook, and a rule for the group of test
namespaces. All the other rules use one of these ways, so more examples give no new
information.
