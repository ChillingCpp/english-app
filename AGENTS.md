# AGENTS.md — english-app vocabulary pipeline

## What this is
Python data pipeline that builds `dataset/vocabulary.sqlite` from `dictionary/words.txt` (5,001 lines = Oxford 3000 + Oxford 5000; homographs kept as `live1`/`live2`, the `a, an` entry split into two lines). Vietnamese glosses come from `dataset/dictionary.db` (~179 MB, **gitignored**, must exist locally; only `query_meanings.py` reads it — later steps work from its output `tmp`). This is not the app; the DB is consumed by the Android app (see backend phase below).

Spec authority: `Content Generation Task Specification.md` is the guide, but user chat instructions (`prompt_history.md`, Prompt 1) override it on conflict.

## Current state (verified 2026-12-13)
- Pipeline complete: `py validate_batches.py` → 67 batches, 4,966 words, 24,647 batch senses, 42,818 examples, **errors=0** (590 flagged senses still have no examples in `batch_output/`).
- `dataset/vocabulary.sqlite` rebuilt 2026-12-13 with `dictionary_version=2`: **24,057 senses** (the flagged ones are omitted), 42,818 examples, 12,192 `accepted_answers`, 37,963 `sense_contexts`, 158 contexts, **1,917 `sense_aliases`** (1,261 WordNet synonyms for 784 senses, `verified=1`; plus 656 Lesk-disambiguated candidates for 403 senses, `verified=0`), 7 indexes.
- 590 senses are flagged in `review_flags.json` (archaic/wrong/duplicate glosses). The importer **omits them from the DB** (`senses_skipped_flagged: 590`), so the shipped DB has **0 senses without examples** and **0 `needs_review` words** — all 4,966 are `ready`. `import_report.json`: `invalid_count: 0`, `file_errors: 0`.
- Triage of the flags: `review_flags_triage.md` + `review_flags_triage.csv` (the original 592-flag snapshot; `legendary` was fixed by hand on 2026-12-13 → 590 remain). Product decision executed: flagged senses deleted from the DB, words keeping ≥1 good sense stay.
- Status/handoff docs: `docs/PROJECT_STATUS_AND_HANDOFF.md`; cleanup ledger: `need_remove.md` (steps 1–3 executed 2026-12-10; its remaining deletions still need user confirmation).

## Commands (Windows + PowerShell; invoke Python as `py`)
- Validate batches (the only release gate; exit 0 = clean):
  `py validate_batches.py` · `--batches 41-67` · `--details 5` · `--quiet` · `--no-report`
- Rebuild the DB from `batch_output/`:
  `$env:VOCAB_DICT_VERSION="2"; py create_vocabulary_db.py; py import_to_db.py; py build_sense_aliases.py`
- `build_sense_aliases.py` fills `sense_aliases` from WordNet (`py -m pip install wn`; `py -m wn download oewn:2023`). It must run after every rebuild because `create_vocabulary_db.py` wipes the table. Pass 1 (`verified=1`) takes only word+POS with a single synset; pass 2 (`verified=0`, `kind='synonym-disambiguated'`) runs Lesk over each sense's examples/contexts for polysemous words, requires score ≥ 3 and a ≥ 2 margin over the runner-up, and gives each synset to at most one sense per word. Pass 2 writes `sense_aliases_audit.csv` (gitignored).
- Any script that prints Vietnamese must set `sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')` first, or it dies on cp1252.

## Rebuilding the DB: two traps
- `create_vocabulary_db.py` **deletes and recreates** the DB, and defaults `dictionary_version` to `"1"` — always set `VOCAB_DICT_VERSION` when rebuilding.
- `import_to_db.py` reads `words.txt`, `dictionary/words2.txt`, `cefr_map.json` **from the current directory** and is idempotent (matches on word / `meaning_vi` / sentence). Env overrides: `VOCAB_DB`, `VOCAB_BATCH_DIR`, `VOCAB_BATCH_GLOB`, `VOCAB_REPORT`, `VOCAB_DICT_VERSION`.

