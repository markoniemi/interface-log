---
id: fix-log-failure-hides-real-error
status: in_progress
priority: high
kind: task
branch: task/fix-log-failure-hides-real-error
---

In `InterfaceLogAspect.adviceAround`, the `catch` on the failure path logs the call with no protection. If the log line cannot be built (a parameter's `toString` throws), that new error replaces the business exception the caller should see. Fix: put the failure-path logging in the same protected helper that `logSuccess` uses, and call that helper from both paths. Add a test: a method throws `IllegalArgumentException` and one of its parameters has a `toString` that throws; assert the caller gets `IllegalArgumentException`. Source: [audit findings](../audit-findings-2026-12-12.md), findings 1 and 6.
