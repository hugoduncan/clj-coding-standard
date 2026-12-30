# Implementation log

- Experiments with clj-kondo 2026.12.07 gave the limits that D15 records. The metadata of a
  namespace also has no effect on `:line-length`.
- The check found three long lines in our own code: two in `bb.edn`, and a message in the shared
  configuration.
