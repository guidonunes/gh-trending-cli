# Trending Repos

A Java 21 command-line project for discovering recently created public GitHub repositories, ranked by total stars.

**Status** · Planning complete. This starter contains documentation only. The CLI will become runnable as you work through the roadmap.

## Start the first lesson

Use the directory containing this README and `AGENTS.md` as the repository root. If you want version control and this is a new directory, run `git init` there. Open Codex in that directory and enter the following prompt.

> Start Phase 1. Follow AGENTS.md in guided mode. Show the phase outline and Step 1.1 only. I'll run the commands and write the code myself.

The first step checks your local tools. You will need a JDK 21 and Maven to bootstrap the Maven Wrapper. Once the wrapper is in place, use `./mvnw` on Ubuntu.

Reply **Next** after completing a step, or paste the error to troubleshoot it. Tick completed items in [the roadmap](docs/ROADMAP.md) yourself. In a new session, say **Resume**. If you prefer to keep the checklist unchanged, specify the exact step instead.

## Planned usage

After packaging and installation in Phase 9, these commands will be available.

```bash
trending-repos
trending-repos --duration month --limit 20
trending-repos --help
```

The first command will show up to ten repositories created in the last week. The second will show up to twenty created in the last month. Both use current star totals. Public search requires no token.

## Project guide

| File | Purpose |
| --- | --- |
| [AGENTS.md](AGENTS.md) | Teaching pace, manual edits and review rules |
| [Project](docs/PROJECT.md) | CLI behavior, examples and error handling |
| [Architecture](docs/ARCHITECTURE.md) | Components, request flow and test boundaries |
| [Roadmap](docs/ROADMAP.md) | Lessons, progress and acceptance criteria |
| [Decisions](docs/DECISIONS.md) | Rationale and trade-offs behind the design |
