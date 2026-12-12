---
id: document-stacktrace-rule
status: in_progress
priority: low
kind: task
branch: task/document-stacktrace-rule
---

`InterfaceLogMapper.stackTrace()` ORs class and method values, so a class-level `stackTrace = true` cannot be turned off per method. From audit.md, Findings.

## Decision

Human chose to keep the OR and document it. Documentation only: javadoc on `InterfaceLog.stackTrace`, and the stack trace row in `.claude/skills/interface-log-library/SKILL.md`. No code change.
