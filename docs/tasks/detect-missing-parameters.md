---
id: detect-missing-parameters
status: cancelled
priority: high
kind: task
branch: task/detect-missing-parameters
pr: https://github.com/markoniemi/interface-log/pull/8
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
* Resolved in pass 2026-12-12: option C, taken from the answers note ("do not log an error", no cancel). Option A would print the values again, which leaks an excluded value.

## Check loop

pass 2026-12-12: round 0, checks green (GitHub `build`, Azure `markoniemi.interface-log`). No fix round spent.

## Comments

- pass 2026-12-12, PR 8, general comment (owner): "cancel the task altogether": declined: cancel requested; a human sets cancelled. Replied on the host.

## How to review

1. Open https://github.com/markoniemi/interface-log/pull/8. Read `InterfaceLogAspect.printParameters` and `hasExclude`/`hasParameterNames`.
2. Check the chosen option: with `exclude` set and no parameter names, values are hidden and one WARN is logged per method. Without `exclude`, output is unchanged.
3. Confirm option C is the one you want. If you meant A (WARN, values still printed), say so and this goes back to `changes_requested`.
4. Approve or request changes on the request. Merging it is yours.

## AI review

pass 2026-12-12: reviewer `code-review` (built-in, medium), 6 findings. Fixed: blank default `{""}` treated as an exclude (important, would hide values on every method with no names), `logSafely` used the stale name `logSuccess` in the skill, `logSafely` used a second logger. Skipped: per-call `getParameters` cost (nit; reflection on a names-missing path only), and no end-to-end WARN test (nit; the WARN path is not covered by a test yet). Out of scope: mapper `isNotEmpty` ignores a class-level `exclude` when a method has its own (pre-existing; PR 7 changes the default). `mvn -q test`: 15 + 4 tests, 0 failures.

### answers

- if exclude names are missing, do not log an error. should this even cancel the task?