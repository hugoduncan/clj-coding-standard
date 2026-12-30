# Task decisions

- Run the clj-kondo command, not the library, because it is the interface that a consumer
  uses. The version is the version that is installed.
- Put the functions that have a transducer arity in one directory, because they are one
  rule in the skill.
