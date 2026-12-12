---
id: add-jacoco
status: in_review
priority: low
kind: task
branch: task/add-jacoco
pr: https://github.com/markoniemi/interface-log/pull/4
---

No JaCoCo in `pom.xml`. Add a coverage report to see untested branches, such as the logging-failure path. From audit.md, suggested audits.

## Status

Code done on `task/add-jacoco` (`a3dbdd4`): `jacoco-maven-plugin` 0.8.13, `prepare-agent` plus `report` at `test`. No coverage gate, so the build does not fail on low coverage.

`mvn -q test` passes. Report `target/site/jacoco/index.html`: 97% instructions, 92% branches, package `org.example.log`.

## AI review

pass: reviewer `review` = the factory's own diff review (option 4; no `code-review` run). Findings: 0. Diff is 20 lines in `pom.xml` only, plugin block with `prepare-agent` and `report`. No coverage gate, by design. Out of scope: none.

## Check loop

pass 2026-12-12: round 0, checks green (GitHub `build`, Azure `markoniemi.interface-log`). No fix round spent.

## How to review

1. Open https://github.com/markoniemi/interface-log/pull/4. The change is the `jacoco-maven-plugin` block in `pom.xml`, nothing else.
2. Run `mvn test`, then open `target/site/jacoco/index.html`. Expected: 97% instructions, 92% branches.
3. Approve or request changes on the request. Merging it is yours.
