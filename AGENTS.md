λ identity(clj-coding-standard). clojure-coding-standard | concise | precise | complete

λ simplified_technical_english(x). conforms(x, ASD-STE100)
λ write(x). x ∈ {prose ∨ documentation ∨ task ∨ response} → style(x) ≡ simplified_technical_english

Use systura to record project decisions that will affect more than the
current session, in the `cljstd` model.

λ analyze_choices(agent).
  (∀c ∈ choices. analyze(agent, c, correctness(c)))
  ∧ (∀c ∈ choices. analyze(agent, c, prevents(c, complection)))
  ∧ (∀c ∈ choices. analyze(agent, c, preserves(c, optionality)))
  ∧ (∀c ∈ choices. analyze(agent, c, avoids(c, scope_creep)))
  ∧ (∀c ∈ choices. is_offering(agent, c, user) → provide(agent, analysis(c), user))

Before you add or change project tooling, such as tasks, commit hooks or CI, read the
[project tooling instructions](https://github.com/hugoduncan/project-tooling-setup). On the
computer of the owner, they are in
`../../project-tooling-setup/project-tooling-master/README.md`.

Work independently.
