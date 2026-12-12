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

### claude permissions [done, high]
file: [claude-permissions.md](claude-permissions.md)

-Add necessary permissions for the dark plugin to be able to run unattended, git, gh, file read/write on project dir 
-add plugins to project settings
"enabledPlugins": {
"task@task-plugin": true,
"caveman@caveman": true,
"ponytail@ponytail": true,
"dark-factory@dark-factory-plugin": true
"context-plugin@context-plugin"
}
task, factory and context-plugin is cloned locally

### context review [done, high]
file: [context-review.md](context-review.md)

run context review to add agent files

### audit [done, high]
file: [audit.md](audit.md)

- run different audits on code (context-review, ponytail, context7, suggest others)
- create small tasks to tasks.md to test dark-factory

### fix stale boot version [done, high]
file: [fix-stale-boot-version.md](fix-stale-boot-version.md)

`.claude/CLAUDE.md` and `interface-log-library/SKILL.md` say "Spring Boot 3.1 parent"; `pom.xml` is 3.5.6. Update both. From audit.md, Findings.

### fix commit rule [done, high]
file: [fix-commit-rule.md](fix-commit-rule.md)

`.claude/CLAUDE.md` says "Do not commit unless explicitly asked", which contradicts the task protocol and the factory. Reword to "Commit only as the task protocol says". From audit.md, Findings.

### aspect log outside try [done, medium]
file: [aspect-log-outside-try.md](aspect-log-outside-try.md)

`InterfaceLogAspect.adviceAround`: success-path logging runs inside the `try`, so a logging failure logs twice and loses the return value. Move it out and add a test. From audit.md, Findings.

### add jacoco [done, low]
file: [add-jacoco.md](add-jacoco.md)

No JaCoCo in `pom.xml`. Add a coverage report to see untested branches, such as the logging-failure path. From audit.md, suggested audits.

### check consumer compat [done, low]
file: [check-consumer-compat.md](check-consumer-compat.md)

Read the dynamic-form and spring-boot-react-template poms for compatibility with this library. Needs read permission for `../../dynamic-form` and `../../spring-boot-react-template`. From audit.md, suggested audits.

### document stacktrace rule [in_progress, low]
file: [document-stacktrace-rule.md](document-stacktrace-rule.md)

`InterfaceLogMapper.stackTrace()` ORs class and method values, so a class-level `stackTrace = true` cannot be turned off per method. Confirm whether intended, then document it. From audit.md, Findings.