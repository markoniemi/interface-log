# Dependency update plan

Audit date: 2026-12-12. Read-only: no version changed yet. Each step below is one dark-factory task.

## What the pom uses now

| Dependency | Pinned in pom | Newer version seen locally | Who sets the version |
| :- | :- | :- | :- |
| `spring-boot-starter-parent` | 3.5.6 | 3.5.14 (`spring-boot-starter-aop` in local repo) | you |
| `jacoco-maven-plugin` | 0.8.13 (added by me) | 0.8.16 (in local repo) | you |
| `aspectjrt`, `aspectjweaver` (profile `aspectj`) | 1.9.20.1 | 1.9.25.1 (in local repo) | you |
| `aspectj-maven-plugin` (profile `aspectj`) | 1.15.0 | 1.15.0 is the newest cached | you |
| `commons-lang3` | Boot-managed | 3.20.0 cached (from other projects) | Boot |
| `lombok` | Boot-managed | 1.18.48 cached (from other projects) | Boot |
| `spring-boot-starter-log4j2`, `-aop`, `-test` | Boot-managed | Boot 4.1.2 exists locally for log4j2 | Boot |

"Newer version seen locally" means the Maven cache on this machine has it. It is not a check against Maven Central; see "Not checked".

## Risks

1. **Spring Boot 3.5 may be out of open-source support.** Today is 2026-12-12. Context7 could not confirm the support end date for 3.5. Check https://spring.io/projects/spring-boot before deciding how far to go. If 3.5 is out of support, step 2 becomes urgent.
2. **Consumers are on Spring Boot 4.** `dynamic-form` uses Boot 4.1.2 (see `check consumer compat`, Boot 4 risk, unverified). This library is on 3.5. Step 3 decides whether the library moves to 4.
3. **AspectJ profile is behind.** 1.9.20.1 vs 1.9.25.1 cached. The profile is opt-in (`mvn -Paspectj`), so the default build is not affected.

## Steps

**Step 1: Spring Boot patch bump, 3.5.6 to 3.5.14.**
- Change `spring-boot-starter-parent` version in `pom.xml`.
- Verify: `mvn -q test` passes; `InterfaceLogAspectTest` runs 14 tests, 0 failures.
- Risk: low. Same minor line, patch fixes only.

**Step 2: JaCoCo, 0.8.13 to 0.8.16.**
- Change `jacoco-maven-plugin` version.
- Verify: `mvn -q test` creates `target/site/jacoco/index.html`.
- Risk: low. Build-only plugin.

**Step 3: AspectJ, 1.9.20.1 to 1.9.25.1.**
- Change `aspectjrt` and `aspectjweaver` versions together.
- Verify: `mvn -q -Paspectj test` passes. Default `mvn -q test` also passes.
- Risk: medium. Weaving changes can break the compile-time weave. The profile is the only place this runs.

**Step 4: Decide the Boot major (3.5 to 4.x).** Decision task for a human, not a factory step.
- Needs: the Boot 3.5 support date (risk 1), and the result of building `dynamic-form/backend` against this library (`check consumer compat`, unverified risk).
- Output: "stay on 3.5 until X" or "move to 4.1.2 in task Y".
- Do not start this until the human decides.

**Step 5 (only if step 4 says move to Boot 4): Migrate starters.**
- Check each starter name in `pom.xml` exists in Boot 4 (`spring-boot-starter-aop`, `spring-boot-starter-log4j2`, the `spring-boot-starter-logging` exclusion). Confirm by building, not by reading.
- Change `spring-boot-starter-parent` to 4.1.2 and fix any compile or test failures.
- Verify: `mvn -q test` and `mvn -q -Paspectj test` both pass; `dynamic-form/backend` builds against the new snapshot.
- Risk: high. Affects both consumers. Needs its own review.

## Lean

- `commons-lang3` is used for `ArrayUtils` and `StringUtils` only. Those are a few lines each; keep the dependency, since Boot manages its version and it costs nothing.
- The `aspectj` profile adds two AspectJ artifacts and a plugin, used only for compile-time weaving. Keep it if consumers use it; otherwise it can go (ask first).

## Not checked

- Live versions on Maven Central. The local cache shows what was downloaded before, not what is newest.
- Spring Boot 3.5 open-source end-of-support date (Context7 did not return it).
- `aspectj-maven-plugin` maintenance status. 1.15.0 is the newest cached; whether a newer one exists was not checked.
- Whether `dynamic-form` or `spring-boot-react-template` pin their own AspectJ or JaCoCo versions.
