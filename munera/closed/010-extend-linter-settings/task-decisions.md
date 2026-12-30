# Task decisions

- The level of `:equals-expected-position` is `:warning`, because the order is a convention
  and does not change the result of a test.
- Do not report `partition-all` with a step. It has no transducer arity, so the message would
  give a fix that does not exist.
