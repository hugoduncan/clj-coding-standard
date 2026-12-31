# Rule corpus

The `corpus/` directory contains examples of code that obeys or breaks the rules of the
standard. The tests lint each example with clj-kondo and the source checker, and compare
all findings with the expected findings. [D4](../systura/decisions/cljstd/decisions/D4-test-rules-with-a-corpus-of-examples.md)
gives the reasons for this design.

## Run the tests

Install [Babashka](https://babashka.org),
[clj-kondo](https://github.com/clj-kondo/clj-kondo) and [Vale](https://vale.sh). Then run this command from the root
of the repository:

```bash
bb test
```

The tests need clj-kondo 2026.05.25 or later. The messages and locations are correct for
2026.12.07, and for Vale 3.33.1. A different version can give different results.

## Layout

Each directory is a small project with the examples for one rule. The exception is
`babashka-files`, which shows that different types of check work in `.bb` files:

```text
corpus/thread-sleep/
  expected.edn
  src/thread_sleep/passing.clj
  test/thread_sleep/failing_test.clj
  test/thread_sleep/passing_test.clj
```

`expected.edn` maps each file to its findings, in order of location. A file without
findings must have an empty vector:

```clojure
{"src/thread_sleep/passing.clj" []
 "test/thread_sleep/failing_test.clj"
 [{:type :discouraged-java-method :level :error :row 10 :col 7
   :message "Wait for the result with a timeout instead of sleeping."}]
 "test/thread_sleep/passing_test.clj" []}
```

## Add a rule

1. Make a directory with the name of the rule.
2. Add an example that fails and an example that passes. Include each permitted
   exception. Put the example in `test/` if the rule applies only to tests.
3. Obey all the other rules of the standard in the examples.
4. Write the expected findings before you run the tests. If you write the message, give
   the preferred fix in one short sentence, as
   [D8](../systura/decisions/cljstd/decisions/D8-give-the-preferred-fix-in-each-message.md)
   specifies.
5. Add the rule to the configuration and run `bb test`. If the rule needs a hook, put the
   hook in `clj-kondo/clj-standards/clj_standards/hooks/`, and give its linter the
   name `:clj-standards/<directory name>`. A test uses this name to check the opt-out.
   If the rule is about comments, layout, a whole file or relations between forms, add it to
   `clj-standards.source-lint` instead. If the rule is about prose, add a Vale rule with the
   name of the linter to `resources/clj_standards/source_lint/vale/`, and add the linter to
   `clj-standards.source-lint.vale`.
   Also add its linter to `:redundant-ignore` in the configuration, so that clj-kondo
   permits hints for it.

A test fails if a rule in the configuration or the source checker has no failing example.
Another test fails if clj-kondo does not permit hints for a linter of the source checker.

## Test set-up

`bb test` runs each namespace in a file of `test/` with a name that ends in `_test.clj`.

The namespace `clj-standards.consumer-project` copies an example to a temporary project
and installs the configuration as [the README](../README.md) describes. Use
`with-consumer-project` and `lint` in new tests. Use `write-files!` to add files that only
one test needs, so that the test does not depend on the number of findings in an example.
`lint` runs clj-kondo two times, because
clj-kondo uses the syntax that macros declare only from the second run. It adds the
findings of the source checker. The option `:local-config` gives the
temporary project its own configuration.
