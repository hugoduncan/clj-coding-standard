# Working state

Read this file first in each session. It records only the current state. Edit it in
place, and do not append history.

## Project

A coding standard for Clojure and Babashka, with tools to help enforce it. See the
[README](../README.md).

## Status

- The project is provisional and has no releases.
- The [coding skill](../skills/clojure-coding-standards/SKILL.md) and the
  [clj-kondo configuration](../clj-kondo/clj-standards.edn) exist.
- Custom checks are planned but do not exist. There is no Clojure source code and
  there are no tests.
- The coding skill does not satisfy requirement R1 at this time. It contains design
  and architecture rules, for example the rules to break dependency cycles.
- There are no tasks.

## Where to look

- Tasks: the [board](../munera/board.md).
- Documentation: the [index](../ramora/INDEX.md).
- Requirements and decisions: the `cljstd` model, in the
  [requirements index](../systura/decisions/requirements-index.tsv) and the
  [decisions index](../systura/decisions/decisions-index.tsv).
- Lessons: `mementum/memories/` and `mementum/knowledge/`. Both are empty.

## Commands

Run these commands from the repository root:

```bash
bb install-hooks   # install the commit hooks
bb pre-commit      # run the commit hooks on all tracked files
bb link-lint       # check the links in documents
```

After you change a Systura definition, repair the indexes and validate the model:

```bash
python3 .psi/skills/systura/scripts/systura.py decisions maintain reindex --apply
python3 .psi/skills/systura/scripts/systura.py decisions review validate
```

The entries in `.psi/skills/` are links to other local repositories. They work only
on a computer that has those repositories.
