---
id: document-stacktrace-rule
status: in_review
priority: low
kind: task
branch: task/document-stacktrace-rule
pr: https://github.com/markoniemi/interface-log/pull/5
---

`InterfaceLogMapper.stackTrace()` ORs class and method values, so a class-level `stackTrace = true` cannot be turned off per method. From audit.md, Findings.

## Decision

Human chose to keep the OR and document it. Documentation only: javadoc on `InterfaceLog.stackTrace`, and the stack trace row in `.claude/skills/interface-log-library/SKILL.md`. No code change.

## Check loop

pass 2026-12-12: round 0, checks green (GitHub `build`, Azure `markoniemi.interface-log`). No fix round spent.

## How to review

1. Open https://github.com/markoniemi/interface-log/pull/5. The change is javadoc in `InterfaceLog.java` and one row in `SKILL.md`. No code.
2. Check the two sentences against `InterfaceLogMapper.stackTrace()`, which returns `method || class`.
3. Approve or request changes on the request. Merging it is yours.

## AI review

pass: reviewer `review` = the factory's own diff review (option 4; no `code-review` run). Findings: 0. Diff is 7 lines of docs in `InterfaceLog.java` and `SKILL.md`. Both sentences match `InterfaceLogMapper.stackTrace()`, which returns `method || class`. Out of scope: none. `mvn -q test`: 14 tests in `InterfaceLogAspectTest`, 0 failures.
