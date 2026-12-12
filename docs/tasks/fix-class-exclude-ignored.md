---
id: fix-class-exclude-ignored
status: in_progress
priority: high
kind: task
branch: task/fix-class-exclude-ignored
pr: https://github.com/markoniemi/interface-log/pull/7
---

A class-level `exclude` is ignored when the method has its own `@InterfaceLog`. The cause is `InterfaceLog.exclude()` declared `default ""`, which is `{""}`, not an empty array, so `InterfaceLogMapper` always takes the method's value. Case: class `@InterfaceLog(exclude = "password")`, method plain `@InterfaceLog`: `password` is logged. Fix at the root: change the default to `String[] exclude() default {};`. No blank-string check in the mapper. Add a test for that case. Source: [audit findings](../audit-findings-2026-12-12.md), findings 2 and 7.

## AI review

pass 2026-12-12: reviewer `review` = the factory's own diff review (option 4; no `code-review` run). Findings: 0. Diff is 1 changed line in `InterfaceLog.java` (`exclude() default {}`), one test method, one test service method. Out of scope: none. The type stays `String[]`, so annotation users compile the same; only the default value changes. `mvn -q test`: 16 tests in `InterfaceLogAspectTest`, 0 failures. Checked: the new test fails on the old default (`default ""`) and passes on the fix.
