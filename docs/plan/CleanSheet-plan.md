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

## M1: Match Data Service (weeks 1 and 2, Dec 21 to Jan 3)

M1 is a Spring Boot service that loads open football data into PostgreSQL and serves it over a documented REST API; it becomes the source of truth that the fact-checker later verifies against.

### Goal and why it comes first

It is the module closest to your current skills, so it gives you a confident first win while you learn the data. It also sets decisions that every later module depends on: the database schema, stable IDs for players and teams, and the API contract.

### Stack

| Layer | Tool | Why |
| --- | --- | --- |
| Language and framework | Java 21, Spring Boot 3 | Your strongest stack |
| Persistence | Spring Data JPA, PostgreSQL 16 | Relational data plus a JSONB column for event details |
| Migrations | Flyway | Versioned, repeatable schema |
| API docs | springdoc-openapi | Generates the OpenAPI spec that Python clients are built from in M2 |
| Tests | JUnit 5, Testcontainers | Integration tests against a real Postgres |
| Ops | Docker Compose, GitHub Actions, Actuator | Same toolchain you already use |

### Data source

StatsBomb open data on GitHub: JSON files for competitions, matches, events and lineups. It is files, not an API, so you download and parse them. Read their user agreement first: it requires crediting StatsBomb in your README and demo. Pick one competition (the 2018 World Cup is a good start) and load 40 to 60 matches. A second source, such as TheSportsDB, is optional and only worth adding in week 2 if you have time.

### Build steps

1. **Days 1 to 2: read the data.** Open `competitions.json`, one matches file and one events file. Note the nested fields (type, team, player, location, and a type-specific object such as `shot`). Write down which fields you will turn into columns and which stay in a JSONB `details` column.
2. **Days 3 to 4: schema and migrations.** Tables: `competition`, `season`, `team`, `player`, `player_alias`, `match`, `lineup_entry`, `event`, `document`. Give players and teams your own internal IDs and keep the source ID in a unique column. Add `player_alias` now, because M5 will link spoken names such as “M. Salah” to one player.
3. **Days 5 to 7: ingestion.** An `ApplicationRunner` or an admin endpoint reads the files and upserts them. Running it twice must not create duplicates (unique constraints plus upserts). Log counts per run.
4. **Days 8 to 10: REST API.** Endpoints below, with pagination, filtering and validation errors that return a clear JSON body.
5. **Days 11 to 12: tests and ops.** Testcontainers tests for ingestion and every endpoint, Actuator health, a Dockerfile, Docker Compose with Postgres, and a CI workflow that builds and tests on every push.
6. **Days 13 to 14: polish.** Export the OpenAPI spec to the repository, write the README (setup, schema diagram, endpoint examples) and record what surprised you.

### API surface

| Endpoint | Purpose |
| --- | --- |
| `GET /api/matches` | List matches; filter by competition, season, team, date; paginated |
| `GET /api/matches/{id}` | One match with teams, score, lineups |
| `GET /api/matches/{id}/events` | Events; filter by type, period, minute range, team, player |
| `GET /api/players?search=` | Search players by name or alias |
| `POST /api/players/{id}/aliases` | Add a name variant |
| `POST /api/documents` and `GET /api/documents?matchId=` | Store and list news articles and transcripts that M3 will index |

### Acceptance scenarios

1. **Clean start.** Given an empty machine with Docker, when you run `docker compose up` and trigger the ingestion, then at least 40 matches and all their events are loaded and the health endpoint reports UP.
2. **Known match is correct.** Given the 2018 World Cup final is loaded, when you call `GET /api/matches/{id}`, then the score is France 4, Croatia 2 and both lineups are present; when you call the events endpoint for Shot events with outcome Goal plus the own-goal events, then all six goals (five shots and one own goal) are returned with correct scorers and minutes (check against a public match report).
3. **Idempotent ingestion.** Given the data is already loaded, when you run ingestion a second time, then row counts for every table are unchanged.
4. **Filtering and paging.** Given thousands of events for one match, when you request period 2 and minutes 60 to 90 with page size 20, then only matching events come back, in order, with correct page metadata.
5. **Bad input.** When you request a match that does not exist or send a malformed filter, then the API returns 404 or 400 with a JSON error, never a stack trace.
6. **Alias lookup.** Given you added the alias “Kylian M.” to a player, when you search for it, then that player is returned.
7. **CI.** A push with a failing test turns the build red; a clean push turns it green.

### Done when

All seven scenarios pass, the OpenAPI file is committed, and a stranger can run the README steps without asking you anything.

### How it plugs into the whole

- M2 and M6 call the API for ground truth (goals, cards, substitutions).
- M3 indexes event summaries built from `GET .../events` and the `document` table.
- M5 searches players and writes aliases and transcripts back.
- M8 shows match data in the UI.
- Your OpenAPI spec is the contract: Python clients are generated from it, so schema changes show up as compile-time errors instead of runtime surprises.

