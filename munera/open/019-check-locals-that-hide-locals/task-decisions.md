# Task decisions

- Use the order of the `:id`s to find a local in the value of another local. The alternative
  is to read the binding forms with rewrite-clj, which is more code. It gave the same result
  for all the 878 candidates in eleven projects.
- Permit two findings for a name that occurs two times in the parameters of a function: one
  from `:shadowed-fn-param` and one from this check. To remove one, the check would need the
  configuration of the other linter.
