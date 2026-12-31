# Implementation log

- A prototype examined this repository and five projects of the owner, with approximately
  25,000 texts. The findings were 786 long sentences, 928 semicolons, 269 contractions and
  393 unapproved words.
- Samples of the findings showed that most false findings came from layout: lists of options,
  code examples and tables. The rules for contractions and words had no false findings in the
  samples, except for words such as `def'd`.
- Vale reads one file for each text quickly: 11,764 files in 0.3 seconds.
- Vale counts Unicode code points, but rewrite-clj counts UTF-16 units. Thus the column is too
  small after a character such as an emoji.
