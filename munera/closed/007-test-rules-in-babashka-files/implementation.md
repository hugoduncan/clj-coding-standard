# Implementation log

- The new example failed before the change to `lint`.
- It also failed when `lint` gave the `.bb` paths after the directories. clj-kondo
  2026.12.07 skips a file that comes after its directory, without a message.
- The command that task 006 added to `README.md` had this error. The test of that command
  used a `.bb` file outside the directories, so it did not show the problem.
- The corrected command finds violations in `src`, `test` and the root directory. It also
  works in a project without `.bb` files.
