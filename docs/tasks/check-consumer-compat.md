---
id: check-consumer-compat
status: in_review
priority: low
kind: task
branch: task/check-consumer-compat
---

Read the dynamic-form and spring-boot-react-template poms for compatibility with this library. Needs read permission for `../../dynamic-form` and `../../spring-boot-react-template`. From audit.md, suggested audits.

## Result

Read-only check. No code changed, so no branch and no AI review. Pom reads are the evidence.

**Confirmed**

| Project | Spring Boot parent | Java | Depends on `org.example:interface-log` |
| :- | :- | :- | :- |
| interface-log (this) | 3.5.6 | 17 (`release`) | — |
| dynamic-form | 4.1.2 | 21 | `backend/pom.xml`, `0.0.1-SNAPSHOT` |
| spring-boot-react-template | 3.5.6 | 21 | `backend/pom.xml`, `0.0.1-SNAPSHOT` |

* Coordinates and version match this library's pom in both consumers.
* Java: both consumers run 21, and this library targets 17 bytecode, so Java compatibility holds.
* Package used by both consumers: `org.example.log.InterfaceLog` on controllers and services. Nothing in the library's main code depends on a Boot-specific class. It uses Spring core, context, aop and stereotype, plus AspectJ, SLF4J and commons-lang3. Boot-test classes are test-only.

**Unverified (risk, needs a build)**

* dynamic-form is on Boot 4.1.2, one major above this library's 3.5.6. This library's pom declares `spring-boot-starter-aop` (excluding `spring-boot-starter-logging`) and `spring-boot-starter-log4j2` with no version, so the consumer's Boot parent manages them. The local Maven repo has no 4.x `spring-boot-starter-aop`. The Boot docs confirm the log4j2 and logging starters, not the AOP starter. Whether dynamic-form resolves and runs on Boot 4 is not settled by reading. The test is a build of `dynamic-form/backend` against this library.

## How to review

1. Read the findings above. Both consumer versions and the coordinates are confirmed. The Boot 4 risk is not.
2. To settle it, build `dynamic-form/backend` against the installed `interface-log` snapshot and check that it resolves and starts. That is a build in another repo, so it is a human or a separate task.
3. Approve or change the finding. Reaching `done` is yours.
