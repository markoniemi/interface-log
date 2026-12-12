---
id: aspectj-1-9-25-1
status: in_progress
priority: medium
kind: task
branch: task/aspectj-1-9-25-1
---

Change `aspectjrt` and `aspectjweaver` in the `aspectj` profile of `pom.xml` from 1.9.20.1 to 1.9.25.1, together. Verify with both `mvn -q test` and `mvn -q -Paspectj test`; both must pass. Source: [dependency update plan](../dependency-update-plan.md), step 3.

## Blocked

pass 2026-12-12: stopped at a failing local build, status left at `in_progress`.

* Bump committed on `task/aspectj-1-9-25-1` (`41335e4`): `aspectjrt` and `aspectjweaver` 1.9.20.1 → 1.9.25.1 in the `aspectj` profile.
* `mvn -q test`: passes, 16 + 4 tests, 0 failures.
* `mvn -q -Paspectj test`: fails with `error unrecognized single argument: "-17"` from `aspectj-maven-plugin` 1.15.0 at `default-compile`. The unchanged pom (1.9.20.1) fails the same way, so the failure was already there and is not caused by this bump.
* Likely cause: `<complianceLevel>17</complianceLevel>` in the profile. The AspectJ compiler does not take it.
* This verification cannot pass until the profile is fixed. The fix is a separate change to the profile, which a human should scope, not this task. No backlog entry added: entering new work is a human's.
