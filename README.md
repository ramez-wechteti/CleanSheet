# CleanSheet

CleanSheet turns a finished football match into a recap and story cards, and marks a claim as publishable only after checking it against match data. The name comes from the football term for a match with no goals conceded: here, a draft with no wrong facts.

**Status:** in development. Started December 2026, planned as 8 modules over 12 weeks.

## The problem

LLMs write fluent text but invent scores, minutes and quotes. For a publisher, one wrong fact is costly. CleanSheet separates writing from verifying: every claim in a story is traced to a source or flagged for an editor.

## Planned architecture

| Module | What it is | Stack |
| --- | --- | --- |
| M1 | Match data service with a REST API | Spring Boot, PostgreSQL |
| M2 | Fact extractor: text to structured claims | Python, Pydantic, LLM |
| M3 | Cited Q&A over match data (RAG) | FastAPI, pgvector, Hugging Face models |
| M4 | Evaluation harness with a CI quality gate | pytest, Ragas or DeepEval |
| M5 | Press-conference audio to linked transcripts | Whisper, NER |
| M6 | Write and fact-check agents | LangGraph |
| M7 | Tracing, metrics, caching, model routing | Langfuse, Prometheus, Grafana |
| M8 | Review UI and full integration | Angular, Docker Compose |

The full plan, with acceptance scenarios for each module, is in [docs/plan](docs/plan/).

## Progress

- [ ] M1 Match Data Service
- [ ] M2 Fact Extractor
- [ ] M3 Cited Q&A (RAG)
- [ ] M4 Evaluation Harness
- [ ] M5 Press Conference Processor
- [ ] M6 Write and Fact-Check Agents
- [ ] M7 LLMOps Layer
- [ ] M8 Review UI and Integration

## Data and credits

Match data comes from [StatsBomb Open Data](https://github.com/statsbomb/open-data). StatsBomb requires attribution: this project uses StatsBomb data and credits them as the source. Check their user agreement before publishing anything built on it.

## Author

Ramez Wechteti, software engineer (DevOps background), based in Tunis.

- GitHub: https://github.com/ramez-wechteti
- LinkedIn: https://www.linkedin.com/in/ramez-wechteti