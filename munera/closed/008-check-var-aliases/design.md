# Design

The check is a clj-kondo hook on `clojure.core/def`, with the linter name
`:clj-standards/var-alias`. It resolves the value with the hook API, which gives nothing for
a local or an unknown symbol.

The hook API also resolves classes and static members, and does not always distinguish them
from vars. The hook uses the Java convention for names: it ignores an unqualified symbol
that starts with a capital letter, and a member of something whose last part starts with a
capital letter. The cost is that it misses an alias of a referred protocol.

The message gives the forwarding function first, and direct use second, because direct use
is the correct fix for a var that does not hold a function.
