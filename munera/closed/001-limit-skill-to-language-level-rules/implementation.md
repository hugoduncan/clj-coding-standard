# Implementation log

## Edit the rules in the skill

- The rule "Avoid implementation details" lost its exception for details that a
  requirement specifies. A reader cannot judge that exception from the code. The rule
  is therefore stricter than before.
- Vale and clj-kondo did not check the edited examples. The review was by reading.
