# Rule enforcement

This inventory shows how tools enforce each rule of the
[coding skill](../skills/clojure-coding-standards/SKILL.md). Requirement
[R2](../systura/decisions/cljstd/requirements/R2-make-rules-enforceable-by-tools.md)
asks for a check, or a reason, for each rule. Update the inventory when you
change a rule or a check.

| Status | Meaning |
| --- | --- |
| Checked | The shared configuration or `source-lint` finds the usual violations. |
| Partial | These tools, or a clj-kondo default, find some violations. |
| None | No check exists, but a tool can do one. |
| Review | A tool cannot decide. A reviewer must judge the meaning or the intent. |

## Tools for missing checks

Use the first tool that has the necessary information:

1. **Configuration:** built-in clj-kondo linters.
2. **Hook:** a clj-kondo hook, for a rule about one form. It resolves symbols, but it
   cannot see comments or read files.
3. **Analysis:** clj-kondo analysis data, for a rule about relations between forms.
4. **Source:** `source-lint`, for a rule about comments or layout. It reads the source with
   rewrite-clj.

A var can have only one hook. If a project has its own hook for the same var, that hook
replaces the shared hook without a warning.

## Function structure

| Rule | Status | Check, or reason |
| --- | --- | --- |
| Docstring before the arguments | Checked | `:misplaced-docstring` |
| 800 lines or fewer in a file | None | Use `file-lengths --fail-above 800` of `bb-task-lib` |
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
| Unambiguous local names | Partial | `:shadowed-fn-param`. Analysis can find other locals that hide a local |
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

## Tests

| Rule | Status | Check, or reason |
| --- | --- | --- |
| No docstring in `deftest` | Checked | `:clj-standards/test-docstring`, a hook on `deftest` |
| Start with an intention comment | Checked | `:clj-standards/missing-intention-comment`, in `source-lint`. Review the content |
| BDD-style forms | Partial | `:clj-standards/missing-testing`, a hook on `deftest`, requires `testing` with a description. Review the wording |
| Fixtures in `test-resources` | Review | A path can be calculated |
| Informative assertions | Partial | `:missing-test-assertion` and `:is-message-not-string`. A hook can find compound assertions |
| Expected value first | Partial | `:equals-expected-position` finds a constant in the second position |
| No `use-fixtures` | Checked | `:discouraged-var` |
| Independent tests | Review | Needs the behaviour at run time |
| Deterministic, without sleeps | Partial | `:discouraged-java-method` finds `Thread/sleep`, but not other sleeps |
| No test code in production code | Review | Needs the intent |
| No source inspection | Partial | `:discouraged-var` finds `source` and `source-fn` |
| Prefer testing without mocks | Partial | `:discouraged-var` finds `with-redefs`, `with-redefs-fn` and `alter-var-root` |

## Test names

| Rule | Status | Check, or reason |
| --- | --- | --- |
| No generic suffix | Checked | `:clj-standards/generic-test-name`, a hook on `deftest` |
| Name the behaviour, not the implementation | Review | Needs the meaning |
| Requirement identifiers in metadata | None | Hook: needs the identifier pattern of the project |

## Comments and documentation

| Rule | Status | Check, or reason |
| --- | --- | --- |
| Simplified Technical English | None | Source: extract the text for a prose linter such as Vale |
| `;;;` for sections, without decoration | Partial | `:clj-standards/decorated-comment`, in `source-lint`. It cannot find a heading with `;;`, but finds decoration |
| Docstring for each public function | Checked | `:missing-docstring` |
| Docstring for each namespace | Checked | `:clj-standards/missing-namespace-docstring`, a hook on `ns` |
| Docstring format | Partial | Three `:docstring-*` linters. Review the content |
| Comments give the reason, and only when necessary | Review | Needs the meaning |

## Namespace names

| Rule | Status | Check, or reason |
| --- | --- | --- |
| Clear and descriptive | Review | Needs the meaning |
| Not deeply nested | None | Hook: the skill does not give a limit |
| Consistent prefixes | None | Hook: needs the prefixes of the project |
