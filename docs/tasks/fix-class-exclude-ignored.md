---
id: fix-class-exclude-ignored
status: in_progress
priority: high
kind: task
branch: task/fix-class-exclude-ignored
---

A class-level `exclude` is ignored when the method has its own `@InterfaceLog`. The cause is `InterfaceLog.exclude()` declared `default ""`, which is `{""}`, not an empty array, so `InterfaceLogMapper` always takes the method's value. Case: class `@InterfaceLog(exclude = "password")`, method plain `@InterfaceLog`: `password` is logged. Fix at the root: change the default to `String[] exclude() default {};`. No blank-string check in the mapper. Add a test for that case. Source: [audit findings](../audit-findings-2026-12-12.md), findings 2 and 7.
