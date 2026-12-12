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

pass 2026-12-12 (second): the compiler part is fixed and committed (`cad9e27`); the profile tests still fail.

* Cause of `-17`: `aspectj-maven-plugin` 1.15.0 pins its compiler to `aspectjtools` 1.9.7, which accepts source levels only up to 16. Removing `complianceLevel` gives `source level should be in '1.1'...'1.8','9'...'16': 17`. Fix in the pom: `complianceLevel` 17 is back, and the plugin declares `aspectjtools` 1.9.25.1. Compilation now passes.
* `mvn -q test` still passes: 16 + 4 tests.
* `mvn -q -Paspectj test` now compiles, then 16 of 16 `InterfaceLogAspectTest` tests error. Two causes in `InterfaceLogAspect`, found by experiment (not committed):
  1. The `@within` pointcut also advises the static initializer of an annotated class. With `@Slf4j` on `ClassAnnotationService`, weaving moves the `static final log` initializer into a helper method, and the JVM rejects the assignment: `IllegalAccessError: Update to static final field ... log`.
  2. `joinPoint.proceed(joinPoint.getArgs())` fails under compile-time weaving: `ClassCastException: User cannot be cast to JoinPoint`. The aspect is not written for ajc weaving.
  Restricting the pointcut with `&& execution(* *(..))` removed the first error and exposed the second.
* Needs a human to scope: making the aspect compatible with ajc weaving is a code change, not a dependency bump. Options: drop the aspectj profile from the verification for this task, or open a separate task for the aspect change.
