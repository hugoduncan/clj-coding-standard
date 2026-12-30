# D3 Adopt Local Code-Shaper Rules

Revision: 1

## Subject

The criteria of the `code-shaper` skill that become rules of the coding standard.

## Alternatives

- Adopt all the criteria.
- Adopt only the criteria that pass the test in R1 and add to the current rules.
- Adopt none, and refer to the `code-shaper` skill.

## Chosen alternative

Adopt only the criteria that pass the test in R1 and add to the current rules:

- Local comprehension.
- Separate functions for computation and flow control.
- Consistent argument order, data shapes, idioms and names.

Do not adopt these criteria:

| Criterion | Reason |
|---|---|
| Single responsibility, orthogonality, policy apart from mechanism | They need knowledge of the intended structure |
| Invariants enforced through formalisms | It is a design method |
| Isolate mutable state | It needs knowledge of the intended structure |
| Minimise state | "Prefer pure functions" already covers the part that the code shows |
| Consistent formatting | The standard does not specify a format or a formatter |
| Application procedure | It is a workflow |

## Rationale

Source: the project owner asked on 2026-12-30 to adopt anything relevant from the
`code-shaper` skill. The agent made the selection with the test in R1. The first
alternative does not satisfy R1. The third makes the standard depend on a skill that
is not in this repository.

## Consequences

- Expected benefit: the standard covers simplicity and consistency between functions.
- Expected cost: most of these rules need a reviewer, as the table shows.
- Observed: none at this time.

| Rule | Possible tool check |
|---|---|
| Argument order | Compare parameter names between functions with clj-kondo analysis data |
| Idioms | clj-kondo can report specific discouraged forms, but not general inconsistency |
| Local comprehension | None for the full rule. Checks for dynamic vars and shadowed names cover parts |
| Computation and flow control | None: the difference has no precise definition in code |
| Data shapes and names | None: a tool cannot decide that two items are the same concept |

## Relationships

- Addresses: [R1@2 — Cover Only Language-Level Standards](../requirements/R1-cover-only-language-level-standards.md)
- Related to: [R2 — Make Rules Enforceable by Tools](../requirements/R2-make-rules-enforceable-by-tools.md)
