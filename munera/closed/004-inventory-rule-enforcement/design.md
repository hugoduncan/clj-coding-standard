# Design

The inventory is a document in `ramora/`, because it stays useful after the task. It has
one table for each section of the skill, in the same order, so that a reader can compare
the two. Each rule has a status: checked, partial, none or review.

The task log holds the measurements and the tests of clj-kondo, because they are evidence
for one point in time.

The recommendation is in the task, not in a Systura decision. The project owner makes the
selection, and the task for the check then records it.