### Pitfalls

- Do not flatten every event field into columns; event types differ a lot. Keep common fields as columns and the rest as JSONB.
- Decide the player ID strategy before writing ingestion code; changing it later breaks every module.
- Keep timestamps and minutes in one clear unit (period plus minute plus second) so the fact-checker can compare them exactly.

### What to learn this week

JSONB in PostgreSQL, Flyway migrations, upserts with `ON CONFLICT`, Testcontainers, springdoc-openapi.

## M2: Fact Extractor (week 3, Jan 4 to Jan 10)

M2 is a Python tool that reads a piece of football text and returns structured claims as validated JSON, such as “Griezmann scored a penalty in the 38th minute”; this claim format is the shared language of the fact-checker later.

### Goal and why it comes now

This is your first contact with an LLM from code, at the smallest useful scale: one input, one structured output, easy to check by hand. You also learn why LLMs make mistakes, which motivates everything after it.

### Stack

| Layer | Tool | Why |
| --- | --- | --- |
| Language | Python 3.12, `uv` or `venv` | Required for the AI libraries in M3 to M6 |
| Schemas | Pydantic v2 | Validates the model’s JSON; the `Claim` schema becomes the shared contract |
| LLM | One hosted LLM API (Anthropic, or a free Hugging Face Inference model to start) | Structured extraction with a JSON schema |
| HF baselines | A token-classification NER model (for example `dslim/bert-base-NER`) and a zero-shot classifier (for example `facebook/bart-large-mnli`) | Compare a classic model with the LLM, and label article type |
| M1 client | `openapi-python-client` generated from the M1 spec | Typed access to match data |
| Tests | pytest | Same discipline as M1 |

### The Claim schema (define it first)

Each claim has: `claim_id`, `type` (goal, card, substitution, score, lineup, injury, quote, other), `team`, `player`, `minute` (nullable), `value` (for example the final score or the quote text), `source_span` (the exact sentence in the input), and `confidence`. Keep it small; you can extend it later, but changing a field name breaks M6.

### Build steps

1. **Days 1 to 2: environment and first call.** Set up the Python project, make one LLM call, print the answer. Then force JSON output and validate it with Pydantic; learn what happens when the model returns bad JSON (retry once with the error message).
2. **Days 3 to 4: test texts.** Build 20 texts: 10 real match summaries (public sources with a licence that allows reuse, such as Wikipedia match pages with attribution) and 10 synthetic articles generated from M1 data. In 5 of the synthetic ones, plant a known error (wrong score, wrong minute, wrong scorer) and record it in a `planted_errors.json` file. These are the seeds of the M4 and M6 test sets.
3. **Days 5 to 6: extraction and comparison.** Write the extractor, then compare each claim with M1 by hand-coded rules (does a goal by this player at this minute exist?). Run the NER baseline on the same texts and note what a classic model can and cannot do.
4. **Day 7: measure and write up.** For the 10 real texts, label the claims yourself and compute precision (how many extracted claims are real) and recall (how many real claims were extracted). Write the findings in the README.

### Acceptance scenarios

1. **Valid output always.** Given any of the 20 texts, when you run the extractor, then the result passes Pydantic validation, or the run fails with a clear error after one retry (never a silent bad result).
2. **Known sentence.** Given the text “Griezmann converted a penalty in the 38th minute to make it 2-1”, when you run it, then the output has a goal claim with player Griezmann, minute 38 and the penalty noted, and its `source_span` equals that sentence.
3. **Planted error is visible.** Given a synthetic article that says the winning goal came in minute 70 when M1 says 69, when you run extraction and the rule-based comparison, then the mismatch is reported with both values.
4. **Measured quality.** On the 10 labelled real texts, you can state precision and recall of claim extraction. A reasonable first target is at least 80 percent recall and 85 percent precision; if you land lower, the write-up explains the failure types.
5. **Comparison documented.** The README contains a short table: LLM extractor vs NER baseline, on the same texts.
6. **No match-data guessing.** When the text does not state a minute, then `minute` is null and the model does not invent one.

### Done when

The `Claim` model is committed in a shared `contracts/` folder, the 20 texts and planted-error file exist, and the measurements are in the README.

### How it plugs into the whole

- M6’s fact-checker runs this extractor on every draft, then checks each claim against M1.
- The 20 texts and labels seed the M4 test set.
- The M1 client you generate here is reused by M3, M5 and M6.

### Pitfalls

- Do not trust a pretty answer: always compare with M1. That habit is the whole project.
- Keep prompts in files, not strings in code; M7 will version them.
- Free hosted models rate-limit quickly; cache every response to disk while developing.

### What to learn this week

Prompting for structured output, Pydantic validation, precision and recall, and why temperature 0 helps extraction.

## M3: Cited Q&A with RAG (weeks 4 and 5, Jan 11 to Jan 24)

