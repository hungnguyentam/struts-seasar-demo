---
description: Gated feature workflow (Discovery → Spec → Plan → Implement → Review), MANUAL approval between phases. Shared with Copilot.
argument-hint: <requirement> [— why] [— extra topics]
---

Requirement from the user (use it in place of the `${input:...}` placeholders, and ignore the frontmatter of the included file):

$ARGUMENTS

Follow this workflow exactly:

@.github/prompts/feature-workflow.prompt.md
