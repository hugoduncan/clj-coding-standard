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
| Dependency commands, REPL workflow, parenthesis repair, error reports, quick reference, editors | Question 2 |
| Protocols and multimethods, pure functions, exceptional conditions | Question 3 |
| Test names from requirements, comments on domain rules, architectural decisions in namespace docs | Question 3 |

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

## Questions for the project owner

1. **Where do the removed rules go?**
   - Delete them (recommended). The skill stays simple, and Git keeps the text.
     Agents no longer get this advice.
   - Move them to a separate design skill. Agents can still get the advice, but this
     adds a second product to maintain, and no requirement asks for it.
2. **Do the workflow and tool instructions stay?** They are not design rules, but they
   are also not language-level rules.
   - Remove them (recommended). R1 permits only language-level rules, and the
     instructions assume tools that an adopting project might not have.
   - Keep them. The skill stays a single guide, but R1 must then permit them.
3. **What happens to rules that only partly pass the test?**
   - Keep only the part that a reader can judge from the code (recommended). For
     example, keep "no `-test` suffix" and remove "use terms from the requirements".
   - Remove these rules completely. The limit is clearer, but useful language-level
     guidance is lost.
