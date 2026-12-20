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