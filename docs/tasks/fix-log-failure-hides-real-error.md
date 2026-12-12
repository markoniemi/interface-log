---
id: fix-log-failure-hides-real-error
status: in_review
priority: high
kind: task
branch: task/fix-log-failure-hides-real-error
pr: https://github.com/markoniemi/interface-log/pull/6
---

In `InterfaceLogAspect.adviceAround`, the `catch` on the failure path logs the call with no protection. If the log line cannot be built (a parameter's `toString` throws), that new error replaces the business exception the caller should see. Fix: put the failure-path logging in the same protected helper that `logSuccess` uses, and call that helper from both paths. Add a test: a method throws `IllegalArgumentException` and one of its parameters has a `toString` that throws; assert the caller gets `IllegalArgumentException`. Source: [audit findings](../audit-findings-2026-12-12.md), findings 1 and 6.

## Check loop

pass 2026-12-12: round 0, checks green (GitHub `build`, Azure `markoniemi.interface-log`). No fix round spent.

## How to review

1. Open https://github.com/markoniemi/interface-log/pull/6. The change is in `InterfaceLogAspect.java`: `logSuccess` and the failure path now both use `logSafely`.
2. Check that a logging failure on either path logs a WARN and leaves the business result or exception unchanged.
3. Approve or request changes on the request. Merging it is yours.

## AI review

pass 2026-12-12: reviewer `review` = the factory's own diff review (option 4; no `code-review` run). Findings: 0. Diff is 21 lines in `InterfaceLogAspect.java` and two test files: one helper `logSafely` used by both paths, the old `logSuccess` removed, one test method and one test service method. Out of scope: none. `mvn -q test`: 15 tests in `InterfaceLogAspectTest`, 0 failures. Not checked: that the new test fails on the old code.