M3 is a Python search-and-answer service: you ask a question about a match, it retrieves the best evidence from match events and documents, and the answer comes back with citations to the exact source chunks.

### Goal and why it matters

RAG (retrieval-augmented generation) means the code searches your own data first and gives only the relevant evidence to the LLM, instead of letting it answer from memory. This is the most requested skill in AI engineering job descriptions, and it is the first module that is genuinely new to you, so it gets two weeks.

### Stack

| Layer | Tool | Why |
| --- | --- | --- |
| API | FastAPI | Typed endpoints, automatic docs |
| Vector store | pgvector extension in the same Postgres as M1 (own schema `rag`) | One database to operate, SQL you already know |
| Embeddings | A Hugging Face sentence-embedding model (for example `BAAI/bge-small-en-v1.5`) through `sentence-transformers` | Feature Extraction task; runs on CPU |
| Keyword search | Postgres full-text search (`tsvector`) | BM25-style ranking with no extra service |
| Fusion | Reciprocal Rank Fusion, written by you in about 20 lines | Combines keyword and vector results |
| Reranker | A Hugging Face cross-encoder (for example `BAAI/bge-reranker-base`) | Text Ranking task; re-sorts the top results |
| LLM | The same API as M2 | Writes the answer from the evidence |

Build it in plain Python first. Add LlamaIndex only after it works, as a comparison, so you understand each step instead of hiding it in a framework.

### What gets indexed

