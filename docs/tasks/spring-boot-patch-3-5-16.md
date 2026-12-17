---
id: spring-boot-patch-3-5-16
status: plan_review
priority: low
kind: task
branch: task/spring-boot-patch-3-5-16
---

Change `spring-boot-starter-parent` in `pom.xml` from 3.5.14 to 3.5.16, the last open-source 3.5 release, a patch bump on the same line. Verify with `mvn -q test`: all tests pass. Source: [dependency update plan](../dependency-update-plan-2026-12-16.md), phase 1 step 1.

# Implementation Plan

## Context

Current state on `master`, checked 2026-12-17:

* `pom.xml` line 8: `<version>3.5.14</version>` on `spring-boot-starter-parent`.
* Maven Central has `spring-boot-starter-parent` 3.5.16 (checked 2026-12-16 from `maven-metadata.xml`). 3.5.16 is the last open-source 3.5 release; 3.5 is out of open-source support since 2026-06-30.
* `java.version` is 21 on `master` after PR 12. The Boot patch does not touch the Java level.
* The consumer `spring-boot-react-template` runs Boot 3.5.6, so this bump does not change what it sees.

## Steps

1. `pom.xml` line 8: change `3.5.14` to `3.5.16`. One line.
2. Run `mvn -q test` on JDK 21. Expect 16 tests, 0 failures, 0 errors, as on `master` now.
3. Commit on the task branch, one commit.
4. Update docs that name the Boot version. Search the repo for `3.5.14`. The dependency plan and task files are history and stay as written.

## Verification

* `mvn -q test` on JDK 21: all tests pass.
* GitHub `build` check green.
* Azure `markoniemi.interface-log` check green.

## Open questions

* None for the plan. Dependency-managed libraries (Lombok, commons-lang3, the surefire and compiler plugins) are not overridden. The Boot parent decides them, as the dependency plan says.
