# Task decisions

- Do not add `bb-task-lib` as a dependency of the checker. The only useful function is
  small, and a project can select a different version of the library.
- Do not support ignore comments. The correction is always possible: write the comment.
- Do not check ClojureScript files. The standard covers Clojure and Babashka.
