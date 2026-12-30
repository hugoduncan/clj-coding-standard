# D9 Use Forwarding Functions Instead of Var Aliases

Revision: 2

## Subject

How a namespace makes a function of another namespace available under its own name.

## Alternatives

- Write a forwarding function that calls the other function.
- Define an alias, such as `(def join str/join)` or `(def join #'str/join)`.
- Do not permit it. Each caller uses the defining namespace.

## Chosen alternative

A forwarding function. The rule "do not def a local alias" thus has no exception for a
namespace that offers the functions of other namespaces.

For a var that does not hold a function, use the var directly.

An alias of a var quote obeys the same rule, but a test can define one.

## Rationale

Source: the project owner, 2026-12-30, stated that a forwarding function is the preferred
solution. On the same date, the owner included var quotes in the rule and permitted them in
tests. The agent added the alternatives and these reasons:

- An alias of a value keeps the value from the time of loading. It does not follow a later
  redefinition, for example in a REPL. A var quote does follow it.
- An alias has no argument list or docstring of its own, so tools and readers cannot see
  how to call it.

## Consequences

- Expected benefit: the function has a clear signature and docstring in each namespace.
- Expected cost: a forwarding function repeats the argument list, and must change with it.
- Expected cost: a project with many aliases must write many functions, or opt out.
- Limit: a forwarding function cannot keep an original function before other code replaces
  it. That case needs an alias and an ignore comment with the reason.
- Limit: the check finds tests by path, in the directory `test`.
- Observed: without the exception for tests, the check gave 221 findings in eight projects.
  110 were var quotes in tests, most of them to call private functions. Two keep an
  original function.

## Relationships

- Addresses: [R2@1 — Make Rules Enforceable by Tools](../requirements/R2-make-rules-enforceable-by-tools.md)
- Related to: [D6 — Enforce Rules Strictly by Default](D6-enforce-rules-strictly-by-default.md)
