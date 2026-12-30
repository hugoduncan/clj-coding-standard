# Task decisions

- Keep the dynamic resolution rule, because the linter configuration enforces it with
  `requiring-resolve`. Without the rule, the linter would report a problem that the
  skill does not explain.
- Rename the example test. Its `-test` suffix breaks a rule that stays in the skill.
- Do not change the version in the skill metadata. The project has no releases.
