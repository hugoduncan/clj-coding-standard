# Implementation log

- In a new clone, `bb pre-commit` passed on the first and second runs, and changed no file.
- In the clone, `code-lint` rejected a warning in the tests, a warning in a hook and two
  errors in a test.
- clj-kondo writes the generated declaration without a newline at the end. The hook
  `end-of-file-fixer` ignores that directory, or the two tools would change the file on each
  run.
