# Audit findings, 2026-12-12

Read-only audits, no code changed. Each finding has a number, so tasks can say "fix 2". Each one is a candidate task for the dark factory: copy the title and fix into `docs/tasks/Tasks.md` as an entry.

Load assumed: a library used by two backend services, many requests per second.

## Ran

| Audit | Ran | Result |
| :- | :- | :- |
| ponytail-audit | yes | findings 1-9 |
| ponytail-review (e1331d5) | yes | findings 1-3 |
| ponytail-debt | yes | none: no `shortcut:` or `ponytail:` markers |
| context-audit | yes | findings 12-17 |
| simplify | yes, report only | findings 18-24 |
| caveman-review | yes, report only | three lines in "Caveman review" | see end |
| caveman-compress | not run | overwrites `.claude/CLAUDE.md`; run only on your say-so |

## Must fix

1. **A logging error hides the real error.** `InterfaceLogAspect.java:27-29`. When a method throws, the `catch` logs the call with no protection. If building the log line fails (a parameter's `toString` throws), the new error replaces the original. Case: method throws `IllegalArgumentException`, a parameter's `toString` throws `IllegalStateException`, the caller gets `IllegalStateException`. Fix: put the protected logging from `logSuccess` in one helper and call it from both paths.

2. **Class-level `exclude` is ignored when a method has its own annotation.** `InterfaceLogMapper.java:34-38`. `exclude()` is declared `default ""`, which makes `{""}`, not an empty array. `ArrayUtils.isNotEmpty({""})` is true, so the method's `{""}` always wins. Case: class has `@InterfaceLog(exclude = "password")`, method has plain `@InterfaceLog`. `password` is logged. Fix: change the annotation to `String[] exclude() default {};`. One line, and the mapper's check then works. Confirmed by reading the code, not by running a test.

3. **Parameter names fall back to `arg0` without `-parameters`.** `InterfaceLogAspect.getParameterNames`. Exclusion matches by name. A consumer compiled without `-parameters` gets `arg0`, `arg1`, so `exclude = "password"` does nothing and the password is logged. Case: `login(String username, String password)` with `exclude = "password"`, built without `-parameters`. Fix: detect `Parameter.isNamePresent()` false and log a WARN once, or fail fast when an exclude is set. Spring Boot's parent sets `-parameters`, so consumers on it are fine.

## Should fix

4. **Logs every parameter by default.** Default `@InterfaceLog` logs every parameter value, including passwords and tokens, unless each one is excluded. Fix: document it in the skill as a rule, or flip the default. Flipping is a breaking change for consumers, so document first.

5. **Parameter text is built even when the level is off.** `InterfaceLogAspect.logExecution` builds the parameter string and the exception text before the logger checks the level. Case: a service takes a list of 100,000 rows, every call runs `toString` on it. Fix: check the level first, so the text is only built when the line will be written.

6. **No test for the failure path.** `InterfaceLogAspectTest`. `loggingFailureKeepsReturnValue` checks only success. Nothing fails if finding 1 comes back. Fix: one test where the method throws and a parameter's `toString` throws; assert the caller gets the business exception.

7. **No test for class-plus-method `exclude`.** Finding 2 has no test. Fix: one test with a class-level `exclude` and a method-level `@InterfaceLog`, asserting the excluded value is not logged.

8. **Two places decide the level and the stack trace.** `getLevel` and `getException` each call `isExpectedException`, which does reflection each time. Small, but it runs on every call. Fix: compute it once in `logExecution`.

## Nice to have

9. **Duration uses the wall clock.** `System.currentTimeMillis()` can jump when the clock is adjusted. Fix: `System.nanoTime()`. One-line change.

10. **Lean:** `printException` takes an `interfaceLog` argument it never uses. `log(...)` takes ten parameters. Fix: remove the unused argument; group the log fields into one object only if more fields come.

11. **Catches only `Exception` on the success path** (`logSuccess`). An `Error` thrown while printing still replaces the return value. Rare. Leave as is unless you want `Throwable`.

## Context files (context-audit)

Files read: `.claude/CLAUDE.md` (66 lines), `skills/test/SKILL.md` (19), `skills/interface-log-library/SKILL.md` (77), `skills/interface-log-review/SKILL.md` (57), `settings.json` (58). `settings.local.json` (11 lines) not read.

12. **`CLAUDE.md` says to use IntelliJ tools for build and test. That does not work here.** Lines 16-28. `mcp__idea__execute_run_configuration` only has a `deploy` configuration, and that publishes to the repository. `mvn` is not on the IDE's PATH. Build works through `mcp__idea__build_project`, but tests do not. Fix: replace the section with "run `mvn test` from PowerShell". Must fix, because an agent following it could publish by mistake.

13. **Every turn ends with a full compile.** `settings.json` Stop hook runs `mvn -q compile` after every response. Each turn pays a full compile. Fix: keep it if you want the guarantee; otherwise narrow it or drop it and rely on `mvn test`.

14. **The `test` skill dumps about 43 KB of output.** The command is `mvn test 2>&1 | grep ...`. Mockito warnings and the expected stack trace from `logStackTrace` fill the output. The pipe also hides the exit code. Fix: use `mvn -q test` and read `target/surefire-reports/*.txt`, as the skill already says at the end.

15. **Generic advice in `CLAUDE.md`.** Lines 63-66: "Work iteratively", "validate completeness", "Plan all changes upfront". The model follows these without them helping. Fix: delete the four lines.

16. **Architecture repeated in two files.** `CLAUDE.md` lines 34-36 and `interface-log-library/SKILL.md` lines 23-27 list the same classes. They will drift. Fix: keep one list, in `SKILL.md`, and point to it from `CLAUDE.md`.

17. **Search noise from `target/`.** No deny rule or exclusion for `target/`. Earlier searches hit build output. Fix: add `Read(./target/**)` to `permissions.deny`, or tell the agent to exclude `target/` in searches.

Context total at session start: about 230 lines of instructions, not counting auto memory. Not checked: auto memory, and `settings.local.json`.

## Simplify (report only, no edits)

Scope: `src/main/java/org/example/log/` (three files). Read by hand, not by four agents, since the scope is small.

18. **`printException` takes two arguments it never uses.** `InterfaceLogAspect.java:57`. `interfaceLog` and `joinPoint` are unused. Fix: keep only `Throwable e`.

19. **`isExpectedException` runs twice per call.** `InterfaceLogAspect.java:69-71` (`getLevel`) and `:83-85` (`getException`). Each does reflection on the method. Fix: compute it once in `logExecution` and pass the boolean down.

20. **`log(...)` takes ten parameters.** `InterfaceLogAspect.java:62-67`. `success` can be derived from `cause == null`, so one parameter goes. Fix: pass the `Throwable` and let `log` derive level and result.

21. **The method signature is cast four times.** `InterfaceLogAspect.java:74, 89, 113` and `:114` use `(MethodSignature) joinPoint.getSignature()`. Fix: one helper, `methodOf(joinPoint)`.

22. **The merged annotation and parameter names are rebuilt on every call.** `mergeAnnotations` (`:111-124`) creates a new `InterfaceLogMapper` each time, and `getParameterNames` (`:100-109`) reads `Method.getParameters()` each time. Both depend only on the method, so they can be cached once per method. Fix: a `ConcurrentHashMap<Method, Info>`. Note: this trades a little memory for less work per call.

23. **Parameter text is built before the level is known.** `logExecution` (`:47-55`) builds the parameter string and the exception text whether or not the level is enabled. Fix: check the level first (same as finding 5 in the audit).

24. **Root cause of the exclude bug is the annotation default, not the mapper.** `InterfaceLog.java:11` `String[] exclude() default ""` and `InterfaceLogMapper.java:34-38`. Fix at the root: `String[] exclude() default {};`. Do not add a blank-string check in the mapper; that would be a special case on top of the wrong default. (This is audit finding 2.)

Also noted, not a finding: `InterfaceLogMapper` checks `prefix` with `StringUtils.isNotBlank` but `exclude` with `ArrayUtils.isNotEmpty`. Both are fine once the default is fixed.

## Caveman review of e1331d5 (report only)

`InterfaceLogAspect.java:L27-30`: 🔴 bug: `logExecution` in `catch` unprotected; throws replace business exception. Wrap like `logSuccess`.

`InterfaceLogAspect.java:L38`: 🔵 nit: `catch (Exception)` misses `Error`; `StackOverflowError` from `toString` still replaces return value. Leave or catch `Throwable`.

`InterfaceLogAspectTest.java`, `loggingFailureKeepsReturnValue`: 🟡 risk: success path only. Add failure-path test with throwing `toString`, assert business exception reaches caller.

## Lean summary

About 2 lines removable (finding 10), 1 unused argument. No dependency is unneeded.

## Verdict

Fix 1 and 2 first. Both can cause a secret to be logged or a real error to be hidden. Finding 2 is a one-line change.
