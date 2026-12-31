# Continuous integration

The [CI workflow](../.github/workflows/ci.yml) runs on each push to `master`, which
includes a merge, and on each pull request. It runs `bb pre-commit`, so CI and the commit
hooks do the same checks.

To add a check, add it to `.pre-commit-config.yaml`. Change the workflow only if the check
needs a new tool.

## Tool versions

The workflow gives the version of each tool. If you change the clj-kondo version, also
run `bb test` with that version locally, because the expected findings can change.

If you change the version of lychee or Vale, also change its two checksums. Get them from the
`.sha256` files of the lychee release, or the checksums file of the Vale release. Also run
`bb test` with a new Vale version locally.

CI must have Vale. Without it, `source-lint` skips the check of prose, and the tests fail.

## Run the workflow locally

Install [act](https://github.com/nektos/act), and start Docker or Podman. Then run these
commands from the root of the repository:

```bash
bb act push -l          # list the jobs, without a container
bb act push -j checks   # run the job
```

`bb act` does not run jobs in a linked Git worktree. If you use a worktree, commit your
changes and run it in a temporary clone:

```bash
CLONE="$(mktemp -d)/ci"
git clone "$(git rev-parse --git-common-dir)" "$CLONE"
cd "$CLONE"
bb act push -j checks
```

The job runs with the architecture of your computer. To use the architecture of the
GitHub runners, add `--container-architecture linux/amd64`.
