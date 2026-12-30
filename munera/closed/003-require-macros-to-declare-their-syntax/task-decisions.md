# Task decisions

- Do not set `:min-clj-kondo-version` in the shared configuration. A project without
  macros that need the second marker can use an older version.
