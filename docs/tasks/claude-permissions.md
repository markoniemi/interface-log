---
id: claude-permissions
status: in_review
priority: high
kind: task
branch: task/claude-permissions
pr: https://github.com/markoniemi/interface-log/pull/1
---

# Description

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

## AI review

base: main moved, merged af4b682 (master was ahead with the task file commits; clean merge).
review: skipped — the branch commits a settings file only (`.claude/settings.json`), no code, so there is no code diff for a reviewer to read. Checked by hand instead: the JSON parses, and the diff adds only the allow entries and plugin flags listed below.

## How to review

1. `git diff master...task/claude-permissions -- .claude/settings.json` — expect exactly these additions:
   * `permissions.allow`: `Bash(git:*)`, `Bash(gh:*)`, `Read(./**)`, `Write(./**)`.
   * `enabledPlugins`: `task@task-plugin`, `caveman@caveman`, `ponytail@ponytail`, `dark-factory@dark-factory-plugin`, `context-plugin@context-plugin`, each `true`; `superpowers@claude-plugins-official` kept.
2. `Get-Content .claude/settings.json -Raw | ConvertFrom-Json` on the branch — expect no error.
3. Not run: the `Stop` hook (`mvn -q compile`) and any Maven build, since no Java changed.

Decision for you: `context-plugin@context-plugin` had no value in the backlog entry. It is set to `true` here; flip it on the branch if it should stay off.

## Request

Opened: https://github.com/markoniemi/interface-log/pull/1, after `master` was pushed. Checks: GitHub `build` pass, Azure `markoniemi.interface-log` pass.
