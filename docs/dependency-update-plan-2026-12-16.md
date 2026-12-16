# Dependency update plan, revision 2

Date: 2026-12-16. Supersedes `dependency-update-plan.md` (2026-12-12) for ordering and targets. The older file stays because the task files cite its step numbers. Each step below is one dark-factory task. Nothing here is a backlog entry yet: entering work is a human's.

## Where things stand

| Item | On `master` now | Latest available | Note |
| :- | :- | :- | :- |
| `spring-boot-starter-parent` | 3.5.14 | 3.5.16 (3.5 line), 4.1.3, 4.2.0 | 3.5 is out of open-source support since 2026-06-30; 3.5.16 is its last OSS release |
| `jacoco-maven-plugin` | 0.8.13 | 0.8.16 | bump is in review on PR 11 |
| `lombok` | Boot-managed, 1.18.48 | 1.18.48 | matches latest |
| `commons-lang3` | Boot-managed | 3.22.0 | not pinned; Boot decides |
| `maven-surefire-plugin`, `maven-compiler-plugin` | Boot-managed | surefire 3.7.0, compiler 4.0.0-beta-5 | leave on Boot's version; compiler 4 is beta |
| Java release | 17 (`pom.xml` `java.version`, `release`) | JDK 21 LTS; JDK 25 LTS | see the JDK section |
| `spring-boot-starter-aop` | used in `pom.xml` | not present in Boot 4 | see the major section |

Consumers, checked in their local checkouts:

| Consumer | Spring Boot | Java | Our library version it will see |
| :- | :- | :- | :- |
| `dynamic-form` | 4.1.2 | 21 | safe for both Boot 3.5 and Boot 4 targets |
| `spring-boot-react-template` | 3.5.6 | 21 | stays on Boot 3.5 until it moves |

## Phase 1: minor updates, staying on Spring Boot 3.5

No API change, no consumer change. Each step is a `planned` task.

1. **Spring Boot 3.5.14 to 3.5.16.** Last open-source 3.5 release. Verify: `mvn -q test` passes. Risk: low, patch line.
2. **JaCoCo 0.8.13 to 0.8.16.** Already in review (PR 11). Verify: `mvn -q test` writes `target/site/jacoco/index.html`.
3. **Leave Boot-managed libraries alone.** Lombok, commons-lang3, surefire and the compiler plugin follow the Boot parent. Override one only when a CVE or a bug forces it.

Phase 1 is done when `master` builds on both CI systems and PR 11 is merged. The consumer `react-template` is on Boot 3.5 and keeps working against this line.

## Phase 2: JDK 17 to 21 (feasible)

Yes, feasible, and it should go before the major Boot change so only one variable moves at a time.

Why it is safe here:
- Both consumers already build on Java 21 (`java.version` 21 in their root poms). Raising our release to 21 cannot break a consumer that already runs 21. Only a consumer still on 17 would break, and none is.
- GitHub Actions already builds on JDK 21 (`maven-build.yaml`, `java-version: '21'`).
- Spring Boot 3.5 and Spring Boot 4.x both accept Java 21.

What has to change, in one task:
- `pom.xml`: `java.version` and the compiler `release` from 17 to 21.
- `azure-pipelines.yml`: `jdkVersionOption` is `1.17`. It must become `21`, or the Azure check builds on 17 against a release-21 target and fails. This is the one thing that would otherwise break silently in review.
- Verify: `mvn -q test` on JDK 21 locally, and both CI checks green.

Not now: JDK 25 (LTS). A library compiled for 25 cannot be loaded by consumers on 21. Move to 25 only after both consumers are on 25.

## Phase 3: Spring Boot 3.5 to 4.x (major)

Target: **4.1.3**, the line `dynamic-form` already runs (4.1.2), and inside its open-source window. Do not target 4.0.x: its open-source support ends 2026-12-31, two weeks from now. 4.2.0 is the newest and is also a candidate, but needs a check of its support window before choosing it.

Known changes this library hits:

1. **`spring-boot-starter-aop` does not exist in Boot 4.** Checked on Maven Central: no `4.x` artifact. Replace it with `spring-boot-starter-aspectj`, which Boot 4 documents as the way to get AspectJ-based AOP. Boot's AOP auto-configuration is enabled when AspectJ is on the classpath. Our aspect uses `org.aspectj.lang` annotations, so this swap also has to keep `aspectjweaver` at runtime. Verify with `mvn dependency:tree` that `aspectjweaver` is still present.
2. **Logging starter stays.** `spring-boot-starter-log4j2` exists in 4.1.3 and 4.2.0, so the logging exclusion and the log4j2 starter keep their shape.
3. **Test starter stays.** `spring-boot-starter-test` exists in 4.1.3. Watch `OutputCaptureExtension` and the test context wiring in `InterfaceLogAspectTest`; they may move packages in Boot 4.
4. **Spring Framework imports.** The library imports `org.springframework.core.annotation.AnnotationUtils` and `org.springframework.stereotype.Component`. Both are core Spring and expected to survive Spring Framework 7. Confirm with the compiler, not by assumption.

**Consumer gate, decided before this phase starts.** A library on Boot 4 pulls Spring Framework 7 onto a consumer's classpath. `spring-boot-react-template` is on Boot 3.5.6, so it cannot take this library at 4.x without moving too. Two choices:
- (a) Move `spring-boot-react-template` to Boot 4 first, then release the Boot 4 library.
- (b) Keep Boot 3.5 for the library until that consumer moves, and treat Phase 3 as blocked.

This is a human decision. The plan does not pick one.

Verify Phase 3: `mvn -q test` on JDK 21 and Boot 4.1.3, both CI checks green, `dynamic-form` builds against the new snapshot, and the consumer gate above is satisfied.

## Order of tasks

1. Boot 3.5.16 (patch)
2. JaCoCo 0.8.16 (in review, PR 11)
3. JDK 21 (release, `pom.xml`, Azure pipeline)
4. Boot 4.1.3 (major, after the consumer gate is decided)
5. Revisit JDK 25 only after both consumers are on 25.

Steps 1 and 2 are independent. Steps 3 and 4 must not overlap.

## Not checked

- The Spring Boot 3.5 open-source support date and the 4.2 support window come from secondary sources that disagree on 4.2. Check the official Spring support timeline before choosing 4.2.
- Whether Lombok 1.18.48 and commons-lang3 3.22.0 work on JDK 21 with the Boot 4 build. Expected, not run.
- Whether `dependency:tree` changes for consumers after the Boot 4 swap. Needs a run.

## Sources

- Spring Boot system requirements (Java 17 minimum, Boot 4.2.0 compatible up to Java 27): https://docs.spring.io/spring-boot/system-requirements.html
- Spring Boot 4 AOP auto-configuration and starters: https://docs.spring.io/spring-boot/4.0-SNAPSHOT/reference/features/aop.html
- Spring Boot 3.5 support status: https://endoflife.ai/spring-boot/3.5
- Spring Boot 4.0 end of life (2026-12-31): https://www.herodevs.com/blog-posts/spring-boot-4-0-end-of-life
- Spring Boot 4.1 support calendar (2027-07-31): https://ecorpit.com/spring-boot-4-1-end-of-support-2027/
- Maven Central metadata for each artifact, read 2026-12-16 (`repo.maven.apache.org/maven2/.../maven-metadata.xml`).
