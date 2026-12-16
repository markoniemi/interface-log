---
id: spring-boot-patch-3-5-14
status: in_progress
priority: low
kind: task
branch: task/spring-boot-patch-3-5-14
---

Change `spring-boot-starter-parent` in `pom.xml` from 3.5.6 to 3.5.14, a patch bump on the same line. Verify with `mvn -q test`: `InterfaceLogAspectTest` runs 14 tests, 0 failures. Source: [dependency update plan](../dependency-update-plan.md), step 1.
