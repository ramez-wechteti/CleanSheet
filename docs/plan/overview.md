# CleanSheet: project plan

Dec 19, 2026 · @Ramez

## What CleanSheet is

CleanSheet is an AI engineering portfolio project that turns a finished football match into a recap and a set of story cards, and refuses to mark any claim as publishable until it has been checked against match data. The name comes from the football term for a match with no goals conceded: here, a draft with no wrong facts.

### The problem

Sports and media teams have more raw material than editors can process: structured event data, news, PDF match reports and press-conference audio. Plain LLM tools write fluent text but invent scores, minutes and quotes, and one wrong score damages a publisher’s credibility. CleanSheet separates writing from verifying, so every sentence is traceable to a source.

### What you prove by building it

- You can ship a real multi-service system: a Spring Boot data service, Python AI services, a database with vector search, an Angular review UI, containers and CI.
- You can build retrieval (RAG), multi-agent orchestration and LLM evaluation, and show measured results instead of claims.
- You can run it like production software: tracing, cost and latency dashboards, caching, model routing and failure handling.

### Scope

- In scope: finished matches from open data, one editor, English output, text plus optional audio summary.
- Out of scope: live matches, public hosting for real users, video analysis, languages other than English.

### How the plan is organised

The project is split into 8 mini projects (M1 to M8). Each one teaches one topic and one stack, works and is tested on its own, and produces something a later module consumes. Order runs from the most familiar to you (a Spring Boot REST service) to the newest (agents and LLMOps). Section 3 shows how they connect, section 4 gives the calendar, and sections 5 to 12 detail each module.

## What it does: the end product

On the last day of week 12, CleanSheet is a web application plus backend that takes a finished match and gives an editor a verified, ready-to-review story, with the source of every fact one click away.

### The editor’s flow

1. The editor opens the web UI and picks a match.
2. CleanSheet generates a match recap and a sequence of story cards (for example: final score, key moments, standout player, what the coach said, what comes next).
3. Each sentence is split into claims. Every claim shows its source: a database row, a news article, or a timestamp in a press-conference transcript.
4. Claims that could not be verified are highlighted. The editor approves, edits or rejects, and exports the result as JSON (optionally with an audio version).
5. Every edit is saved and becomes a new test case for the evaluation suite.

### What exists behind the screen

| Capability | Built in |
| --- | --- |
| Match, event, player and document data with a REST API | M1 |
| Turning free text into structured claims | M2 |
| Search that finds the right evidence, with citations | M3 |
| Automated quality tests that block regressions | M4 |
| Audio turned into searchable, entity-linked text | M5 |
| Planner, writer and fact-checker agents | M6 |
| Tracing, cost and latency dashboards, caching, routing | M7 |
| Review UI, full integration, demo | M8 |

### What you hand to a recruiter

- A GitHub repository that starts with one command (`docker compose up`).
- A README with an architecture diagram, an evaluation table (for example, faithfulness before and after adding the fact-checker) and a failure analysis.
- A 2-minute demo video of the editor flow.
- Eight smaller finished projects, each usable as its own post or interview story.

## Architecture and how the modules link

*Diagram: M1 to M5 feed the agents in M6; M4 measures them and M7 watches them (CleanSheet architecture · 8 modules in 5 layers)*

Data flows upward: M1 holds the facts, M2, M3 and M5 turn them and new sources into claims, evidence and transcripts, and M6 combines them into a verified story shown in M8. M5 also writes transcripts back to M1, and M6’s verifier queries M1 directly. The dashed bands cut across everything: M7 observes every service and M4 measures M3 and M6.

### Three rules that keep the pieces compatible

1. **One repository, one folder per module.**

```
cleansheet/
  contracts/        shared schemas: Claim, Chunk, Story (Pydantic) and the M1 OpenAPI spec
  m1-data-service/  Spring Boot
  m2-extractor/
  m3-rag/
  m4-evals/
  m5-audio/
  m6-agents/
  m7-ops/           Prometheus, Grafana, Langfuse config
  m8-ui/            Angular
  docker-compose.yml
  Makefile
```

2. **Shared contracts.** The `Claim` schema (M2) is what the verifier (M6) consumes. The OpenAPI file from M1 is the contract between Java and Python: Python clients are generated from it, so a schema change fails at build time, not at runtime.
3. **Each module ships on its own.** Every module has its own README, tests, a working demo and acceptance scenarios. Integration in M6 and M8 only wires finished pieces together.

### What each module hands to the next

| Module | Produces | Consumed by |
| --- | --- | --- |
| M1 | Matches, events, players, aliases, documents; OpenAPI spec | M2, M3, M5, M6, M8 |
| M2 | Claim schema, extractor, 20 test texts with planted errors | M4, M6 |
| M3 | `/search` and `/ask` with citations | M4, M6 |
| M4 | Golden set, metrics runner, CI gate | M5 (name accuracy), M6, M7 |
| M5 | Transcripts with linked entities | M3 (as documents), M6 (quote checks) |
| M6 | Story JSON with claim verdicts and evidence | M7, M8 |
| M7 | Traces, dashboards, cache, routing config | M4 (cost, latency), M8 (trace links) |
| M8 | Review UI, feedback log, release | M4 (new test cases) |

## Calendar

*Chart: Twelve weeks, easiest to hardest, ending in a v1.0 release on Mar 14 (12-week calendar · 8 modules and the v1.0 release)*

The plan assumes about 10 to 12 hours a week. Foundations come first (weeks 1 to 3), the new concepts in the middle (weeks 4 to 8), agents and operations last (weeks 9 to 11), and week 12 is for the UI, integration and demo.

### Week by week

| Week | Dates | Focus | Checkpoint |
| --- | --- | --- | --- |
| 1 | Dec 21 to Dec 27 | M1: read the data, schema, ingestion | Data loads twice with no duplicates |
| 2 | Dec 28 to Jan 3 | M1: REST API, tests, Docker, CI | All 7 M1 scenarios pass |
| 3 | Jan 4 to Jan 10 | M2: claims schema, extractor, 20 test texts | Precision and recall measured |
| 4 | Jan 11 to Jan 17 | M3: embeddings, pgvector, chunking, hybrid search | Search returns right chunks |
| 5 | Jan 18 to Jan 24 | M3: reranker, cited answers, API | Citation integrity check passes |
| 6 | Jan 25 to Jan 31 | M4: golden set, rule-based metrics | `make eval` runs end to end |
| 7 | Feb 1 to Feb 7 | M4: judge calibration, ablations, CI gate | Ablation table in README |
| 8 | Feb 8 to Feb 14 | M5: transcription, NER, entity linking | Word error rate reported |
| 9 | Feb 15 to Feb 21 | M6: LangGraph, researcher, writer, verifier | Planted score error is caught |
| 10 | Feb 22 to Feb 28 | M6: repair loop, story-level evaluation | Graph beats naive baseline on faithfulness |
| 11 | Mar 1 to Mar 7 | M7: tracing, dashboards, cache, routing, failure tests | Trace for every story |
| 12 | Mar 8 to Mar 14 | M8: UI, integration, README, demo, v1.0 tag | Clone to verified story in under 10 minutes |

### Buffer

If a module needs more time, take it from the fallback list in the last section instead of moving the end date. Dates after week 12 are not planned; use them as slack.

### Data and licence reminders

- Credit StatsBomb as their open data agreement requires.
- Check the licence of every model and text you use; attribute Wikipedia text under its licence.
- Do not scrape broadcast footage or paywalled reports into the repository.
