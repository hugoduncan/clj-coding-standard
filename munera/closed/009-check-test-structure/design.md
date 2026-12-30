# Design

One hook on `deftest` and `deftest-` does the three checks of a test: the generic name, the
docstring and the `testing` form. Its namespace gets the name of the form that it examines,
`deftest`, because it no longer examines only the name.

Each check has its own linter name, so that a project can turn it off independently:
`:clj-standards/test-docstring` and `:clj-standards/missing-testing`.

The hook returns nothing, so the built-in linters continue to analyse the form. As a result,
clj-kondo also reports the docstring of a `deftest` form as an unused value. The alternative is to return the
form without the docstring. That hides the second finding, but makes the hook change the
code that other linters see.

A test needs only one described `testing` form. A rule for each assertion is stricter than
the skill.
