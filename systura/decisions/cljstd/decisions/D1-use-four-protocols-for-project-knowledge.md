# D1 Use Four Protocols for Project Knowledge

Revision: 1

## Subject

Where this repository keeps its state, lessons, documentation, tasks and decisions.

## Alternatives

- Keep project knowledge only in `README.md` and `AGENTS.md`.
- Use Mementum, Ramora, Munera and Systura Decisions, each for one type of
  knowledge.

The project owner selected the second alternative. The owner did not record other
alternatives.

## Chosen alternative

Use one protocol for each type of knowledge:

- Mementum, in `mementum/`: current project state, lessons and synthesis pages.
- Ramora, in `ramora/`: project documentation. The entry point is `ramora/INDEX.md`.
- Munera, in `munera/`: tasks and their order of work.
- Systura Decisions, in `systura/decisions/cljstd/`: requirements, decisions and
  qualities that affect more than one session.

Do not record the same fact in two stores. Link to the store that owns it.

## Rationale

Source: the project owner's instruction to initialise the four protocols, and
`AGENTS.md`, which requires Systura and the `cljstd` model for decisions. An agent
session starts without the context of earlier sessions, so the repository must hold
that context. The types of knowledge change at different rates. Separate stores let
an agent read only the type that it needs.

## Consequences

- Expected benefit: a new session can continue the work from the repository alone.
- Expected cost: agents must keep the state file, the documentation index, the task
  board and the Systura indexes current.
- Limit: a record in a store does not show that its content is correct or approved.
- Observed: none at this time.
