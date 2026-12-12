---
id: fix-commit-rule
status: done
priority: high
kind: task
branch: task/fix-commit-rule
---

`.claude/CLAUDE.md` says "Do not commit unless explicitly asked", which contradicts the task protocol and the factory. Reword to "Commit only as the task protocol says". From audit.md, Findings.

## AI review

pass: reviewer `review` = the factory's own diff review (option 4; no `code-review` run). Findings: 0. Diff `master...task/fix-commit-rule` changes one line in `.claude/CLAUDE.md`, "Do not commit" → "Commit only as the task protocol says". The other matches for the old wording are task descriptions and audit notes, not instructions. Not run: `mvn test`, since the change is documentation only.

## Status

Implementation committed on `task/fix-commit-rule` (`809e242`). No request yet: pushing the branch publishes the `master` commits under it, which are still unpushed, so the push is waiting on a human.