- **Event chunks.** Turn M1 events into short readable lines (“38', France, Griezmann, penalty goal, 2-1”), grouped into windows of about 5 minutes per match.
- **Document chunks.** News articles and match reports from M1’s `document` table, split into 200 to 400 word chunks with overlap.
- Every chunk keeps metadata: `source_type`, `source_id`, `match_id`, `minute_from`, `minute_to`. Citations point to these IDs.

### Build steps

1. **Days 1 to 2: concepts and a toy.** Embed 20 sentences, store them in pgvector, query by similarity, and look at the distances. Do the same with full-text search. Notice where each one fails (exact names favour keyword search, paraphrases favour vectors).
2. **Days 3 to 5: indexing pipeline.** Pull events and documents from M1, chunk them, embed them, and store them. Make indexing idempotent and re-runnable.
3. **Days 6 to 7: hybrid retrieval.** Run keyword and vector search, fuse with RRF, return the top 20.
4. **Days 8 to 9: reranking.** Rerank the top 20 to the best 5. Save three before and after examples where the reranker fixed the order.
5. **Days 10 to 11: answer generation.** Prompt rule: answer only from the provided chunks, cite chunk IDs, and say “not enough evidence” if the chunks do not contain the answer. Validate that every cited ID exists.
6. **Days 12 to 14: API, tests, write-up.** `POST /ask` and `POST /search`, tests with a mocked LLM, Docker Compose entry, README with one diagram of the retrieval path.

### Acceptance scenarios

1. **Grounded answer.** Given the 2018 final is indexed, when you ask “Who scored in the second half?”, then the answer lists the correct scorers and minutes, and each statement cites a chunk whose text supports it.
2. **Unanswerable question.** When you ask something the data cannot answer (for example “What did the coach eat before the match?”), then the answer says there is not enough evidence and cites nothing.
3. **Citation integrity.** For 20 sample questions, every cited chunk ID exists in the index; a script checks this automatically.
4. **Hybrid beats single methods.** On a hand-made set of 10 questions, you can show at least one question that vector-only misses and keyword-only misses but hybrid answers, and one where reranking improves the top result.
5. **Match isolation.** When you ask about match A with the `match_id` filter, then no chunk from match B appears in the results.
6. **Speed.** A single question completes in about 3 seconds at the 95th percentile on your laptop, excluding LLM downtime. This is a target; record the real figure.
7. **Re-index safety.** Running indexing twice does not duplicate chunks.

### Done when

`/ask` and `/search` work end to end, scenarios 1 to 7 pass, and the README explains your chunking choices and shows the before and after reranking examples.

### How it plugs into the whole

- M4 measures this module: its retrieval and answer quality become the first numbers in the evaluation table.
- M5 adds transcripts as one more document type with no change to retrieval code.
- M6’s researcher agent calls `/search` as a tool.

### Pitfalls

- Bad chunking is the most common cause of bad RAG. Look at your chunks with your own eyes.
- Embedding models have a maximum input length; check it before chunking.
- Keep the embedding model name and version stored with each vector. Changing the model means re-embedding everything.

### What to learn this week

Embeddings and cosine similarity, pgvector indexes (HNSW vs IVFFlat), full-text search ranking, Reciprocal Rank Fusion, cross-encoders vs bi-encoders. Course 2 of your IBM certificate is a good companion if it covers RAG at this point.

## M4: Evaluation Harness (weeks 6 and 7, Jan 25 to Feb 7)

M4 is an automated test suite for AI quality: a hand-checked question set, scored metrics, an ablation table, and a CI check that fails when quality drops.

### Goal and why before agents

You cannot tell whether a change helped unless you measure. Building evaluation before agents means that when you add the writer and fact-checker in M6, you can prove they improved faithfulness instead of assuming it. This is also the strongest single item on your resume, because most portfolio projects have no measurements at all.

### Stack

| Layer | Tool | Why |
| --- | --- | --- |
| Test runner | pytest | Familiar |
| Metrics library | Ragas or DeepEval (pick one; reimplement one metric by hand to understand it) | Faithfulness, context precision and recall |
| Judge | An LLM-as-judge prompt, calibrated against your own labels | Scales labelling, but must be checked |
| Reporting | A script that writes `results.json` and a markdown table | Readable in the README |
| CI | GitHub Actions | Cheap tests on every pull request, costly tests on demand |
| Data format | YAML or JSON test cases kept in the repo | Versioned with the code |

### The golden set

Create 40 test cases (a range of 30 to 50 is fine). Each has: `question`, `match_id`, `expected_facts` (a short list such as “Mbappe scored in minute 65”), `relevant_chunk_ids` (where the answer lives), and `type` (lookup, aggregation, quote, unanswerable). Because your facts come from structured data, you can write many answers by querying M1 rather than by reading. Include 8 unanswerable questions and 5 questions with traps (two players with similar names, a score that changes during the match).

### Metrics

| Metric | Question it answers | Needs LLM? |
| --- | --- | --- |
| Recall@5 and MRR | Did retrieval put the right chunk near the top? | No |
| Fact match rate | Does the answer contain each expected fact? | No (string and number rules) |
| Faithfulness | Is every claim in the answer supported by the retrieved chunks? | Yes |
| Abstention accuracy | Does it say “not enough evidence” when it should, and only then? | No |
| Latency and cost per question | What does an answer cost? | No |

### Build steps

1. **Days 1 to 2: design.** Write the test-case schema and 10 cases by hand. Run M3 on them and look at every failure.
2. **Days 3 to 5: grow the set** to 40 cases and write the runner that calls M3 and stores raw outputs.
3. **Days 6 to 7: retrieval and rule-based metrics** (recall@5, MRR, fact match rate, abstention accuracy). These cost nothing to run.
4. **Days 8 to 9: faithfulness with a judge.** Label 20 answers yourself, run the judge on the same 20, and compute agreement. If agreement is low, rewrite the judge prompt until it is acceptable, and report the number.
5. **Days 10 to 11: ablations.** Run four configurations on the full set and report them in one table: keyword only, vector only, hybrid, hybrid plus reranker. Add a fifth if you test two embedding models.
6. **Days 12 to 14: CI gate and write-up.** Cheap metrics run on every pull request against a threshold file; the judge-based metrics run on demand or nightly to control cost. A pull request that lowers recall@5 below the threshold turns red.

### Acceptance scenarios

1. **One command.** Running `make eval` (or an equivalent single command) produces `results.json` and a markdown table for the whole set.
2. **Deterministic cheap metrics.** Running the rule-based metrics twice on the same outputs gives identical numbers.
3. **Judge is calibrated.** On your 20 hand-labelled answers, the judge agrees with you on at least 80 percent (a target; if lower, the README states the number and what you changed).
4. **Ablation table exists.** The README shows the four configurations side by side with recall@5, MRR, fact match rate and cost, and one paragraph states which configuration you keep and why.
5. **The gate works.** Given a deliberate change that breaks retrieval (for example, setting the top-k to 1), when you open a pull request, then CI fails; reverting it makes CI pass.
6. **Traps are caught.** At least one of your trap cases fails on a naive configuration and passes on the final one, with the explanation written down.
7. **Unanswerable handling.** Abstention accuracy is reported separately, because a system that never abstains can look good on everything else.

### Done when

The set, runner, metrics, ablation table and CI workflow are committed, and the README explains each metric in two sentences a non-expert can follow.

### How it plugs into the whole

- In M6 you reuse the same runner and add story-level metrics: claim-level faithfulness and unsupported-claim rate.
- In M7 you add cost and latency per case from the tracing layer.
- In M8 the editor’s corrections are written to a file that becomes new test cases.

### Pitfalls

- An LLM judge can be confidently wrong. Never report a judge number without its calibration number.
- Do not tune your prompts on the same cases you report. Keep 10 cases as a hidden validation slice.
- Keep the golden set small enough to maintain; 40 careful cases beat 400 sloppy ones.

### What to learn this week

Recall@k and MRR, faithfulness vs answer relevance, LLM-as-judge bias, inter-rater agreement, and how to read an ablation table.

## M5: Press Conference Processor (week 8, Feb 8 to Feb 14)

M5 turns an audio clip into a clean, timestamped transcript whose player and team names are linked to M1’s database records, and stores it as a searchable document.

### Goal and why it fits here

This is where you run open models yourself instead of calling an API, and where Hugging Face tasks from your screenshots (Automatic Speech Recognition, Voice Activity Detection, Token Classification, Text-to-Speech) become real code. It is placed after evaluation so you can measure it from the start.

### Stack

| Layer | Tool | Why |
| --- | --- | --- |
| Speech to text | A Whisper model through `transformers` or `faster-whisper` (start with a small model on CPU) | Automatic Speech Recognition |
| Voice activity detection | Silero VAD | Cuts silence and noise before transcription |
| Names | A token-classification NER model (for example `dslim/bert-base-NER`) | Finds person, team and place names |
| Entity linking | `rapidfuzz` fuzzy matching against M1’s player and alias tables | Maps “M. Salah” and “Mo Salah” to one record |
| Test audio | A Hugging Face Text-to-Speech model, plus your own recordings | Gives audio with a known script |
| Metric | `jiwer` for word error rate | Standard ASR measure |
| Service | FastAPI, same project layout as M3 | Reuses what you built |

### Where the audio comes from

Use only audio you are allowed to process. The safe route: write 5 short mock press-conference scripts (45 to 90 seconds each) that mention real players from your M1 data, generate the audio with a TTS model, and record 2 of them in your own voice as well. You then know the exact words spoken, which gives a true word error rate. Real, openly licensed audio can be added later.

### Build steps

1. **Days 1 to 2: transcribe one clip.** Load a Whisper model, transcribe a clip, inspect errors on names (the usual weak spot).
2. **Day 3: VAD and segmentation.** Remove silence, keep per-segment timestamps.
3. **Days 4 to 5: NER and linking.** Extract names, normalise them, match them against M1’s `GET /api/players?search=`. Use a confidence threshold: above it link automatically, below it mark “needs review” instead of guessing.
4. **Day 6: write back.** `POST /api/documents` with the transcript, segments and linked entity IDs; `POST /api/players/{id}/aliases` for newly confirmed variants.
5. **Day 7: measure.** Compute word error rate on all 5 clips, linking accuracy on the names in the scripts, and the share of names sent to review.

### Acceptance scenarios

1. **Transcript with timestamps.** Given a 60-second clip, when you run the processor, then the output has text segments with start and end times and silence is removed.
2. **Word error rate reported.** On the 5 scripted clips, you can state the word error rate from `jiwer`; on clean TTS audio a target below 10 percent is reasonable, and your own recordings will be worse, which you write down.
3. **Linking works.** Given a clip that says “Kylian Mbappe” and “Mbappe”, when processed, then both mentions link to the same player ID from M1.
4. **Unsure names are not guessed.** Given a misspelled or unknown name, when the match score is below the threshold, then the mention is flagged for review and not linked.
5. **Stored and searchable.** After processing, the transcript exists in M1’s document table, and after re-indexing M3 you can ask a question that is answered from the transcript with a citation including the timestamp.
6. **Idempotent.** Processing the same file twice does not create two documents.
7. **Failure handling.** A corrupt or empty audio file returns a clear error and does not crash the service.

### Done when

Five clips, their scripts, the measurements table and the service are committed, and M3 answers at least two questions from a transcript.

### How it plugs into the whole

- The transcript becomes one more document source for M3, with no change to retrieval code (this tests whether your M3 design is clean).
- Quote claims in M6 are verified against these transcripts.
- M1’s alias table gets better the more you use it.

### Pitfalls

- Names are where ASR fails most. Measure name accuracy separately from overall word error rate.
- Large Whisper models are slow on CPU; start small and note the speed.
- Never auto-link on a low score; a wrong link is worse than a missing one.

### What to learn this week

How Whisper works at a high level, word error rate, named entity recognition, fuzzy string matching, and confidence thresholds.

## M6: Write and Fact-Check Agents (weeks 9 and 10, Feb 15 to Feb 28)

M6 is the core of CleanSheet: a LangGraph workflow in which a planner, a researcher, a writer and a fact-checker produce a story, and any claim that fails verification is sent back for repair or flagged for the editor.

### Goal and why it is the hardest

This is where M1 to M5 combine. An agent here means an LLM given one narrow job and a few tools; multi-agent orchestration means several of them passing structured state to each other, with rules for loops and failure. It comes after evaluation so every change can be measured.

### Stack

| Layer | Tool | Why |
| --- | --- | --- |
| Orchestration | LangGraph | State graph with branches, loops, checkpoints and resume |
| Service | FastAPI (same project as M3 or a new one) | `POST /stories`, `GET /stories/{id}` |
| Tools | M1 REST client, M3 `/search`, M2 extractor | Everything you built becomes a tool |
| LLM | One strong model for writing, one cheaper model for planning and extraction | Prepares the routing work in M7 |
| Persistence | A `story` and `story_claim` table (own schema) | Stores drafts, verdicts and evidence |
| Tests | pytest with a mocked LLM | Nodes must be testable without paying for calls |

### The graph

1. **Planner** reads the match and chooses the formats (recap, cards, optional audio script).
2. **Researcher** calls M1 for structured facts and M3 for supporting text and quotes, and puts the evidence in the state.
3. **Writer** drafts using only the evidence, and tags each sentence with the evidence IDs it used.
4. **Claim extractor** (M2) splits the draft into claims.
5. **Verifier** checks every claim. Goals, cards, substitutions and scores are checked by plain code against M1 data, not by an LLM. Quotes are checked against transcript text from M3. Anything unverifiable is marked unsupported.
6. **Router** decides: if all claims are supported, finish; if unsupported claims remain and fewer than 3 rounds have run, send the failures with explanations back to the writer; otherwise finish with the story marked “needs review” and the failed claims highlighted.

The verifier being mostly deterministic code is the design decision to explain in interviews: you do not use an LLM to check an LLM when a database can answer exactly.

### The story output

A JSON document with: `recap` text, `cards` (list), `claims` (each with `text`, `type`, `verdict` of supported, contradicted or unverifiable, and `evidence` references), `status` (publishable or needs review), and `rounds` used.

### Build steps

1. **Days 1 to 2: LangGraph basics.** Build a two-node toy graph, then add a conditional loop and a round counter. Learn state, reducers and checkpointing.
2. **Days 3 to 4: researcher and writer.** Produce a first recap from evidence with no verification. Save 5 outputs as your “naive baseline”.
3. **Days 5 to 6: claim extraction and verifier.** Write one verifier function per claim type, each with unit tests using fixed M1 fixtures.
4. **Days 7 to 8: the repair loop.** Feed failures back to the writer with precise instructions (“minute 70 is wrong; the match data says 69”), cap at 3 rounds, add a clean exit.
5. **Days 9 to 10: evaluation.** Extend the M4 runner to story level on 20 matches or match segments: claim-level faithfulness, unsupported-claim rate, rounds used, cost and time. Compare against the naive baseline.
6. **Days 11 to 14: hardening and write-up.** Red-team tests with planted wrong facts, timeouts, and a graph diagram in the README.

### Acceptance scenarios

1. **Happy path.** Given a loaded match, when you call `POST /stories`, then you get a story with recap, cards and claims, and every supported claim has at least one evidence reference.
2. **Planted score error.** Given a deliberately wrong score injected into the evidence the writer sees, when the story is generated, then the verifier marks the claim contradicted, the writer corrects it in the next round, and the final story has the right score; or, if it cannot, the story is “needs review” with that claim highlighted. A wrong score is never marked publishable.
3. **Loop limit.** Given a writer prompt that keeps making the same error, then the workflow stops after 3 rounds and returns a needs-review story instead of looping forever.
4. **Quote handling.** Given a draft quote not present in any transcript, then it is marked unverifiable.
5. **Measured improvement.** On the evaluation set, claim-level faithfulness of the full graph is higher than the naive baseline, and the README table shows both numbers plus the cost increase.
6. **Resume after failure.** If the process is stopped mid-run, restarting with the same story ID continues from the last checkpoint.
7. **Testable offline.** The unit tests for the planner, router and verifier run with a mocked LLM and no network.

### Done when

The graph, verifier tests, story endpoints and the baseline-versus-graph table are committed, and one red-team test with a planted error is in CI.

### How it plugs into the whole

- It consumes M1 (facts), M2 (claims), M3 (evidence) and M5 (quotes), and is measured by M4.
- M7 wraps every node with tracing, caching and routing.
- M8 displays its output and sends editor decisions back.

### Pitfalls

- Start with the simplest possible graph and add nodes only when a measured failure justifies them. An agent system with five agents that does worse than one prompt is a common outcome.
- Return structured data between nodes, never free text.
- Log every verifier decision with the claim and the evidence used; you will need it for debugging and for the demo.

### What to learn this week

LangGraph state and conditional edges, tool calling, idempotent retries, and why deterministic checks beat LLM checks where data exists. The agents course in your IBM certificate lines up with this module.

## M7: LLMOps Layer (week 11, Mar 1 to Mar 7)

M7 adds the operations layer that makes the system production-grade: a trace for every LLM call, dashboards for cost, latency and failures, caching, model routing, versioned prompts and graceful degradation.

### Goal and why it suits you

LLMOps means applying DevOps practice to LLM applications. This is where your CI/CD, Docker and monitoring experience is a real advantage, and it is a gap in most candidates’ portfolios. It wraps M6 without changing its logic.

### Stack

| Layer | Tool | Why |
| --- | --- | --- |
| LLM tracing | Langfuse (cloud free tier to start; self-hosted later if you want, check its current setup guide) or LangSmith | See every prompt, response, token count and cost per step |
| Metrics | Spring Boot Actuator with Micrometer for M1; `prometheus-client` or an instrumentator for the Python services | One metrics format across languages |
| Dashboards | Prometheus and Grafana in Docker Compose | Familiar from DevOps work |
| Cache | Redis | Exact-match cache for LLM calls and embeddings |
| Routing config | A YAML file mapping each task to a model | Cheap model for classification and extraction, strong model for writing |
| Prompts | Prompt files in the repository with version numbers, optionally mirrored in Langfuse | Every story links to the prompt version that produced it |
| Resilience | Timeouts, retries with backoff, a circuit breaker or a simple failure counter | Keeps the system alive when the API is down |

### Build steps

1. **Days 1 to 2: tracing.** Wrap every LLM call in M2, M3 and M6 so each story has one trace ID and each node is a span. Show the trace of one story end to end.
2. **Day 3: metrics and dashboard.** Expose metrics from M1 and the Python services; build one Grafana dashboard with request rate, p50 and p95 latency, error rate, tokens and estimated cost per story.
3. **Day 4: caching.** Hash the model, prompt version and input; return stored results on a hit. Add a hit-rate metric.
4. **Day 5: routing.** Move model names out of code into the routing file. Run the M4 and M6 evaluation with two routing setups and record cost and faithfulness for each.
5. **Day 6: failure handling.** Add timeouts and retries, then deliberately break the LLM endpoint (wrong key, blocked network) and design what the system returns.
6. **Day 7: write-up.** One README page with dashboard screenshots, the routing comparison table and the failure-injection results.

### Acceptance scenarios

1. **Every story is traceable.** Given a generated story, when you open its trace ID, then you see each node, its prompt version, input, output, tokens, latency and cost.
2. **Dashboard answers real questions.** The Grafana dashboard shows p95 latency per service, error rate, cost per story and cache hit rate, with data from a run of at least 20 stories.
3. **Cache saves money.** Generating the same story twice, the second run makes no LLM calls for cached steps, and the metrics show the hit and the saved cost.
4. **Routing trade-off is measured.** A table compares “strong model everywhere” with “routed models” on cost per story and faithfulness, and states whether the cheaper setup is acceptable.
5. **Graceful failure.** Given the LLM API is unreachable, when you request a story, then the service returns within the timeout with a clear status such as “generation unavailable”, logs the error, keeps serving other endpoints, and recovers when the API returns.
6. **Prompt version is recorded.** Changing a prompt file and bumping its version produces stories whose traces show the new version, and an old story still shows the old one.
7. **No secrets in logs.** A search of logs and traces for your API key finds nothing.

### Done when

Tracing, the dashboard JSON, the cache, the routing file and the failure tests are committed, and the README has the screenshots and tables above.

### How it plugs into the whole

- M6 gains observability with minimal code changes (decorators or a callback).
- M4’s evaluation now reports cost and latency from real traces.
- M8 shows a trace link next to each story for debugging and for the demo video.

### Pitfalls

- Do not log full prompts containing sensitive data in a real product; for this project it is fine, but note the choice in the README.
- Caching with temperature above 0 can hide variance; cache only deterministic steps.
- Do not over-build dashboards. Four panels that answer real questions beat twenty that do not.

### What to learn this week

Observability basics (traces, spans, metrics), Prometheus metric types, token-based cost estimation, retry with backoff, circuit breakers, prompt versioning.

## M8: Review UI, Integration and Demo (week 12, Mar 8 to Mar 14)

M8 is an Angular review interface plus the final integration: one repository, one command to start everything, an end-to-end test, a README with results, and a demo video.

### Goal and why it is last

By now every part works on its own. This week turns them into a product a stranger can run and judge in two minutes. It also returns to your strongest skills (Angular, full-stack integration, Docker), so you finish on solid ground.

### Stack

| Layer | Tool | Why |
| --- | --- | --- |
| Frontend | Angular (current stable), TypeScript, Angular Material or a light CSS setup | Your existing stack |
| API client | Types generated from the OpenAPI specs of M1 and M6 | No hand-written DTOs |
| Backend access | The UI talks to M1 (matches) and M6 (stories); optionally through one gateway | Keep it simple: two base URLs behind a dev proxy |
| End-to-end test | Playwright | One test covers the whole flow |
| Packaging | One `docker-compose.yml` with all services, plus a `Makefile` | `docker compose up` then `make seed` |
| CI | GitHub Actions running unit tests, the M4 gate and the Playwright test | Proves the whole stack in CI |

### Screens

1. **Match list.** Filter by competition and team, pick a match, press Generate.
2. **Story review.** The recap and cards on the left, a claims panel on the right. Each claim is coloured by verdict (supported, contradicted, unverifiable). Clicking a claim opens its evidence: the database row, the article chunk or the transcript segment with its timestamp.
3. **Actions.** Approve, edit text, reject a claim, regenerate, and export JSON. A link opens the trace from M7.
4. **Feedback log.** Every edit or rejection is saved with the story ID, the original and the corrected text, so it can be turned into evaluation cases.

### Build steps

1. **Days 1 to 2: skeleton and match list** with generated API types.
2. **Days 3 to 4: story review screen** with verdict colouring and the evidence panel.
3. **Day 5: editor actions** and the feedback log endpoint (small addition to M6).
4. **Day 6: integration.** One Compose file, a seed command that loads data, indexes it and processes the sample audio, plus a Playwright test of the main flow.
5. **Day 7: presentation.** README, architecture diagram, evaluation table, failure analysis, demo video of 2 minutes, a tagged release.

### Acceptance scenarios

1. **Fresh clone works.** Given a clean machine with Docker, when you clone the repository, run `docker compose up` and `make seed`, then the UI opens and shows matches.
2. **Main flow.** When you select a match and press Generate, then a story appears with colour-coded claims, and every supported claim opens its evidence.
3. **Planted error is visible.** When you run the demo match that includes a planted wrong fact, then the claim shows as contradicted, and the story is either repaired or marked needs review. The demo video shows this moment.
4. **Editor loop.** When an editor edits a sentence and approves, then the edit is stored in the feedback log, and a script converts it into an evaluation case.
5. **Export.** The exported JSON validates against the story schema from M6.
6. **CI proves it.** The pipeline runs unit tests, the M4 quality gate and the Playwright flow, and shows green on the main branch.
7. **Honest documentation.** The README states what works, what does not, the measured numbers, the cost per story and the licences and data credits (including StatsBomb).

### Done when

A stranger can go from clone to a verified story in under 10 minutes using only the README, the demo video is linked, and the repository carries a `v1.0` tag.

### The final README checklist

- One-sentence description and the problem it solves.
- Architecture diagram (the one in section 3 of this document, polished).
- Evaluation table: naive baseline against the full system, plus the M3 ablations.
- Cost and latency per story from M7.
- Failure analysis: three cases the system still gets wrong and why.
- How to run, how to test, how to evaluate.
- Credits and licences for data and models.

### Pitfalls

- Do not start the UI before M6’s output schema is stable.
- Keep the UI small; reviewers judge the system behind it.
- Record the demo on seeded data so it works every time, and keep one live-failure moment on purpose.

### What to learn this week

Generating TypeScript clients from OpenAPI, Playwright basics, Docker Compose health checks and service ordering.

## Fallback plan, risks and resume value

If you fall behind, cut from the edges, never from the core: M1, M3, M4 and M6 are the story, and everything else can shrink.

### What to cut, in order

1. Text-to-speech audio output and any visual document retrieval (already optional).
2. M5 audio, keeping only a single transcribed clip as a demo.
3. The self-hosted and open-model parts of M7, keeping tracing and one dashboard.
4. UI polish in M8, keeping the claims panel and export.

### Risks

| Risk | Likelihood | Mitigation |
| --- | --- | --- |
| New AI concepts take longer than planned | High | Each module has a stand-alone done state; add a buffer week by cutting the list above |
| LLM API cost or rate limits | Medium | Cache every call during development, use a cheap model while building, set a monthly cap |
| Two toolchains (Java and Python) slow you down | Medium | Keep the contract in OpenAPI and generate clients; keep Python in one repository layout |
| Scope creep inside a module | High | The acceptance scenarios are the definition of done; anything else goes to a “later” list |
| Data licence or credit missed | Low | Credit StatsBomb in README and demo; use only audio and texts you may process |
| Evaluation numbers look worse than hoped | Medium | Publish them anyway with analysis; honest results with a clear explanation are more convincing than perfect ones |

### Weekly rhythm

- Days 1 to 2: learn the concept (documentation, one tutorial, the matching course lesson).
- Days 3 to 5: build the module toward its acceptance scenarios.
- Weekend: README for the module, a short note on what broke and why, and a post or commit summary. These notes become your interview stories.

### Resume bullets (fill with your own measured numbers)

- Built CleanSheet, a multi-agent LangGraph system that turns match data, news and audio into stories, with a verification agent that checks every claim against source data.
- Designed an evaluation harness (N-case golden set, retrieval and faithfulness metrics, judge calibrated against human labels) and gated CI on quality regressions.
- Raised claim-level faithfulness from X percent to Y percent by adding hybrid retrieval, reranking and a verify-and-repair loop, shown through ablations.
- Cut cost per story by Z percent with model routing and caching while keeping faithfulness within N points.
- Shipped the system with Spring Boot, Python and Angular services, Docker Compose, tracing, Prometheus and Grafana dashboards, and failure handling when the LLM API is down.

Do not publish the X, Y, Z and N figures until you have measured them; interviewers will ask how you got them.

### Data and licence reminders

- Credit StatsBomb as their open data agreement requires.
- Check the licence of every model and text you use; attribute Wikipedia text under its licence.
- Do not scrape broadcast footage or paywalled reports into the repository.
