# Task decisions

- Permit a method of a private protocol. Clojure makes the var of the method public, but the
  author shows that the protocol is internal. `:missing-docstring` also permits private
  items.
- Do not permit `:doc` in the metadata of a method as a docstring. Clojure replaces it with
  nil.
- Do not make an exception for `:no-doc` metadata, because `:missing-docstring` has none.
