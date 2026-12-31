# Working state

Read this file first in each session. It records only the current state. Edit it in
place, and do not append history.

## Project

A coding standard for Clojure and Babashka, with tools to help enforce it. See the
[README](../README.md).

## Status

- The project is provisional and has no releases.
- The [coding skill](../skills/clojure-coding-standards/SKILL.md) and the
  [clj-kondo configuration](../clj-kondo/clj-standards/config.edn) exist.
- The [source checker](../src/clj_standards/source_lint.clj), `source-lint`, checks the
  rules that clj-kondo cannot check. It is a Babashka library. It checks for intention
  comments in tests, for decorated comments, for files with more than 800 lines, for
  locals that hide other locals, and for prose that breaks four rules of Simplified Technical
  English. Vale checks the prose. Without Vale, the checker skips it with a warning. It obeys the configuration and the ignore hints of clj-kondo, which it uses as a Babashka pod. It reports input that
  it cannot check, and continues with the other files.
- Tests lint the examples in `corpus/` with both tools. See the
  [rule corpus](../ramora/rule-corpus.md) document.
- Custom checks exist for the docstrings of namespaces and protocol methods, var aliases,
  and the names, docstrings and descriptions of tests, as clj-kondo hooks. One hook does the three checks of `deftest`.
  The [rule enforcement](../ramora/rule-enforcement.md) inventory shows the check for each
  rule, and the rules that have none.
- The tests also examine `.bb` files. clj-kondo needs the paths of these files before the
  directories, or it skips them without a message.
- The GitHub repository is `hugoduncan/clj-coding-standard`. It is private.
- The [CI workflow](../ramora/continuous-integration.md) runs `bb pre-commit`. It passes
  on GitHub and locally with act.
- The coding skill contains only language-level rules, as requirement R1 specifies. The
  rule for macros is the one exception.
- The tests need clj-kondo 2026.05.25 or later, and Vale, on the `PATH`. CI installs both.
- This repository uses its own clj-kondo configuration, through `.clj-kondo/config.edn`.
- The tools follow the project tooling instructions. See [AGENTS.md](../AGENTS.md).
- `cljdev` runs the tests in a Babashka REPL. Its settings are in
  [cljdev.edn](../cljdev.edn). Keep `deps.edn`, because projects that install the source
  checker need it.
- There are no open tasks.

## Where to look

- Tasks: the [board](../munera/board.md).
- Documentation: the [index](../ramora/INDEX.md).
- Proposals for future work: the [ideas](../ramora/ideas.md).
- Requirements and decisions: the `cljstd` model, in the
  [requirements index](../systura/decisions/requirements-index.tsv) and the
  [decisions index](../systura/decisions/decisions-index.tsv).
- Lessons: `mementum/memories/`. There are no knowledge pages in `mementum/knowledge/`.

## Commands

Run these commands from the repository root:

```bash
bb install-hooks   # install the commit hooks
bb pre-commit      # run the commit hooks on all tracked files
bb act push -l     # list the CI jobs
bb link-lint       # check the links in documents
bb code-lint       # lint our own code with the shared configuration
bb source-lint     # check our own code with the source checker
bb cljdev check    # reload changes and run the related tests in a REPL
bb cljdev test     # run all the tests in the same REPL
bb cljdev test-gaps clj-standards.source-lint # list public functions without a direct test
bb code-format fix # correct the format of our own code
bb outdated        # report outdated dependencies
bb test            # test both tools on the corpus
```

After you change a Systura definition, repair the indexes and validate the model:

```bash
python3 .psi/skills/systura/scripts/systura.py decisions maintain reindex --apply
python3 .psi/skills/systura/scripts/systura.py decisions review validate
```

The entries in `.psi/skills/` are links to other local repositories. They work only
on a computer that has those repositories.
