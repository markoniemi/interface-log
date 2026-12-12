---
id: detect-missing-parameters
status: in_progress
priority: high
kind: task
branch: task/detect-missing-parameters
---

Exclusion matches parameter names, which need the `-parameters` compiler flag. Without it, names are `arg0`, `arg1`, so `exclude = "password"` does nothing and the value is logged. Fix options: log a WARN once when names are missing, or fail fast when an exclude is set. Needs a decision before planning: which option. Source: [audit findings](../audit-findings-2026-12-12.md), finding 3.

# Implementation Plan

## Context

This build gets parameter names because `spring-boot-starter-parent` 3.5.6 sets `<parameters>true</parameters>` on `maven-compiler-plugin` (checked in the local cache POM). A consumer that does not inherit that parent compiles without the flag. Then `Parameter.getName()` returns `arg0`, `arg1`, and `printParameters` in `InterfaceLogAspect` never matches `exclude`. The secret is logged with no warning.

## Decision needed (human)

Pick one before this moves to `planned`:

* **A. WARN once.** Log a WARN the first time a method with an `exclude` is called and its names are missing. Output unchanged, so no consumer output changes. The secret is still logged, only with a warning.
* **B. Fail fast.** Throw when an `exclude` is set and names are missing. Safe for secrets, but a logging library then breaks business calls at runtime. Not recommended.
* **C. Hide all parameters, WARN once.** When an `exclude` is set and names are missing, print no parameter values, and WARN once. Secrets are never printed. Log lines lose values for those methods only.

Recommendation: **C**. It never leaks an excluded value and never breaks a call. A is the smaller change if you accept the leak plus warning.

## Steps (after the option is chosen)

1. In `InterfaceLogAspect`, add a per-`Method` check: `Parameter.isNamePresent()` for every parameter. Cache the result in a `ConcurrentHashMap<Method, Boolean>` so the check runs once per method.
2. Option A or C: when `exclude` is non-empty and names are missing, log the WARN once per method (use the cache to log once). Option C also skips the parameter text in that case.
3. Test: the test code is compiled with `-parameters`, so use a JDK method, which has no names. For example, `Integer.parseInt(String)`: call the new check directly, not through the proxy. Assert it reports names missing. Add one aspect test for the WARN text when the option is A or C.
4. Document the rule in `.claude/skills/interface-log-library/SKILL.md`: names need `-parameters`; without it, `exclude` cannot match and the chosen option applies.

## Verification

* `mvn -q test`: all tests pass, including the new one.
* Read `target/surefire-reports` for the aspect test: WARN line present for the names-missing case.

## Open questions

* Which option, A, B or C. The steps above change with it.

### answers

- if exclude names are missing, do not log an error. should this even cancel the task?