# Enforcement of the code rules

This inventory shows the checks for the rules about functions, macros and names.
The [index](../rule-enforcement.md) gives the meaning of each status.

## Function structure

| Rule | Status | Check, or reason |
| --- | --- | --- |
| Docstring before the arguments | Checked | `:misplaced-docstring`. It does not examine `defmacro` |
| 800 lines or fewer in a file | Checked | `:clj-standards/long-file`, in `source-lint` |
| 90 characters or fewer in a line | Checked | `:line-length`. A project can change the limit |
| No lazy sequences | Partial | `:discouraged-var` finds `lazy-seq` and 17 functions. Configuration can add others, such as `for` and `concat` |

## Language constructs

| Rule | Status | Check, or reason |
| --- | --- | --- |
| No implicit input from dynamic vars | None | Analysis: find reads in functions, but not in `binding` targets |
| Forward declaration only for mutual recursion | Partial | `:redundant-declare` finds a late `declare`. Analysis can find the cycles |
| No local alias of a var | Checked | `:clj-standards/var-alias`, a hook on `def`. Tests can use var quotes |
| Prefer pure functions | Review | Effects can be necessary |
| Prefer protocols to multimethods | Checked | `:discouraged-var` |
| No exceptions for control flow | Review | Needs the intent |
| No dynamic resolution | Partial | `:discouraged-var` finds `requiring-resolve`, `resolve`, `ns-resolve`, `find-var` and `intern` |
| Unambiguous local names | Checked | `:clj-standards/shadowed-local`, in `source-lint`, and `:shadowed-fn-param`. They permit a refinement of a local |
| Compose pipelines from transducers | Partial | `:discouraged-var` finds 17 functions |
| Use `eduction` for streaming | Review | Needs the intent |
| Unique names | Partial | `:shadowed-var` and `:redefined-var`. A hook on `ns` can find excluded `clojure.core` names |

## Macros

| Rule | Status | Check, or reason |
| --- | --- | --- |
| Declare the syntax | Partial | `:unresolved-symbol` finds calls that bind undeclared symbols |
| Do not ignore `:unresolved-symbol` | None | Source: find the ignore forms |

## Simplicity and consistency

| Rule | Status | Check, or reason |
| --- | --- | --- |
| Understandable from local source | Review | Needs a reader |
| Computation separate from flow control | Review | Needs the intent |
| Consistent argument order, data shapes, idioms and names | Review | Needs the concepts of the project |

## Namespace names

| Rule | Status | Check, or reason |
| --- | --- | --- |
| Clear and descriptive | Review | Needs the meaning |
| Not deeply nested | None | Hook: the skill does not give a limit |
| Consistent prefixes | None | Hook: needs the prefixes of the project |
