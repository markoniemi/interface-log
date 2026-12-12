---
id: fix-stale-boot-version
status: in_review
priority: high
kind: task
branch: task/fix-stale-boot-version
pr: https://github.com/markoniemi/interface-log/pull/2
---

`.claude/CLAUDE.md` and `interface-log-library/SKILL.md` say "Spring Boot 3.1 parent"; `pom.xml` is 3.5.6. Update both. From audit.md, Findings.

## AI review

pass: reviewer `review` = the factory's own diff review (option 4; no `code-review` run). Findings: 0. Diff `master...task/fix-stale-boot-version` changes two lines, both now say 3.5, matching `pom.xml`; no other `3.1` reference remains. Not run: `mvn test`, since the change is documentation only.

## Check loop

pass: round 0, checks green (GitHub `build`, Azure `markoniemi.interface-log`). No fix round spent.

## How to review

1. Open https://github.com/markoniemi/interface-log/pull/2. The diff is two lines in `.claude/CLAUDE.md` and `.claude/skills/interface-log-library/SKILL.md`.
2. Check each now reads "Spring Boot 3.5 parent", matching `pom.xml` (3.5.6).
3. Approve or request changes on the request. Merging it is yours.
