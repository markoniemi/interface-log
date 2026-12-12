---
id: aspectj-1-9-25-1
status: in_progress
priority: medium
kind: task
branch: task/aspectj-1-9-25-1
---

Change `aspectjrt` and `aspectjweaver` in the `aspectj` profile of `pom.xml` from 1.9.20.1 to 1.9.25.1, together. Verify with both `mvn -q test` and `mvn -q -Paspectj test`; both must pass. Source: [dependency update plan](../dependency-update-plan.md), step 3.
