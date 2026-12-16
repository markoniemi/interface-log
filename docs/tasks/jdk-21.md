---
id: jdk-21
status: plan_review
priority: medium
kind: task
branch: task/jdk-21
---

Raise the library's Java level from 17 to 21: `java.version` and the compiler `release` in `pom.xml`, and `jdkVersionOption` in `azure-pipelines.yml` from `1.17` to `21`. Both consumers already run Java 21, so this breaks none of them. Azure must change in the same task, or its check builds on 17 against a release-21 target and fails. Verify with `mvn -q test` on JDK 21 and both CI checks green. JDK 25 is out of scope. Source: [dependency update plan](../dependency-update-plan-2026-12-16.md), phase 2.

# Implementation Plan

## Context

Current state on `master`, checked 2026-12-16:

* `pom.xml` line 16: `<java.version>17</java.version>`.
* `pom.xml` line 53: `<release>17</release>` on the compiler plugin.
* `.github/workflows/maven-build.yaml`: already `actions/setup-java@v4` with `java-version: '21'`. No change needed.
* `azure-pipelines.yml` line 26: `versionSpec: '17'` on `JavaToolInstaller@0`.
* `azure-pipelines.yml` line 33: `jdkVersionOption: '1.17'`.

The Azure file has two places that say 17, not one. The dependency plan named only `jdkVersionOption`; both must change, or the Azure build keeps a 17 toolchain.

Consumers: `dynamic-form` root pom `java.version` 21; `spring-boot-react-template` root pom `java.version` 21. Neither is on 17, so a release-21 library loads in both.

## Steps

1. `pom.xml`: change line 16 `java.version` to `21`, and line 53 `release` to `21`.
2. `azure-pipelines.yml`: change line 26 `versionSpec` to `'21'`, and line 33 `jdkVersionOption` to `'1.21'` (the `1.x` form the task uses for JDK versions).
3. Run `mvn -q test` locally on JDK 21. Expect 16 tests, 0 failures, as on `master` now.
4. Check the Azure build on the branch. It must pass, and the job log must show JDK 21.
5. Update docs that name Java 17. `.claude/skills/interface-log-library/SKILL.md` line 16 says "Spring Boot 3.5 parent (dependency management), Java 17". Change it to 21.

Steps 1, 2 and 5 are one commit on the task branch, except the SKILL.md edit, which the protocol puts on the branch with the work.

## Verification

* `mvn -q test` on JDK 21: all tests pass.
* GitHub `build` check green.
* Azure `markoniemi.interface-log` check green, and the job log shows JDK 21 in use.

## Open questions

* Azure `JavaToolInstaller` with `javaHomeOption: 'JDKVersion'` and `jdkSourceOption: 'PreInstalled'` only works if the agent image has a JDK 21 installed. The plan assumes it does. If the Azure check fails with "no JDK found", the fix is on the agent side, and the task stops at `in_progress` with that recorded.
* `jdkVersionOption: '1.21'` is the format used for `1.17` today. Confirm against the image's JDK list when the Azure check runs.

### answers

1. ok
2. ok
