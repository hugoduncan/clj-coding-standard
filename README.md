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
- The [clj-kondo configuration](clj-kondo/clj-standards/config.edn) checks the rules
  that the built-in linters can express. Hooks in the same directory check other rules.
- The [source checker](src/clj_standards/source_lint.clj), `source-lint`, checks the rules
  that clj-kondo cannot check, about comments, locals and the length of files. It uses Vale
  to check the prose in code.

Design choices and exceptions still need a reviewer.

## Status

Provisional. The rules, file locations and configuration can change without
notice. There are no releases. Custom checks exist for var aliases, the
docstrings of namespaces and protocol methods, and the names, docstrings, descriptions and
intention comments of tests. Other checks find decorated comments, long files, locals
that hide other locals, and prose that is not simple. More are planned.

## Installation

The three parts are independent, so install only those that you want. This repository is
private, so you need access to it. For the skill and the linter configuration, clone it and
run the commands from its root, with `PROJECT` set to the path of your project.

### Skill

Copy the directory to the location where your agent finds skills. For example, for Claude
Code:

```bash
mkdir -p "$PROJECT/.claude/skills"
cp -R skills/clojure-coding-standards "$PROJECT/.claude/skills/"
```

### Linter configuration

1. Install [clj-kondo](https://github.com/clj-kondo/clj-kondo).
2. Copy the directory:

   ```bash
   mkdir -p "$PROJECT/.clj-kondo"
   cp -R clj-kondo/clj-standards "$PROJECT/.clj-kondo/"
   ```

3. Add the path to `.clj-kondo/config.edn` in your project:

   ```clojure
   {:config-paths ["clj-standards"]}
   ```

### Source checker

1. Install [Babashka](https://babashka.org), Java, Git and clj-kondo. To check prose, also
   install [Vale](https://vale.sh).
2. Add the library and the task to `bb.edn` in your project. If the file exists, add the
   entries to its `:deps` and `:tasks` maps:

   ```clojure
   {:deps {io.github.hugoduncan/clj-coding-standard
           {:git/url "git@github.com:hugoduncan/clj-coding-standard.git"
            :git/sha "ad09957c662e9d4ca454f4869c73130f254d11be"}}
    :tasks
    {source-lint
     {:doc      "Check the comments, prose, locals and length of Clojure files"
      :requires ([clj-standards.source-lint :as source-lint])
      :task     (source-lint/run)}}}
   ```

3. Run `bb source-lint`. The first run downloads the library.

To check each commit with [pre-commit](https://pre-commit.com), add this hook to `repos` in
`.pre-commit-config.yaml`:

```yaml
- repo: local
  hooks:
    - id: source-lint
      name: source-lint
      entry: bb source-lint
      language: system
      pass_filenames: false
      always_run: true
```

### Update

For the skill and the linter configuration, pull this repository, delete the copied
directory in your project, and copy it again. For the source checker, replace `:git/sha`
with the latest commit:

```bash
git ls-remote git@github.com:hugoduncan/clj-coding-standard.git refs/heads/master
```

## Usage

Ask your agent to write or review Clojure code. The skill applies to both.

Run the linter on your source and test paths:

```bash
clj-kondo --lint src test
```

clj-kondo does not examine `.bb` files in directories. If your project has them, give
their paths before the directories. clj-kondo skips a file without a message if it comes
after its directory:

```bash
clj-kondo --lint $(git ls-files '*.bb') src test
```

Run the source checker. It examines `src` and `test`, including `.bb` files, or the paths
that you give:

```bash
bb source-lint
bb source-lint test/my_project/core_test.clj
```

It reports these problems:

- a test that does not have a comment between its name and its first form
- a comment that uses decoration, such as `;; -----` or `;;;;`, to separate sections
- a file with more than 800 lines, including comments and blank lines
- a local that hides another local, unless its value comes from the hidden local and no
  later code uses the hidden local, as in `(let [id (or id :samples)] ...)`
- a sentence of more than 25 words, a contraction such as `don't`, a semicolon, or a word such
  as `utilize` that has a simple alternative, in the prose of the code
- a file with a syntax error
- a path that does not exist, or a file that is not a `.clj`, `.cljc` or `.bb` file

To examine other paths by default, use the option `:default-paths` of `source-lint/run`.

The prose is the text in comments, docstrings, the descriptions in `testing` and the messages
in `is`. The checker does not examine code examples, indented text, tables or inline code in
backticks. If Vale is not on the `PATH`, the checker skips the prose and writes a warning,
which does not change the exit code. Thus also install Vale in CI. The checker uses only its
own Vale rules, not the Vale configuration of your project. These are the linters, and you can
turn off each one:

- `:clj-standards/long-sentence`
- `:clj-standards/contraction`
- `:clj-standards/semicolon`
- `:clj-standards/unapproved-word`

The skill tells authors to declare the syntax of macros for clj-kondo. The
`:clj-kondo/macroexpand-hook` declaration needs clj-kondo 2026.05.25 or later. Older
versions ignore it without a warning.

clj-kondo writes these declarations to files in `.clj-kondo/`, and uses them in other
files from the next run. Commit the generated files, but not `.clj-kondo/.cache`.
Otherwise, the first run in a new checkout can report false errors. The first run of the
source checker can also miss tests and locals that a macro of the project defines.

All the rules are on by default. A warning or an error gives a non-zero exit code, so
either can stop a commit or a CI job.

clj-kondo permits only one hook for each var. If your project has its own hook for
`clojure.core/def`, `clojure.core/defprotocol`, `clojure.core/ns` or `clojure.test/deftest`,
it replaces the hook of the standard without a warning. The hook for `deftest` does three
checks.

clj-kondo does not apply the hook for `deftest` to a macro that declares
`:clj-kondo/lint-as 'clojure.test/deftest`. To check the names, docstrings and descriptions
of such tests, register the hook for the macro:

```clojure
{:config-paths ["clj-standards"]
 :hooks {:analyze-call {my-project.macros/define-test
                        clj-standards.hooks.deftest/check-deftest}}}
```

To turn off a rule, override it in your project's `.clj-kondo/config.edn`. This also applies
to the rules of the source checker, which reads the same configuration. The rules about
sleeps, mocks and source inspection in tests are in the group `clj-standards-tests`:

```clojure
{:config-paths ["clj-standards"]
 :linters {:missing-docstring {:level :off}
           :clj-standards/generic-test-name {:level :off}
           :clj-standards/decorated-comment {:level :off}
           :discouraged-var {clojure.core/defmulti {:level :off}}}
 :config-in-ns
 {clj-standards-tests
  {:linters {:discouraged-var {clojure.core/with-redefs {:level :off}}}}}}
```

To change the maximum length of a line, which is 90 characters by default, set
`:max-line-length`:

```clojure
{:config-paths ["clj-standards"]
 :linters {:line-length {:max-line-length 100}}}
```

This limit applies to all the code of a project, because clj-kondo does not obey
`:config-in-ns` for `:line-length`. A line that contains a URL can be longer. An ignore
comment permits long lines in the next form, but not in a comment outside a form. For such a
comment, set `:exclude-pattern` to a regular expression that finds the line.

To permit one form, put an ignore comment before it and give the reason. For example, a
var alias is necessary to keep a function before other code replaces it:

```clojure
;; The test runner replaces `report`, so keep the original function.
#_{:clj-kondo/ignore [:clj-standards/var-alias]}
(def original-report
  "Original function to report test results."
  t/report)
```

For the source checker, a hint applies to the comments between the hint and the next form,
and to the comments in that form:

```clojure
;; This table shows the layout of a record.
#_{:clj-kondo/ignore [:clj-standards/decorated-comment]}
;; Field   Bytes
;; ------  -----
;; header  8
(def header-size
  "Number of bytes in a header."
  8)
```

A local that hides another local has its finding at the inner local, so put the hint before
a form that contains it:

```clojure
;; The key in the data has the same name as the parameter.
#_{:clj-kondo/ignore [:clj-standards/shadowed-local]}
(mapv (fn [{:keys [factor]}] (inc factor)) entries)
```

To permit one long file, put the hint before its first form, which is usually `ns`:

```clojure
;; A program generates this table, so do not split it.
#_{:clj-kondo/ignore [:clj-standards/long-file]}
(ns my-project.unicode-table
  "Properties of Unicode characters.")
```

To permit a group of long files, select them by name in `.clj-kondo/config.edn`:

```clojure
{:config-paths ["clj-standards"]
 :ns-groups [{:name long-files
              :filename-pattern "src/my_project/generated/.*"}]
 :config-in-ns
 {long-files {:linters {:clj-standards/long-file {:level :off}}}}}
```

If there is more than one hint before a form, only the first one applies, as in clj-kondo.
To permit more than one problem, give all the linters in one hint.

Give the name of the linter in the hint. The source checker also obeys `:ignore`,
`:config-in-ns`, `:ns-groups`, `:exclude-files`, and the metadata `:clj-kondo/config` and
`:clj-kondo/ignore` of a namespace. It does not obey `:config-in-call`, or hints for only one
language. It compares `:exclude-files` and `:filename-pattern` with the path of a file
without `./` at the start, but clj-kondo compares them with the path as you write it. Thus
do not use `^\\./` in these patterns. See the
[clj-kondo documentation](https://github.com/clj-kondo/clj-kondo/blob/master/doc/config.md).

## Development

Install the commit hooks with `bb install-hooks`. They check the links in documents, check
the format of our own code, lint it with the shared configuration and the source checker,
and run the tests. To run one check, use `bb link-lint`, `bb code-format`, `bb code-lint`,
`bb source-lint` or `bb test`.

To correct the format, use `bb code-format fix`. To find outdated dependencies, use
`bb outdated`. The [rule corpus](ramora/rule-corpus.md) document
tells you how to add an example for a rule.

GitHub Actions runs the same checks. See
[continuous integration](ramora/continuous-integration.md).

## AI usage

This project is developed with the help of AI coding agents.
