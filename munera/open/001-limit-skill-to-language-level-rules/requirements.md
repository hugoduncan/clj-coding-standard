# Limit the skill to language-level rules

## Goal

The [coding skill](../../../skills/clojure-coding-standards/SKILL.md) satisfies
[R1](../../../systura/decisions/cljstd/requirements/R1-cover-only-language-level-standards.md):
it contains only rules that a reader can judge from the code and the semantics of
Clojure.

## Context

The skill was written before R1. The table applies the test in R1 to its content.

| Content of the skill | Result |
|---|---|
| Docstring position and format, file size limit, lazy sequences | Keep |
| Implicit input from dynamic vars, forward declarations, local alias of a var | Keep |
| Unique and unambiguous names, transducer pipelines, `educe` | Keep |
| Form of tests: no docstrings, intention comment, `testing` forms, no `use-fixtures` | Keep |
| `break_cycle`, `shared` and `fix_arch_cycle` | Remove |
| File structure: related functions, pure functions apart from side effects, group by domain | Remove |
| Dependency commands, REPL workflow, parenthesis repair, error reports, quick reference, editors | Remove |
| Protocols and multimethods, pure functions, exceptional conditions | Keep the part that passes the test |
| Test names from requirements, comments on domain rules, architectural decisions in namespace docs | Keep the part that passes the test |

The design step must classify each remaining rule that this table does not name.

## Constraints

- Do not change the meaning of a rule that stays.
- Do not add new rules or new tool checks.

## Acceptance criteria

- Each rule in the skill passes the test in R1.
- The description, tags and other metadata of the skill agree with its content.
- `README.md` agrees with the content of the skill.
- `mementum/state.md` does not report a conflict with R1.
- `bb pre-commit` passes.

## Answers from the project owner

1. Delete the removed rules. Do not move them to a separate skill.
2. Remove the workflow and tool instructions.
3. For a rule that only partly passes the test, keep the part that a reader can judge
   from the code.
