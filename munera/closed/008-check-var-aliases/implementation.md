# Implementation log

- The new example failed before the hook existed, and passed with the hook.
- Findings in the eight projects of task 004: 221. The first version gave 115, because it
  did not examine var quotes.

| Value | Findings |
| --- | --- |
| Var quote, in tests | 110 |
| Var of another namespace | 106 |
| Unqualified name | 5 |

- No finding was for a class, a static member, a local or a computed value.
- The criterion for real projects is not fully satisfied. Two findings, `base-report` in
  `scry` and `original-hash` in `value-type`, keep a function before other code replaces it.
  A forwarding function would call itself there. The hook cannot know the intent, so
  `README.md` and the example show an ignore comment.
- The hook API does not show that a var is dynamic. The hook uses the earmuffs, so it
  reports a dynamic var without them, such as `clojure.test/report`.
- `class-name?` misses an alias of a referred protocol, as the design accepts.
