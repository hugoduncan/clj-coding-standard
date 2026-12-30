# Clojure coding standard

A coding standard for Clojure and Babashka, with tools to help enforce it.
It covers language-level rules, not design or architecture.

## Problem

Coding agents do not apply project conventions consistently.
Written guidance is easy to miss, and reviewers spend time on problems that
a tool can find.

## Approach

- The [coding skill](skills/clojure-coding-standards/SKILL.md) tells a coding
  agent what to do. Developers can read it too.
- The [clj-kondo configuration](clj-kondo/clj-standards.edn) checks the rules
  that the built-in linters can express.

Design choices and exceptions still need a reviewer.

## Status

Provisional. The rules, file locations and configuration can change without
notice. There are no releases. Custom checks are planned but do not exist yet.

## Installation

Clone this repository. Run these commands from its root, with `PROJECT` set
to the path of your project.

**Skill:** copy the directory to the location where your agent finds skills.
For example, for Claude Code:

```bash
mkdir -p "$PROJECT/.claude/skills"
cp -R skills/clojure-coding-standards "$PROJECT/.claude/skills/"
```

**Linter configuration:** install
[clj-kondo](https://github.com/clj-kondo/clj-kondo), then copy the file:

```bash
mkdir -p "$PROJECT/.clj-kondo/clj-standards"
cp clj-kondo/clj-standards.edn "$PROJECT/.clj-kondo/clj-standards/config.edn"
```

Add the path to `.clj-kondo/config.edn` in your project:

```clojure
{:config-paths ["clj-standards"]}
```

## Usage

Ask your agent to write or review Clojure code. The skill applies to both.

Run the linter on your source and test paths:

```bash
clj-kondo --lint src test
```

The skill tells authors to declare the syntax of macros for clj-kondo. The
`:clj-kondo/macroexpand-hook` declaration needs clj-kondo 2026.05.25 or later. Older
versions ignore it without a warning.

clj-kondo writes these declarations to files in `.clj-kondo/`, and uses them in other
files from the next run. Commit the generated files, but not `.clj-kondo/.cache`.
Otherwise, the first run in a new checkout can report false errors.

All the rules are on by default. A warning or an error gives a non-zero exit code, so
either can stop a commit or a CI job.

To turn off a rule, override it in your project's `.clj-kondo/config.edn`. The rules that
apply only to tests are in the group `clj-standards-tests`:

```clojure
{:config-paths ["clj-standards"]
 :linters {:missing-docstring {:level :off}
           :discouraged-var {clojure.core/defmulti {:level :off}}}
 :config-in-ns
 {clj-standards-tests
  {:linters {:discouraged-var {clojure.core/with-redefs {:level :off}}}}}}
```

## Development

Install the commit hooks with `bb install-hooks`. They check the links in documents and
run the tests. To run only the tests, use `bb test`. The [rule corpus](ramora/rule-corpus.md) document
tells you how to add an example for a rule.

GitHub Actions runs the same checks. See
[continuous integration](ramora/continuous-integration.md).

## AI usage

This project is developed with the help of AI coding agents.
