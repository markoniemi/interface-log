---
id: aspect-log-outside-try
status: in_progress
priority: medium
kind: task
branch: task/aspect-log-outside-try
---

`InterfaceLogAspect.adviceAround`: success-path logging runs inside the `try`, so a logging failure logs twice and loses the return value. Move it out and add a test. From audit.md, Findings.
