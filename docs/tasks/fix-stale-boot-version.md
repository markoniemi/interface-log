---
id: fix-stale-boot-version
status: in_progress
priority: high
kind: task
branch: task/fix-stale-boot-version
---

`.claude/CLAUDE.md` and `interface-log-library/SKILL.md` say "Spring Boot 3.1 parent"; `pom.xml` is 3.5.6. Update both. From audit.md, Findings.

## AI review

pass: reviewer `review` = the factory's own diff review (option 4; no `code-review` run). Findings: 0. Diff `master...task/fix-stale-boot-version` changes two lines, both now say 3.5, matching `pom.xml`; no other `3.1` reference remains. Not run: `mvn test`, since the change is documentation only.

## Status

Implementation committed on `task/fix-stale-boot-version` (`a3d3bd0`). No request opened yet: pushing the branch would publish the 10 unpushed commits on `master` with it, so the push is waiting on a human.
