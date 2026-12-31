💡 To check prose from source code with Vale, give it one Markdown file for each paragraph, and
run it one time on their directory. Vale is fast: 11,764 files took 0.3 seconds. Markdown in one
text, such as a block without an end, then cannot change how Vale reads the next text. The cost
is the time to write and delete the files, which was 1.4 seconds for `criterium`.

Vale does not count inline code in backticks as words, so a sentence with code can be longer than
the limit. Vale finds words in names such as `:via` and `foo/ensure`, so remove these findings.

Most false long sentences come from layout: lists of options, code examples and tables. Remove
the layout before Vale reads the text. See `src/clj_standards/source_lint/prose.clj` and
`src/clj_standards/source_lint/vale.clj` (Vale 3.33.1).
