---
id: aspect-log-outside-try
status: in_review
priority: medium
kind: task
branch: task/aspect-log-outside-try
pr: https://github.com/markoniemi/interface-log/pull/3
---

`InterfaceLogAspect.adviceAround`: success-path logging runs inside the `try`, so a logging failure logs twice and loses the return value. Move it out and add a test. From audit.md, Findings.

## Decision

Human chose (b): on a logging failure on the success path, return the business value and report the logging failure at WARN, as a deliberate exception to the no-swallow rule. Implemented on `task/aspect-log-outside-try` (`e1331d5`), cut from `origin/master`.

## AI review

pass: reviewer `review` = the factory's own diff review (option 4; no `code-review` run). Findings: 1 out of scope. The fix is correct: the success log now sits in `logSuccess`, which catches its own failure. Out of scope, unchanged: the failure branch in `adviceAround` still logs inside its `catch`, so a logging failure there replaces the business exception. Recorded here, not fixed. Tests: `mvn -q test` ran 14 tests in `InterfaceLogAspectTest`, 0 failures, including the new `loggingFailureKeepsReturnValue`. Not checked: that the new test fails on the old code.

## Check loop

pass: round 0, checks green (GitHub `build`, Azure `markoniemi.interface-log`). No fix round spent.

## How to review

1. Open https://github.com/markoniemi/interface-log/pull/3. The code change is in `InterfaceLogAspect.java`: success logging moved into `logSuccess`, which logs a failure at WARN and returns the business value.
2. Read the comment on `logSuccess`. It is the one deliberate exception to the no-swallow rule.
3. Check the out-of-scope note above. The failure branch still logs inside its `catch`, so a logging failure there can replace the business exception.
4. Approve or request changes on the request. Merging it is yours.

## Earlier stop (superseded)

Stopped before code. Checked the plan against the code:

- Moving success logging out of the `try` stops the second log, but a logging failure still propagates from the aspect, so the caller still does not get the return value.
- Keeping the return value means catching the logging failure. `.claude/CLAUDE.md` says never to swallow exceptions, so that is a design decision for a human.
- The double log only happens if the log call itself fails. A parameter whose `toString` throws fails before anything is logged, so it cannot reproduce the bug for a test.

Needs a human decision before implementation: on a logging failure on the success path, should the business call (a) fail with the logging exception as now, (b) return its value and log the logging failure, or (c) something else? Then revise this task.
