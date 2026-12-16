---
id: spring-boot-patch-3-5-14
status: in_review
priority: low
kind: task
branch: task/spring-boot-patch-3-5-14
pr: https://github.com/markoniemi/interface-log/pull/10
---

Change `spring-boot-starter-parent` in `pom.xml` from 3.5.6 to 3.5.14, a patch bump on the same line. Verify with `mvn -q test`: `InterfaceLogAspectTest` runs 14 tests, 0 failures. Source: [dependency update plan](../dependency-update-plan.md), step 1.

Note on the verification count: `InterfaceLogAspectTest` now runs 16 tests, not 14. The count in this description predates the aspectj change; the run is green (16 + 4 tests, 0 failures).

## AI review

* round 1, reviewers: `code-review` (medium). 1 finding, 0 fixed, 1 left out of scope for the gate.
  * nit, `pom.xml`: the parent bump moves the managed Spring, Log4j2 and Lombok versions for every consumer that inherits them. CLAUDE.md asks to check consumers. Left for the human: confirm `dynamic-form` and `spring-boot-react-template` build against the new snapshot before merging.

## Check loop

* `build` (GitHub Actions) failed once on PR 10 with `Non-resolvable parent POM ... spring-boot-starter-parent:pom:3.5.14: Could not transfer artifact`. Maven Central serves that POM (HTTP 200 checked from the factory machine), so it was a transient download failure in CI. Re-ran the failed job, no code change, no round spent. Second run passed.
* Checks at `in_review`: `build` pass, `markoniemi.interface-log` (Azure) pass.

## How to review

1. `git diff master...task/spring-boot-patch-3-5-14` shows one change: `pom.xml` line 8, `<version>3.5.6</version>` → `<version>3.5.14</version>`. Ran.
2. `mvn -q test` on the branch: 16 + 4 tests, 0 failures, 0 errors. Ran.
3. The GitHub `build` check on PR 10 failed once on a parent POM download and passed on re-run (see `## Check loop`). Azure `markoniemi.interface-log` passed. Checked with `gh pr checks`.
4. Read the consumer note in `## AI review` before merging: the bump changes transitive versions for consumers. Not run against `dynamic-form` or `spring-boot-react-template`.
