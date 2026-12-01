---
name: maintain-knowledge-base
description: Use for every creation, edit, rename, or deletion of AGENTS.md and feature Memory.md or technical.md files in this URL shortener project.
---

# Maintain the project knowledge base

Read AGENTS.md, the affected feature pair, and the relevant source or user decision before writing. For initial creation, use the formats below. Preserve unrelated edits.

## Document formats

- AGENTS.md starts with a project title, then the level-two headings Project context, Feature index, SQL migrations, Code structure and style, and Maintenance. Link each feature's two files and identify this skill as the exclusive maintenance workflow.
- Use one lowercase hyphenated feature directory under `knowledge base/`. Memory.md starts with the feature name and has level-two headings Status, Decisions, and Next step. Distinguish agreed behavior from proposals.
- technical.md starts with the feature name and has level-two headings Current implementation, Proposed design, and Verification. Give concrete paths, contracts, dependencies, failure behavior, and observable checks where relevant. Record test results only when observed.

## Apply a change

Create both feature documents together and add their links to the index. For edits, update the affected sections and reconcile any dependent facts in the companion document and index. For a rename, move both files and repair links. Delete only the requested scope. When retiring a whole feature, remove its pair and index entry together. If a request to delete a single file conflicts with keeping the pair, clarify the intended end state before deleting.

Reread changed documents. Verify heading order, exact filename case, feature pairs, and every local index link. Check the diff for unrelated changes.
