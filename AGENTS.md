# Project guidance

This repository contains the QLSV Android Studio application. App source code is Java; Gradle build scripts use Kotlin DSL. Use the teacher-provided API contract and technical specification as the authority for endpoints and role permissions.

## Project state and handoff

Before changing the app, read `README.md`, `docs/README.md`, and `docs/PROJECT_PLAN.md`. Use the plan's current focus, dependencies, and acceptance criteria to choose work. When a subsprint starts, finishes, or becomes blocked, update its status, evidence, next step, and the overall sprint status in that file during the same task. Mark work complete only after its stated verification succeeds.

## Agent skills

### Issue tracker

Track issues and specs in GitHub Issues for `nguyenhai2510/assigment-android`. See `docs/agents/issue-tracker.md`.

### Triage labels

Use the five canonical triage labels. See `docs/agents/triage-labels.md`.

### Domain docs

Use a single-context glossary at the repository root and architecture decisions in `docs/adr/` when those documents exist. See `docs/agents/domain.md`.

### UI/UX

For Android screen design, interaction, accessibility, or visual review, read `.agents/skills/ui-ux-pro-max/SKILL.md` and use its local search scripts. Apply guidance to this project's Java/XML UI and Pixel 5 prototype.

## Requirements and design

For a feature or role change, follow docs/SPEC_DRIVEN_WORKFLOW.md: update docs/SRD.md, docs/SDD.md, API contract, code, verification evidence and sprint status as applicable. Read docs/CONTINUATION.md when taking over from another session. Keep mock, API-live and device-live evidence distinct.
