# Implementation log

- The CLI of clj-kondo does not write its configuration, but the pod returns it as `:config`.
- The analysis gives the metadata of a namespace, from both the attribute map and the name.
