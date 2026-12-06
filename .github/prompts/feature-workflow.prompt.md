---
description: Gated feature workflow (Discovery → Spec → Plan → Implement → Review) using addyosmani/agent-skills, MANUAL approval between phases.
agent: agent
argument-hint: Describe the requirement, why it is needed, and who uses it
---

<!--
Shared by GitHub Copilot and Claude Code — edit only this file.
  Copilot:     /feature-workflow in Copilot Chat (agent mode)
  Claude Code: /feature-workflow <requirement> (.claude/commands/feature-workflow.md loads this file)
Claude Code: ignore the frontmatter and the ${input:...} placeholders; use the arguments passed to the command instead.
-->

# Feature Workflow (MANUAL mode)

## Request

- Requirement: ${input:requirement:What should change? One or two sentences}
- Why: ${input:why:Why is it needed / what is wrong today? (optional)}
- Extra topics to clarify: ${input:topics:Topics the interview must cover besides the defaults (optional)}

Follow the project instructions (`.github/copilot-instructions.md` / `CLAUDE.md`) for stack, commands and boundaries.

## Phases

Run the phases in order. **At the end of each phase, stop and wait.** Continue only when I reply **"Duyệt"** (or "approve"). Any other reply is feedback for the current phase: apply it and ask again.

### Phase 1 — Discovery (skill: `interview-me`)

1. Inspect the code and configuration relevant to the requirement **before asking anything**. Report the current behavior as a short table (URL/class → current behavior → problem), with file links.
2. State a one-sentence hypothesis with a confidence number, and say what is still missing.
3. Ask **one question at a time**, each with your guess and the reasoning behind it. Default topics, plus any extra topics above:
   - who uses it, which roles exist, who may do what;
   - what is in scope vs. explicitly out of scope;
   - main flow and what happens before/after it (redirects, messages, return paths);
   - edge cases and error behavior;
   - data and schema changes, migration of existing data;
   - security risks — apply `security-and-hardening` (input validation, authN/authZ, session, injection, XSS, open redirect, secrets);
   - non-functional limits (timeouts, retention, performance) with concrete numbers;
   - compatibility with existing pages, URLs, data and tests.
4. When a topic needs background knowledge, explain the common industry practice briefly, then re-ask.
5. Finish with a restated intent: Outcome / Users & roles / Behavior / Constraints / Delivery steps / Out of scope / My assumptions. **Gate: wait for "Duyệt".**

### Phase 2 — Spec (skill: `spec-driven-development`)

- Write `spec/SPEC-<feature>.md` (Objective, detailed requirements, proposed approach, tech constraints, commands, structure, code style, testing strategy, boundaries, testable success criteria per delivery step, out of scope, open questions).
- Surface technical constraints found in the code (framework/API versions) and how the spec handles them without upgrading dependencies.
- Summarize, list open questions. **Gate.**

### Phase 3 — Plan (skill: `planning-and-task-breakdown`)

- Write `tasks/plan.md` (components, order, risks, checkpoints) and `tasks/todo.md` (tasks with Acceptance / Verify / Files, at most ~5 files each).
- **Gate.**

### Phase 4 — Implement (skills: `incremental-implementation`, `test-driven-development`)

- One task per approval: failing test first → minimal code → `mvn test` → `mvn clean package`.
- Show the diff summary and test output, then propose a commit for that task only. **Gate after every task.**

### Phase 5 — Review (agents: `code-reviewer`, `security-auditor`)

- Review the full change against the spec's success criteria; list findings by severity. **Gate** before any fix, push or PR.

## Rules

- Phases 1–3: **do not change source code, configuration or the database.** Only create/edit files under `spec/` and `tasks/`. No commits.
- Ask first before: any schema change, new or upgraded dependency, running `install.sh`, or any change outside the approved spec.
- Never: commit secrets, remove or skip failing tests, skip verification.
- Language: questions, summaries and documents in **Vietnamese**; code, identifiers and commit messages in English.
- Keep every message short enough to read in one screen; put long material in the documents.