## Example generation (chunk → part → merge → validate)
1. `py make_gen_chunks.py --batches 41-66 --chunk-size 24` → `gen_input/batch_NN/chunk_MM.json` (gitignored; max 48 senses/chunk).
2. Agent writes `gen_parts/batch_NN/chunk_MM.json` per `prompts/GEN_EXAMPLES_BRIEF.md`; `key = "word|sense_index"`, items are `{"key", "examples"}`.
3. `py merge_gen_examples.py --part gen_parts/batch_NN/chunk_MM.json` — fast self-check, must print `errors=0`. (`--check` validates everything without writing.)
4. `py merge_gen_examples.py --batches NN` — refuses to write an incomplete batch, then writes `batch_output/batch_NN.json` (input fields copied verbatim, only `examples` added).
5. `py validate_batches.py --batches NN`.

A sense whose gloss cannot be illustrated honestly is **never faked**: write `{"key": "...", "review": "reason"}` instead of `examples`. Merge records it in `review_flags.json`; validation treats the missing examples as a warning; import omits the flagged sense from the DB (the batch keeps it as the audit trail) and drops a word left with no senses.

Never hand-edit `batch_output/`, never drop or merge senses — the validator enforces exact sense counts against `batch_input/` and bans the old template sentences. Rules live only in **`batch_validation.py`** (imported by both the validator and the importer); never copy them elsewhere.

## Upstream pipeline order
1. `query_meanings.py` → `tmp` (strip trailing sense digits like `do1` before lookup, dedupe lookups).
2. Manual review of `tmp` with the Read tool — no Python for judgment calls → `sus.json`, `add_meaning.json`.
3. `build_words_data.py` → `words_data.json`.
4. `make_ctx_chunks.py` → `ctx_input/` → 3 independent context runs → `ctx_parts/runN/` → `merge_ctx_runs.py` → `context_tmp(1..3)`.
5. `finalize_contexts.py` → `contexts_final.json` (+ `ctx_conflicts.json` / `ctx_missing.json` only when something needs human judgment).
6. `make_batch_inputs.py` → `batch_input/` (75 words/batch, batch 67 has 16) → examples → `batch_output/` → DB.

