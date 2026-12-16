---
id: jacoco-0-8-16
status: in_review
priority: low
kind: task
branch: task/jacoco-0-8-16
pr: https://github.com/markoniemi/interface-log/pull/11
---

Change `jacoco-maven-plugin` in `pom.xml` from 0.8.13 to 0.8.16. Verify with `mvn -q test`: it passes and `target/site/jacoco/index.html` is written. Source: [dependency update plan](../dependency-update-plan.md), step 2.

## AI review

* round 1, reviewers: `code-review` (medium). 0 findings. Nothing fixed, nothing left out of scope.

## Check loop

* Checks on PR 11 at `in_review`: `build` (GitHub Actions) pass, `markoniemi.interface-log` (Azure) pass. No fix round spent.

## How to review

1. `git diff origin/master...task/jacoco-0-8-16` shows one change: `pom.xml`, `jacoco-maven-plugin` `<version>0.8.13</version>` → `<version>0.8.16</version>`. Ran.
2. `mvn -q test` on the branch: exit 0, `InterfaceLogAspectTest` 16 tests, 0 failures, 0 errors. Ran. Removed `target/` first so the report is fresh.
3. `target/site/jacoco/index.html` exists after the run. Ran.
4. Checks on PR 11: both pass. Read with `gh pr checks`.
