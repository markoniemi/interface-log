---
id: add-jacoco
status: in_progress
priority: low
kind: task
branch: task/add-jacoco
---

No JaCoCo in `pom.xml`. Add a coverage report to see untested branches, such as the logging-failure path. From audit.md, suggested audits.

## Status

Code done on `task/add-jacoco` (`a3dbdd4`): `jacoco-maven-plugin` 0.8.13, `prepare-agent` plus `report` at `test`. No coverage gate, so the build does not fail on low coverage.

`mvn -q test` passes. Report `target/site/jacoco/index.html`: 97% instructions, 92% branches, package `org.example.log`.

Paused before push. Needs a go-ahead to push the branch and open the request.
