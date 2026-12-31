# Task decisions

- Run Vale one time for all the files. One run for each file is simpler, but it needs hundreds
  of processes in a large project.
- Give Vale a separate file for each paragraph. Markdown in one paragraph then cannot change
  how Vale reads the next one.
- Find `testing` and `is` with the aliases of `clojure.test`, not with the usages of vars. The
  transfer of the usages from the pod is slow.
- Write the style to a temporary directory, because Vale cannot read it from a JAR file.
- Do not check strings that code calculates, such as `(str "a " b)`, because their parts are
  not sentences.
