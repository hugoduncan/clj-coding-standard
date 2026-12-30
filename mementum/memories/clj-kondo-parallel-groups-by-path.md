💡 clj-kondo `--parallel` gives each `:lint` path to one thread. All files that you name
individually share one thread. To use more threads, pass each source directory as a path,
with the deepest first. Also set `:var-usages false` if you do not read the usages,
because clj-kondo returns them by default and their transfer from the pod is slow.
