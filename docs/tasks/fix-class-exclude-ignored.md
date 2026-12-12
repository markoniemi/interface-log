---
id: fix-class-exclude-ignored
status: in_review
priority: high
kind: task
branch: task/fix-class-exclude-ignored
pr: https://github.com/markoniemi/interface-log/pull/7
---

A class-level `exclude` is ignored when the method has its own `@InterfaceLog`. The cause is `InterfaceLog.exclude()` declared `default ""`, which is `{""}`, not an empty array, so `InterfaceLogMapper` always takes the method's value. Case: class `@InterfaceLog(exclude = "password")`, method plain `@InterfaceLog`: `password` is logged. Fix at the root: change the default to `String[] exclude() default {};`. No blank-string check in the mapper. Add a test for that case. Source: [audit findings](../audit-findings-2026-12-12.md), findings 2 and 7.

## Check loop

pass 2026-12-12: round 0, checks green (GitHub `build`, Azure `markoniemi.interface-log`). No fix round spent.

## Comments

- pass 2026-12-12, PR 7, inline on `InterfaceLog.java` ("why default is empty list and not empty string?"): acted. Replied on the host: `""` is the one-element array `{""}`, `{}` is the empty array, and the fix is that difference.

## How to review

1. Open https://github.com/markoniemi/interface-log/pull/7. The change is one line in `InterfaceLog.java` (`exclude() default {}`) plus a test.
2. Check that the new test `classExcludeAppliesWhenMethodAnnotated` covers class-level exclude with a method-level `@InterfaceLog`.
3. Approve or request changes on the request. Merging it is yours.

## AI review

pass 2026-12-12: reviewer `review` = the factory's own diff review (option 4; no `code-review` run). Findings: 0. Diff is 1 changed line in `InterfaceLog.java` (`exclude() default {}`), one test method, one test service method. Out of scope: none. The type stays `String[]`, so annotation users compile the same; only the default value changes. `mvn -q test`: 16 tests in `InterfaceLogAspectTest`, 0 failures. Checked: the new test fails on the old default (`default ""`) and passes on the fix.