## Data contracts / gotchas
- `sus.json`: `[{word, meaning, "từ loại"}]`; `meaning` must match the `tmp` text exactly. `add_meaning.json` adds `"ngữ cảnh"`.
- Agent context output is index-based TSV: `word<TAB>meaning_index<TAB>label1, label2` (1-based into the chunk's `meanings`). Never key on gloss text: 61 word+gloss pairs occur with more than one pos, and merge unions their labels.
- `tmp` has CRLF endings — `$`-anchored grep patterns silently fail on it.
- Each `context_tmp(N)` run has 24,584 `word<TAB>meaning<TAB>labels` rows; merge unions labels across runs. If `ctx_missing.json` ever reports mass "not in any run", check the `(word, meaning)` membership test before trusting it.

## Hard constraints (from user)
- Never drop lines: `words.txt` ≥ 3000 lines, `dictionary/words2.txt` ≥ 2000 lines.
- Keep sense suffixes (`do1`/`do2`, `can1`) and same-spelling words with different meanings.
- Never invent CEFR levels, sources, or synonyms. Absence in `cefr_map.json` means unknown, not a guess.

## Tracked files: keep vs delete
- **Keep**: `batch_input/`, `batch_output/` (sole source of the DB), `review_flags.json` (audit trail of senses omitted by the importer), `words_data.json`, `contexts_final.json`, `sus.json`, `add_meaning.json`, `cefr_map.json`, `dataset/vocabulary.sqlite` (app consumes it), `dataset/categories.json` (app taxonomy — no Python script reads it).
- **Do not delete without user confirmation**: `context_tmp(1..3)`, `tmp`, `ctx_input/` — the only record of the 3 context runs and not regenerable by script; `dataset/sql_query_example.ts`, `dataset/sql_test.ts` — hand-written TS experiments, nothing references them.
- **Gitignored scratch** (safe to delete/regenerate): `gen_input/`, `gen_parts/`, `ctx_parts/`, `__pycache__/`, `validation_report.json`, `import_report.json`, `dataset/dictionary.db`.

## Backend phase (Android) — SKELETON BUILT 2026-12-14
- User decision: **"Spec android offline, A + kotlin"** — backend embedded in the app (domain/repository layers), not a separate HTTP server. Stack: Kotlin + Room/SQLite, fully offline.
- Spec: `English Learning App — Implementation Specification.md` (em-dash in name, quote paths); design: `docs/backend-design.md` (two-DB split, service contracts, SM-2 behind an interface, `db_metadata` versioning).
- Pinned toolchain (each verified against Google Maven `aar-metadata.properties`, not memory): AGP **8.13.2**, Gradle **8.14.9**, Kotlin **2.4.21**, KSP **2.3.15**, Compose BOM **2025.11.01** (ui 1.9.5 / material3 1.4.0), Room **2.8.5**, compileSdk **36**, targetSdk **33**, minSdk **29**, JVM target 17. Do NOT bump Compose BOM to 2026.x: it forces `minCompileSdk=37` + AGP ≥ 9.1.
- Toolchain is **project-local**, not machine-wide: `powershell -ExecutionPolicy Bypass -File tools\install-android-sdk.ps1` installs `.tooling/{jdk-21,android-sdk,gradle-8.14.9}` (all archives hash-verified, re-runnable) and writes `local.properties`. Activate a shell with `. .\tools\env.ps1`. Both `.tooling/` and `local.properties` are gitignored.
- Build: `. .\tools\env.ps1; .\gradlew.bat assembleDebug` → `app/build/outputs/apk/debug/app-debug.apk`. Verified 2026-12-14: 33.7 MB APK containing `assets/vocabulary.sqlite` (13.98 MB).
- `app/build.gradle.kts` copies `dataset/vocabulary.sqlite` from the repo root into a generated assets dir at build time (a `Copy` task wired into `preBuild`) — never duplicate the DB into `app/src`.
- Status: Gradle skeleton + **phase 1 `DictionaryRepository`** (read-only `vocabulary.sqlite`, asset install keyed on `versionCode`, 13 Robolectric tests green) + **phase 2 `learning.db`** (Room: `learning_state` UNIQUE(sense_id, review_type), append-only `review_history`, `RoomLearningRepository`, 11 tests green on a real on-disk DB) + **phase 3 review engine** (`DefaultAnswerEvaluator` exact-match NFC/no-diacritic-stripping, `Sm2Scheduler`, `DefaultReviewService` atomic submit) + **phase 4 UI** (`AppContainer`, `AppViewModelFactory`, Home/Search/Review ViewModels, Compose NavHost + 3 screens). **63 tests green**; `assembleDebug` green. Not built yet: Compose UI tests, word detail screen, topic decks, reminders.
- Every ViewModel wraps its first repository call in `withContext(io)` (injectable) because the first touch of `AppContainer.dictionary` installs the 14 MB asset copy — never let that start on the main thread.
- `RoomLearningRepository` deliberately takes **no dispatcher** — suspend DAOs run on Room's executor and `withTransaction` needs that context; adding `withContext(io)` back would silently break `submit` atomicity.
- `learning.db` is **separate** from `vocabulary.sqlite` and must stay so: the vocabulary file is an asset replaced whole on content updates. All tables live in `data/db/learning/`; exported schema is committed at `app/schemas/…/1.json` — bump `@Database(version=…)` with a migration on every change.
- Code layout under `app/src/main/java/com/englishapp/`: `domain/model/`, `domain/repository/` (interfaces only, no Android imports), `data/db/` (asset install + connection), `data/dictionary/` (SQLite repo). Dependencies point `ui → presentation → domain ← data`.
- Tests: `.\gradlew.bat :app:testDebugUnitTest` — Robolectric runner, `@Config(sdk = [33])`, opens the real bundled DB so a content regression fails the build (counts 4,966 / 24,057 / 42,818, `dictionary_version` 2, 158 contexts are asserted).
- Do not change the `dataset/vocabulary.sqlite` schema while the app design depends on it unless agreed in chat (`db_metadata` was approved 2026-11-25).
