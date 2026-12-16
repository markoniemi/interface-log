---
create_branch: true
create_pull_request: true
squash_on_merge: true
commit_state_changes: true
main_branch: master
---

# Task Backlog

Inbox for new tasks. A human adds an entry; the AI turns it into a task file. See
`README.md` for how. The rules come from the `task` plugin, not from this
directory.

The frontmatter above is this project's configuration. `create_branch` decides
whether a task may have its own branch; `create_pull_request` decides whether
reaching `in_review` opens a pull request on GitHub, or a merge request on GitLab;
`squash_on_merge` decides whether merging a task branch squashes it into one
commit; `commit_state_changes` decides whether a status change is a commit of its
own, and with it where the task file and these brackets live. Off means the change
rides on the next commit that has content and the state travels with the work, so
a task with a branch becomes one commit on `main` and this backlog is stale until
the merge. The first two are ceilings: `false` takes the
thing away from every task, whatever else is written down. Edit them here and the
next task follows them.

One more key is not written above because it is empty by default:
`pull_request_url`, where requests are created and tracked when `origin` is not the
review host. Empty means the host comes from `origin`. Only `github.com` and
`gitlab.com` can be driven, so any other host is refused by name rather than
attempted.

Entry format: `### [<kind>: ]<short title> [<status>, <priority>]` plus a short
explanation. Once the AI has created the task file, it adds a `file: <link>` line
under the heading and keeps the brackets up to date as the status changes. An entry
is removed when its task is cleaned, so this file shows open work only.

Keep a heading short and plain: it becomes the task file's name, and the branch
name when the project uses branches.

Kinds, written before a colon, decide what the branch is called and nothing else:

* `feature: add a login page` - branch `feature/add-a-login-page`.
* `bug: duplicate invoice rows` - branch `bug/duplicate-invoice-rows`.
* `task: bump the version` - branch `task/bump-the-version`.

**No prefix means `task`.** The prefix is dropped from the file and branch name, so
`feature: add a login page` gives `add-a-login-page.md`. A word before a colon that
is not one of the three is simply part of the title.

Statuses:

* `draft` - written down, not planned yet.
* `planning` - a human asked the AI to plan it.
* `plan_review` - the AI wrote a plan and is waiting for you to accept it. Set
  `planned` to accept it, or `planning` to send it back for a rewrite.
* `planned` - cleared to implement, and only ever set by you: from `plan_review`
  once you accepted the plan, or straight from `draft` **with no plan** in the
  task file, which waives planning and tells the AI to go straight to the code.
* `in_progress` - the AI is implementing it.
* `in_review` - the implementation is ready, waiting for review.
* `changes_requested` - review asked for changes.
* `approved` - review passed, ready to land.
* `done` - merged, or committed on `main` when the project uses no branches.
* `cancelled` - it will not happen, or it happened and was reverted. Yours to set,
  from any status but `done`, and nothing comes back out of it. The AI deletes the
  task's unmerged branch and leaves anything already on `main` alone.

Priorities: `high` | `medium` | `low`.

---

## Backlog

### fix log failure hides real error [done, high]
file: [fix-log-failure-hides-real-error.md](fix-log-failure-hides-real-error.md)

In `InterfaceLogAspect.adviceAround`, the `catch` on the failure path logs the call with no protection. If the log line cannot be built (a parameter's `toString` throws), that new error replaces the business exception the caller should see. Fix: put the failure-path logging in the same protected helper that `logSuccess` uses, and call that helper from both paths. Add a test: a method throws `IllegalArgumentException` and one of its parameters has a `toString` that throws; assert the caller gets `IllegalArgumentException`. Source: [audit findings](../audit-findings-2026-12-12.md), findings 1 and 6.

### fix class exclude ignored [done, high]
file: [fix-class-exclude-ignored.md](fix-class-exclude-ignored.md)

A class-level `exclude` is ignored when the method has its own `@InterfaceLog`. The cause is `InterfaceLog.exclude()` declared `default ""`, which is `{""}`, not an empty array, so `InterfaceLogMapper` always takes the method's value. Case: class `@InterfaceLog(exclude = "password")`, method plain `@InterfaceLog`: `password` is logged. Fix at the root: change the default to `String[] exclude() default {};`. No blank-string check in the mapper. Add a test for that case. Source: [audit findings](../audit-findings-2026-12-12.md), findings 2 and 7.

### spring boot patch 3.5.14 [done, low]
file: [spring-boot-patch-3-5-14.md](spring-boot-patch-3-5-14.md)

Change `spring-boot-starter-parent` in `pom.xml` from 3.5.6 to 3.5.14, a patch bump on the same line. Verify with `mvn -q test`: `InterfaceLogAspectTest` runs 14 tests, 0 failures. Source: [dependency update plan](../dependency-update-plan.md), step 1.

### jacoco 0.8.16 [in_progress, low]
file: [jacoco-0-8-16.md](jacoco-0-8-16.md)

Change `jacoco-maven-plugin` in `pom.xml` from 0.8.13 to 0.8.16. Verify with `mvn -q test`: it passes and `target/site/jacoco/index.html` is written. Source: [dependency update plan](../dependency-update-plan.md), step 2.

### aspectj 1.9.25.1 [done, medium]
file: [aspectj-1-9-25-1.md](aspectj-1-9-25-1.md)

Change `aspectjrt` and `aspectjweaver` in the `aspectj` profile of `pom.xml` from 1.9.20.1 to 1.9.25.1, together. Verify with both `mvn -q test` and `mvn -q -Paspectj test`; both must pass. Source: [dependency update plan](../dependency-update-plan.md), step 3.

### detect missing -parameters [cancelled, high]
file: [detect-missing-parameters.md](detect-missing-parameters.md)

Exclusion matches parameter names, which need the `-parameters` compiler flag. Without it, names are `arg0`, `arg1`, so `exclude = "password"` does nothing and the value is logged. Fix options: log a WARN once when names are missing, or fail fast when an exclude is set. Needs a decision before planning: which option. Source: [audit findings](../audit-findings-2026-12-12.md), finding 3.

