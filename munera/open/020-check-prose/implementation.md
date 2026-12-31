# Implementation log

- A prototype examined this repository and five projects of the owner, with approximately
  25,000 texts. The findings were 786 long sentences, 928 semicolons, 269 contractions and
  393 unapproved words.
- Samples of the findings showed that most false findings came from layout: lists of options,
  code examples and tables. The rules for contractions and words had no false findings in the
  samples, except for words such as `def'd`.
- Vale reads one file for each text quickly: 11,764 files in 0.3 seconds.
- The finished check gives 1,802 findings for prose in the five other projects: 666 long
  sentences, 527 semicolons, 261 contractions and 348 unapproved words. In a random sample of
  84, one was false: a word in the title of a paper. The other checks gave the same findings
  as before in `criterium` and `metara`.
- `criterium`, with approximately 90,000 lines, now takes 4.3 seconds and not 2.2. Most of
  the difference is the writing and deletion of one small file for each paragraph.
- Vale does not count inline code as words. Thus a sentence with inline code can have more
  than 25 words without a finding.
- Vale finds words in names such as `foo/ensure`. The checker removes these findings.
- Vale counts Unicode code points, but rewrite-clj counts UTF-16 units. Thus the column is too
  small after a character such as an emoji.
