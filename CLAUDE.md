# CLAUDE.md

Project instructions are shared with GitHub Copilot. The files below are the
single source of truth — edit them, not this file, when project rules change.

@.github/copilot-instructions.md

## File-type rules

These also apply to Copilot through their `applyTo` globs.

- Java sources (`**/*.java`): @.github/instructions/java.instructions.md
- Tests (`**/*Test.java`): @.github/instructions/test.instructions.md

## Claude Code specifics

- Skills: `.claude/skills/` (auto-discovered). Prefer the matching skill over ad-hoc process.
- Subagents: `.claude/agents/` — `code-reviewer`, `unit-test-writer`, `bug-fixer`, `security-auditor`.
  Keep them in sync with `.github/agents/*.agent.md`.
- Build/test: `mvn test`, `mvn clean package`. Deploy locally with `sh install.sh` (restarts Tomcat 8.5; ask first).
