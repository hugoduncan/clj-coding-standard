# D17 Check Prose with Vale

Revision: 1

## Subject

The tool that checks the prose in comments, docstrings and tests, and the result if a computer
does not have this tool.

## Alternatives

For the tool:

- The source checker extracts the prose, and Vale checks it.
- The source checker does all the work, with regular expressions.
- Each project configures Vale for its own source files.

For a computer without Vale:

- Skip the check, and give a warning that does not change the exit code.
- Fail.

## Chosen alternative

The source checker extracts the prose, and gives it to Vale with a style of the standard. If
Vale is not on the `PATH`, the source checker skips the check and writes a warning to the
standard error stream.

If Vale is available but fails, the source checker also fails.

## Rationale

Source: the project owner, 2026-12-30, who asked for the check with Vale, and to skip it with a
warning if Vale is not available. The agent supplied this analysis:

- Correctness: Vale knows where a sentence ends and which Markdown is code. Regular
  expressions would do this badly. Vale does not find docstrings and test descriptions, but
  the source checker has the analysis of clj-kondo.
- Non-complection: the style has only rules, and the source checker controls the levels. Thus
  the opt-outs of D13 also apply to prose.
- Optionality: a project without Vale can use all the other checks.
- Scope: the source checker runs Vale. It does not install it.

## Consequences

- Expected benefit: a project adds no configuration for Vale.
- Expected cost: a result can be different on two computers, if only one has Vale. CI must
  have Vale to enforce the rules.
- Limit: the check ignores the Vale configuration of the project, so its vocabulary has no
  effect.
- Limit: the check does not examine Markdown files. A project can run Vale on them.

## Relationships

- Addresses: [R2@1 — Make Rules Enforceable by Tools](../requirements/R2-make-rules-enforceable-by-tools.md)
- Related to: [D13 — Control Source Checks with the clj-kondo Configuration](D13-control-source-checks-with-the-clj-kondo-configuration.md)
- Related to: [D14 — Put Checks That clj-kondo Cannot Do in the Source Checker](D14-put-checks-that-clj-kondo-cannot-do-in-the-source-checker.md)
