---
name: clojure-coding-standards
description: Language-level coding standards for Clojure and babashka, including function formatting, language constructs, names, tests, comments and docstrings. Use whenever writing or reviewing Clojure or babashka code or tests.
lambda: "λlang∈{clj bb}. {fmt constructs names test docs} → standards"
license: MIT
metadata:
  version: "1.0.0"
  tags: ["babashka", "clojure", "coding-standards", "testing"]
  language: "clojure+babashka"
allowed-tools: bash read clojure_edit clojure_edit_replace_sexpr clojure_lsp
---

# Clojure Coding Standards

Language-level Clojure coding standards for maintainable, readable code.

## Core Formatting Rules

### Function Structure
- **Doc strings** always come **before** the argument vector. The exception is a method in
  `defprotocol`, which must have its docstring after its argument vectors
- **File size limit**: 800 lines maximum per file
- **Line length limit**: 90 characters maximum per line, unless the clj-kondo configuration
  of the project sets a different `:max-line-length`. A line with a URL can be longer
- **No lazy sequences** unless explicitly required. Use a transducer, an `eduction` or
  an eager function instead

```clojure
(defn process-data
  "Processes the input data according to business rules.
   Returns processed map with validation results."
  [data options]
  (-> data
      validate-input
      (transform-with options)
      add-metadata))
```

### Language Constructs

λf. ∀f(CljFn(f)→∀x(UsesArg(f,x)→(DeclaredParam(f,x)∧¬ImplicitDynVarInput(f,x))))

λ forward_decl(f). permitted(forward_decl(f)) ↔ mutually_recursive(f) ∧ (¬mutually_recursive(f) → ¬forward_decl(f))

Use vars directly from their defining namespace; do not def a local alias. If a namespace
must offer a function of another namespace, write a forwarding function:

```clojure
;; Not (def print-report analyze/print-report)
(defn print-report
  "Print `report` for a reader."
  [report]
  (analyze/print-report report))
```

Exception: a test can `def` a var quote, such as `(def words #'text/words)`, for example to
call a private function.

- Prefer pure functions.

- Prefer protocols to multimethods.

- Do not use exceptions for normal control flow.

- Do not use dynamic resolution, such as `requiring-resolve` or `resolve`, in place of an
  explicit dependency. Define vars with `def` or `defn`, not with `intern`.

λscope. ∀n1 ∈ local_names(scope). ∀n2 ∈ local_names(scope). n1 ≠ n2
∧ ∀s1 ∈ scopes. ∀s2 ∈ scopes. ∀n1 ∈ local_names(s1). ∀n2 ∈ local_names(s2). same_symbol(n1,n2) → unambiguous_across({s1 s2}, n1)

Do not give a local the name of another local that is in scope. The exception is a
refinement: the new value comes from the old value, and no later code uses the old value:

```clojure
(defn read-report
  "Read the report in `file`, or in the default file if `file` is nil."
  [file]
  (let [file (or file default-file)] ; Permitted: a refinement of file
    (slurp file)))
```

λpipeline. sequence ∘ composed_by(transducers)

Use `eduction` to build streaming pipelines.

Keep names unique - do not overload names, especially clojure.core names.

### Macros

Macros must lint correctly. If a macro binds symbols or has its own syntax, declare
the syntax for clj-kondo. Use the first option that applies:

1. `:clj-kondo/lint-as`, if a known macro has the same syntax.
2. `:clj-kondo/macroexpand-hook true`, on the macro and on the helpers that it calls
   during expansion.
3. A hand-written hook.

```clojure
(defmacro with-counter
  "Evaluate `body` with `counter` bound to a new counter that has value `start`."
  {:clj-kondo/lint-as 'clojure.core/let}
  [[counter start] & body]
  `(let [~counter (atom ~start)] ~@body))
```

Do not ignore `:unresolved-symbol` to hide the problem, because that also hides real
errors.

### Simplicity
- Write each function so that a reader can understand it from its local source
- Keep computation and flow control in separate functions

### Consistency

Within a project:

- **Argument order**: Put the same arguments in the same order in each function
- **Data shapes**: Use the same shape for the same kind of data
- **Idioms**: Use the same idiom for the same operation
- **Names**: Use the same name for the same concept

## Testing Standards

### Test Organization
- **No docstrings** in `deftest` forms
- **Start each test** with intention comment
- **BDD-style testing forms** that read like specifications

### Test Structure Template
```clojure
(deftest add-research-messages-appends-and-sets-updated-at
  ;; Tests the add-research-messages function for proper message handling
  ;; and metadata updates
  (testing "add-research-messages"
    (testing "appends new research messages"
      (is (= expected-messages
             (get-in result [:messages]))))
    (testing "updates the :updated-at field"
      (is (inst? (get result :updated-at))))))
```

### Testing Best Practices
- **Filesystem fixtures**: Use test-resources in test-specific sub-directories
- **Informative assertions**: Write assertions that provide debugging info when they fail
- **Expected value first**: Write `(is (= expected actual))`
- **No use-fixtures**: Prefer `(with-xxx [args] ...)` macros for setup/teardown.
  Declare their syntax, as [Macros](#macros) specifies
- **Isolation**: Each test should be independent
- **Deterministic**: tests should be deterministic and repeatable. no sleeps.
- **Non-intrusive**: there should not be test specific code in production code
- **No source inspection**: do not test based on source forms

Prefer testing-without-mocks.

## Test Naming

Name tests by the behaviour they verify.

Use the form:

`<subject>[-<condition>]-<expected-property>`

- Include conditions when they distinguish the behaviour being verified.
- Express the expected observable behaviour, property or invariant.
- Avoid implementation details.
- Avoid generic suffixes such as `-test` and `-works`.
- Record requirement identifiers in test metadata, not in test names.

Examples:

- `append-returns-position`
- `reading-empty-log-returns-no-events`
- `concurrent-appends-preserve-position-uniqueness`

A test name should allow the verification intent to be understood without reading the test implementation.

## Comments & Documentation

Write docstrings, comments and test descriptions succinctly. Use Simplified Technical English.

- Use a maximum of 25 words in a sentence
- Do not use contractions or semicolons
- Use simple words: `use`, not `utilize`, and `before`, not `prior to`
- Put names and code in backticks

### Comment Hierarchy
- **Section separators**: Use `;;;` prefix (no decorative lines)
- **Function docs**: Public functions and protocol methods get docstrings. Document
  current state only.
- **Inline comments**: Focus on WHY, not WHAT
- **Namespace docs**: Each namespace gets a docstring

### Required Comments
- **Non-obvious algorithms**: Complex implementations
- **Edge cases**: Assumptions and limitations
- **TODOs/FIXMEs**: Known issues

### Never Comment
- Self-explanatory code
- Function names restated
- Stale information

### Docstring Format
```clojure
(defn complex-calculation
  "Calculate the adjusted risk score based on market volatility.

   Return a map with :score and :confidence-level keys.
   Throws ExceptionInfo if market-data is invalid."
  [market-data user-preferences]
  ;; Implementation here
  )
```

## Namespace Names
- Clear, descriptive namespace names
- Avoid deeply nested namespaces
- Use consistent prefixes for project namespaces
