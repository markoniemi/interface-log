---
id: aspect-log-outside-try
status: in_progress
priority: medium
kind: task
branch: task/aspect-log-outside-try
---

`InterfaceLogAspect.adviceAround`: success-path logging runs inside the `try`, so a logging failure logs twice and loses the return value. Move it out and add a test. From audit.md, Findings.

## Status

Stopped before code. Checked the plan against the code:

- Moving success logging out of the `try` stops the second log, but a logging failure still propagates from the aspect, so the caller still does not get the return value.
- Keeping the return value means catching the logging failure. `.claude/CLAUDE.md` says never to swallow exceptions, so that is a design decision for a human.
- The double log only happens if the log call itself fails. A parameter whose `toString` throws fails before anything is logged, so it cannot reproduce the bug for a test.

Needs a human decision before implementation: on a logging failure on the success path, should the business call (a) fail with the logging exception as now, (b) return its value and log the logging failure, or (c) something else? Then revise this task.
