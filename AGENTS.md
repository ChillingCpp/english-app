# AGENTS.md — english-app vocabulary pipeline

## What this is
Data-generation pipeline building `dataset/vocabulary.sqlite` from `words.txt` + `dictionary/words2.txt`, using `dataset/dictionary.db` (gitignored source of Vietnamese meanings). Not an app; `main.py` is a one-off PDF→markdown converter.
Spec authority: `Content Generation Task Specification.md` is the guide, but user chat instructions (`prompt_history.md`, Prompt 1) override it on conflict.

From 2026-10 the repo also contains the **Android backend phase** (section below); the pipeline in the rest of this file remains the authoritative generator of `dataset/vocabulary.sqlite` — this pipeline state must not be deleted when updating this file.

## Backend phase (Android app) — PLANNING ONLY, decided in chat 2026-10-20
- User decision: **"Spec android offline, A + kotlin"** — backend embedded in the app as domain/repository layers (not a separate HTTP server; not a standalone core library). Stack: **Kotlin + Room/SQLite**, fully offline.
- Governing spec: `English Learning App — Implementation Specification.md`.
- Detailed design doc: `docs/backend-design.md` — two-DB split (`dictionary.db` read-only asset + `learning.db` Room), service contracts (DictionaryRepository, ReviewService, AnswerEvaluatorService, SrsScheduler — SM-2 behind interface), learning schema (per-sense `learning_state`, append-only `review_history`), content-update/versioning flow (`db_metadata(dictionary_version)` on the pipeline side; backup-safety contract for learning data).
- Status: no Android code has been written. Do not start coding without user confirmation. Unresolved design questions enumerated in `docs/backend-design.md` §10 must be resolved with the user first.
- Pipeline ↔ app integrity rule: do not touch `dataset/vocabulary.sqlite` schema while the app design depends on it unless the change is agreed in chat (`db_metadata` table has been approved in chat 2026-11-25 and added to `create_vocabulary_db.py` + `import_to_db.py`; the 3 FK indexes on `senses`, `examples`, `accepted_answers` already exist).

## Current handoff snapshot (2026-12-07) — READ `docs/PROJECT_STATUS_AND_HANDOFF.md`
- Detailed status report & step-by-step agent handoff manual: **`docs/PROJECT_STATUS_AND_HANDOFF.md`** (note: its 2026-11-25 numbers are superseded by this section).
- `batch_input/batch_01..67.json` is 100% clean (**4,966 words, 24,647 senses**, 0 conflicts, 0 empty contexts).
- `batch_output/batch_01..40.json` (**40/67 batches**, 3,000 words, 17,391 senses, 32,231 natural examples, 6,408 `accepted_answers`) are **complete & verified with 0 errors and 0 templates** (batches 39–40 audited 2026-12-07: answer-in-sentence, blank/restore, no leak, no duplicate sentence → 0 errors).
- `batch_output/batch_41..66.json` (**26/67 batches**, 1,950 words, 7,184 senses) still hold **old pre-rework fake templates** (`Please remember <word>.`, `Regular exercise helps <word> good health.`, etc.), have **sense counts that do NOT match `batch_input/`**, and must be regenerated fresh from `batch_input/batch_41..66.json` (never seed from old output).
- `batch_output/batch_67.json` **regenerated 2026-12-08** with the new chunk workflow: 16 words, 72 senses, 102 examples, 0 validation errors; 4 senses flagged in `review_flags.json` (`warming|1`, `vibrant|1`, `vibrant|2`, `widow|3` — archaic/duplicate glosses) → those words become `needs_review` on import. This is the pilot that proves the B2 tooling; **41/67 batches now done**.
- `dataset/vocabulary.sqlite` has **not yet been rebuilt** — wait until `batch_41..66` are regenerated, then run `py create_vocabulary_db.py && py import_to_db.py` (`VOCAB_DICT_VERSION=2`) and verify 0 errors.
- Example generation has **no API generator**: an agent writes chunk parts (B2 tooling, see below). `prompts/GEN_EXAMPLES_BRIEF.md` is the agent instruction sheet.

