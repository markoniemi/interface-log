---
id: jdk-21
status: in_review
priority: medium
kind: task
branch: task/jdk-21
pr: https://github.com/markoniemi/interface-log/pull/12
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

## AI review

* round 1, reviewers: `code-review` (medium). 3 findings.
  * fixed in `4f4ae98`: `.claude/CLAUDE.md` architecture line still said "Java 17". Now "Java 21".
  * left for the gate, important: the release-21 jar will not load on a consumer still on JDK 17 (`UnsupportedClassVersionError` at class load). The reviewer could not verify the consumers' runtime JDK from the diff. The consumer checkouts' root poms say 21, which is what the plan relied on. Before the artifact is released to repsy, confirm the `dynamic-form` and `spring-boot-react-template` backends actually run on JDK 21, and note the minimum Java version in the release notes.
  * left for the gate, nit: the first Azure run after merge is the real test of `versionSpec: '21'` with `jdkSourceOption: 'PreInstalled'`. If the agent image lacks JDK 21, the job fails before Maven runs. This is the open question above.
* round 2: not run. The only fix was one doc line.
* `mvn -q test` on JDK 21 (`java.version` and `release` 21): 16 tests, 0 failures, 0 errors. Compiled class files are major version 65.

## Check loop

* Checks on PR 12 at `in_review`: `build` (GitHub Actions) pass, `markoniemi.interface-log` (Azure) pass. No fix round spent.

## How to review

1. `git diff master...task/jdk-21 --stat` shows four files: `pom.xml` (`java.version` and `release` 17 → 21), `azure-pipelines.yml` (`versionSpec` `'17'` → `'21'`, `jdkVersionOption` `'1.17'` → `'1.21'`), `.claude/skills/interface-log-library/SKILL.md` (Java 17 → 21), `.claude/CLAUDE.md` (Java 17 → 21). Ran.
2. `mvn -q test` on JDK 21 on the branch: exit 0, 16 tests, 0 failures. Ran.
3. `javap -v` on `InterfaceLogAspect.class` reports major version 65 (Java 21). Ran.
4. Both checks on PR 12 pass. Read with `gh pr checks`.
5. Read before merging: a consumer still on JDK 17 will not load this release. See `## AI review`. This is the one decision for you.
