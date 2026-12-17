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

### spring boot patch 3.5.16 [plan_review, low]
file: [spring-boot-patch-3-5-16.md](spring-boot-patch-3-5-16.md)

Change `spring-boot-starter-parent` in `pom.xml` from 3.5.14 to 3.5.16, the last open-source 3.5 release, a patch bump on the same line. Verify with `mvn -q test`: all tests pass. Source: [dependency update plan](../dependency-update-plan-2026-12-16.md), phase 1 step 1.

### jdk 21 [done, medium]
file: [jdk-21.md](jdk-21.md)

Raise the library's Java level from 17 to 21: `java.version` and the compiler `release` in `pom.xml`, and `jdkVersionOption` in `azure-pipelines.yml` from `1.17` to `21`. Both consumers already run Java 21, so this breaks none of them. Azure must change in the same task, or its check builds on 17 against a release-21 target and fails. Verify with `mvn -q test` on JDK 21 and both CI checks green. JDK 25 is out of scope. Source: [dependency update plan](../dependency-update-plan-2026-12-16.md), phase 2.

### spring boot 4.1.3 [planning, medium]

Major move from Spring Boot 3.5 to 4.1.3, the line `dynamic-form` already runs. Replace `spring-boot-starter-aop` with `spring-boot-starter-aspectj` (the Boot 4 artifact for AspectJ AOP), and confirm `aspectjweaver` is still on the runtime classpath with `mvn dependency:tree`. Watch `OutputCaptureExtension` and the test wiring in `InterfaceLogAspectTest`, which may move packages. Verify with `mvn -q test` on JDK 21 and both CI checks green, and with `dynamic-form` building against the new snapshot. Needs a decision before planning: the consumer gate. `spring-boot-react-template` is on Boot 3.5.6 and would need to move to Boot 4 first, or the library waits on 3.5. Source: [dependency update plan](../dependency-update-plan-2026-12-16.md), phase 3.