## Example generation workflow (chunk → part → merge → validate)
1. `py make_gen_chunks.py --batches 41-66 --chunk-size 24` → `gen_input/batch_NN/chunk_MM.json` + `manifest.json` (gitignored).
2. Agent reads one chunk and writes `gen_parts/batch_NN/chunk_MM.json` exactly per `prompts/GEN_EXAMPLES_BRIEF.md` (`key = "word|sense_index"`, `{"key", "examples"}` items).
3. `py merge_gen_examples.py --part gen_parts/batch_NN/chunk_MM.json` — fast self-check, must print `errors=0`.
4. `py merge_gen_examples.py --batches NN` — revalidates every part, **refuses to write an incomplete batch**, then writes `batch_output/batch_NN.json` (input fields copied verbatim, only `examples` added).
5. `py validate_batches.py --batches NN` — must report 0 errors.
- A sense whose Vietnamese gloss cannot be illustrated naturally (archaic/wrong gloss, duplicate of another sense) is **not** faked: write `{"key": "...", "review": "reason"}` instead of `examples`. Merge records it in `review_flags.json`; `validate_batches.py` then treats the missing examples as a warning, and `import_to_db.py` marks the word `needs_review`.
- Never hand-edit `batch_output/` and never merge senses: the validator enforces exact sense counts.

## Running scripts
- Windows + PowerShell. Invoke Python as `py` (e.g. `py import_to_db.py`).
- Any script printing Vietnamese must first set `sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')`, or it crashes on cp1252 (`UnicodeEncodeError`).
- No build/lint/test framework. Validate batch content with `py validate_batches.py`:
  - `py validate_batches.py` — audit all 67 batches; `--batches 41-67`; `--details 5` to print the first errors; `--no-report` to skip the JSON.
  - Exit code 0 = clean, 1 = blocking errors. Writes `validation_report.json` (gitignored).
  - Rules live in **`batch_validation.py`** and are shared with `import_to_db.py`; never copy the rules into another script.

## Pipeline order
1. `query_meanings.py` → `tmp` (strip trailing sense numbers like `do1` before lookup; dedupe lookups via set).
2. Manual review of `tmp` with the Read tool — no Python for judgment calls → `sus.json`, `add_meaning.json`.
3. `build_words_data.py` → `words_data.json`.
4. `make_ctx_chunks.py` → `ctx_input/` → 3 independent context runs → `ctx_parts/runN/` → `merge_ctx_runs.py` → `context_tmp(1..3)`.
5. `finalize_contexts.py` → `contexts_final.json` + `ctx_conflicts.json` (conflicts need manual judgment).
6. `make_batch_inputs.py` → `batch_input/` → example-generation agents → `batch_output/` → `import_to_db.py` → `dataset/vocabulary.sqlite` (+ `import_report.json`).

## Data contracts
- `sus.json`: `[{word, meaning, "từ loại"}]` — `meaning` must match the `tmp` text exactly.
- `add_meaning.json`: `[{word, meaning, "từ loại", "ngữ cảnh"}]`.
- Agent context output is index-based TSV: `word<TAB>meaning_index<TAB>label1, label2` (1-based into that chunk's `meanings` array). Never key on meaning text: 70 same-text senses differ only by pos, and merge unions their labels.
- Batch JSON schema: see the `import_to_db.py` docstring. The importer is idempotent (matches on word / `meaning_vi` / sentence); env overrides are `VOCAB_DB`, `VOCAB_BATCH_DIR`, `VOCAB_REPORT`.
- `tmp` has CRLF line endings — `$`-anchored grep patterns silently fail on it.

## Hard constraints (from user)
- `words.txt` must stay ≥ 3000 lines, `dictionary/words2.txt` ≥ 2000 lines. Never drop lines.
- Keep sense suffixes (`do1`/`do2`, `can1`) and same-spelling words with different meanings.
- Never invent CEFR levels, sources, or synonyms. Absence in `cefr_map.json` means unknown, not a guess.

## Known gotchas
- `ctx_missing.json` logic was fixed (it tested tuple `(word, meaning)` against a `{word: {meaning: …}}` dict, producing 26,036 false positives). If it ever reports mass `not in any run` again, re-check that membership test before trusting the file.
- All 3 context runs now cover 25,966/25,966 meanings. Merge unions labels across runs.
- Delete test artifacts before final import: `test_batch/`, `test_report.json`, `dataset/test_vocab.sqlite`.
