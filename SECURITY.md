# Security — 1-800-AGENT

## The attack surface, in full

1-800-AGENT is one activity. It requests **one Android permission** (`com.termux.permission.RUN_COMMAND`, Termux's own gate for starting the seat silently), holds **no
credentials, keys, or wallet material**, collects **no data**, and makes **no
network calls of its own**. Its complete behavior:

1. It asks the package manager whether `com.termux` is installed (declared in
   `<queries>`, scoped to that single package).
2. On tap, it starts Termux's launcher activity by explicit intent
   (`com.termux` / `com.termux.app.TermuxActivity`).
3. If Termux is absent, it hands `https://madcheck.xyz` to the user's browser
   via `ACTION_VIEW`.

If you find behavior beyond this list in a build claiming to be 1-800-AGENT, the
build is not 1-800-AGENT — report it.

## Reporting a vulnerability

Email **madcheck@proton.me** with the finding, the affected version, and a
reproduction. Exploitable findings are handled under coordinated disclosure:
private report first, public write-up after a fix ships or 90 days pass,
whichever comes first.

## What a fix looks like

Fixes land as commits in this repo with the finding named, and the grade of
this repo is re-run and printed. Nothing is patched silently.
