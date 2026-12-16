---
id: aspectj-1-9-25-1
status: in_review
priority: medium
kind: task
branch: task/aspectj-1-9-25-1
pr: https://github.com/markoniemi/interface-log/pull/9
---

Change `aspectjrt` and `aspectjweaver` in the `aspectj` profile of `pom.xml` from 1.9.20.1 to 1.9.25.1, together. Verify with both `mvn -q test` and `mvn -q -Paspectj test`; both must pass. Source: [dependency update plan](../dependency-update-plan.md), step 3.

Scope changed on 2026-12-16: the human decided to drop the `aspectj` profile instead (its consumers do not use compile-time weaving). The branch now removes the profile, so the 1.9.25.1 bump no longer exists in the tree. See `## How to review`.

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

pass 2026-12-16: human chose to drop the profile. Checked consumers (`dynamic-form`, `spring-boot-react-template`): no AspectJ, no `-Paspectj`, both use interface-log as a plain Spring AOP dependency. Profile removed on the branch (`cfd94d3`); `.claude/skills/interface-log-library/SKILL.md` no longer mentions the profile (`774171e`).

## AI review

* round 1, reviewers: `code-review` (medium). 1 finding, 0 fixed, 1 left out of scope for the gate.
  * nit, `pom.xml`: anyone still running `mvn -Paspectj test` gets an unknown-profile warning from Maven and a green build that does no compile-time weaving. Nothing in this repo or its CI invokes the profile. Left for the human: mention the removal in the release notes, or confirm consumers run nothing with `-Paspectj`.
  * The reviewer also confirmed `org.aspectj.lang` still resolves through `aspectjweaver`, which `spring-boot-starter-aop` brings in transitively, so the default build is unaffected.

## How to review

1. `git diff master...task/aspectj-1-9-25-1 --stat` shows two changes: `pom.xml` (the `<profiles>` block removed, 73 lines) and `.claude/skills/interface-log-library/SKILL.md` (two lines about the profile removed). Ran; output as described.
2. `mvn -q test` on the branch: 16 + 4 tests, 0 failures, 0 errors. Ran.
3. `mvn -q -Paspectj test`: the profile no longer exists, so Maven warns that the profile cannot be activated and the build runs without weaving. Not run as a verification; this is expected, not a pass.
4. Remote checks on PR 9 at push: GitHub Actions `build` pass, Azure `markoniemi.interface-log` pass. Ran `gh pr checks`.
5. Decide whether the PR matches the task: the title and this task name still say "aspectj 1.9.25.1", but the tree now only removes the profile. Rename or cancel accordingly. The dependency bump itself is not in the diff.
