# Design

The check has two parts, each with its own namespace.

## Paragraphs

`prose` finds the prose of a file, as paragraphs. Each line of a paragraph keeps its row and
column in the source. The sources are:

- Comments. Lines that follow each other, with the same column and the same number of
  semicolons, are one comment.
- Docstrings. The analysis of clj-kondo gives the text of the docstring of each definition.
  The check finds the string with this text in the form of the definition. Thus it also finds
  docstrings in metadata, in protocol methods and in macros that declare their syntax.
- The first argument of `testing` and the second argument of `is`, if they are strings. The
  analysis gives the namespaces that use `clojure.test`, with their aliases.

The check drops layout, because it is not sentences: code examples, indented text, tables and
fenced blocks. An item of a list is a paragraph. The check also drops a licence at the start
of a file, because its author cannot change it.

## Vale

`vale` writes the paragraphs, a configuration and a style to a temporary directory. It
runs Vale one time for all the files, and changes each alert to a finding with the location in
the source. The style has one rule for each linter, with the same name:

- `:clj-standards/long-sentence`, for a sentence of more than 25 words
- `:clj-standards/contraction`, such as `don't`
- `:clj-standards/semicolon`
- `:clj-standards/unapproved-word`, for a short list of words with a simple alternative

Paragraphs use the Markdown format, so Vale ignores inline code.

## Control of the check

`source-lint` applies the levels and the hints to the alerts, as to the findings of other
checks. It gives Vale a paragraph only if one of the four linters is on at its location.
