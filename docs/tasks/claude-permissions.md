---
id: claude-permissions
status: in_progress
priority: high
kind: task
branch: task/claude-permissions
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

base: up to date (branch cut from master, no move since).
review: skipped — the branch commits a settings file only (`.claude/settings.json`), no code, so there is no code diff for a reviewer to read. Checked by hand instead: the JSON parses, and the diff adds only the allow entries and plugin flags listed below.

## How to review

1. `git diff master...task/claude-permissions -- .claude/settings.json` — expect exactly these additions:
   * `permissions.allow`: `Bash(git:*)`, `Bash(gh:*)`, `Read(./**)`, `Write(./**)`.
   * `enabledPlugins`: `task@task-plugin`, `caveman@caveman`, `ponytail@ponytail`, `dark-factory@dark-factory-plugin`, `context-plugin@context-plugin`, each `true`; `superpowers@claude-plugins-official` kept.
2. `Get-Content .claude/settings.json -Raw | ConvertFrom-Json` on the branch — expect no error. Run from the branch (already checked out after this step, or after `git checkout task/claude-permissions`).
3. Not run: the `Stop` hook (`mvn -q compile`) and any Maven build, since no Java changed.

Decision for you: `context-plugin@context-plugin` had no value in the backlog entry. It is set to `true` here; flip it on the branch if it should stay off.

## Request not opened

Branch `task/claude-permissions` is committed and not pushed. Opening the request now would make its diff against `origin/master` carry 8 unpushed `master` commits (backlog and state files), not only the settings change. Waiting on a human to push `master` first; the task stays at `in_progress` until the request is opened.
