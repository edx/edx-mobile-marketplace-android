---
name: graphify
description: Answers questions about this repository's architecture, symbols, and file relationships using the generated knowledge graph in graphify-out/. Use when asked how classes or modules connect, where a symbol is used, or to trace a feature through the codebase.
---

# Graphify knowledge graph

The graph lives in `graphify-out/` (`GRAPH_REPORT.md`, `graph.json`, `graph.html`). It is generated and can be rebuilt with `graphify update .`. It covers code only. XML layouts, resources, `.pro`, and `.ttf` files are not included.

## Workflow

1. Check freshness: run `git rev-parse --short HEAD` and compare it with the commit shown in `graphify-out/GRAPH_REPORT.md` ("Built from commit"). If they differ after large changes, run `graphify update .`.
2. Query by exact symbol name. Natural-language questions often return "No matching nodes found".
   - `graphify query "CourseContainerViewModel" --budget 2000`
   - `graphify explain "CourseInteractor"`
3. Trace a connection between two symbols: `graphify path "AppRouter" "CourseInteractor"`.
4. Raise `--budget` if output is truncated.
5. Confirm the answer against the source files before editing code.

## Notes

- Hub nodes (most connected) are listed in `Documentation/ARCHITECTURE.md`.
- Treat `GRAPH_REPORT.md` as a navigation aid. Verify specifics in code.
