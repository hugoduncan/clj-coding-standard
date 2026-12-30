# Design

All the additions are settings in the shared configuration. New functions use the messages
and levels of the functions that are already there for the same rule, because the preferred
fix is the same. The exception is `intern`, which defines a var and does not look for one,
so its message suggests `def`.

`:equals-expected-position` is a built-in linter with its own message. The option
`:only-in-test-assertion` limits it to assertions.

The skill gets the rule of D10, and names `resolve` and `intern`, so that each check has a
written rule.

The example `requiring-resolve` becomes `dynamic-resolution`, because it covers the rule and
not only one function. The other functions extend the present examples.
