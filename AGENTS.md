# AGENTS.md — english-app

Two independent projects live side by side in this repo. **Run every command from the folder that
owns it** — both build systems resolve all paths relative to their own root.

| Folder | What it is | Root docs |
|---|---|---|
| `db_building/` | Python pipeline that produces `dataset/vocabulary.sqlite` | `db_building/Content Generation Task Specification.md`, `db_building/docs/PROJECT_STATUS_AND_HANDOFF.md` |
| `app_dev/` | Android app (Kotlin + Compose + Room), consumes the DB as a read-only asset | `app_dev/English Learning App — Implementation Specification.md`, `app_dev/docs/backend-design.md` |

`app_dev/app/build.gradle.kts` copies `../db_building/dataset/vocabulary.sqlite` into the APK at
`preBuild`, so the two halves do meet — but only through that one file.

---

# db_building/ — vocabulary pipeline

## What this is
Python data pipeline that builds `dataset/vocabulary.sqlite` from `dictionary/words.txt` (5,001 lines = Oxford 3000 + Oxford 5000; homographs kept as `live1`/`live2`, the `a, an` entry split into two lines). Vietnamese glosses come from `dataset/dictionary.db` (~179 MB, **gitignored**, must exist locally; only `query_meanings.py` reads it — later steps work from its output `tmp`).

Spec authority: `Content Generation Task Specification.md` is the guide, but user chat instructions (`prompt_history.md`, Prompt 1) override it on conflict.

## Current state (verified 2026-12-13)
- Pipeline complete: `py validate_batches.py` → 67 batches, 4,966 words, 24,647 batch senses, 42,818 examples, **errors=0** (590 flagged senses still have no examples in `batch_output/`).
- `dataset/vocabulary.sqlite` rebuilt 2026-12-13 with `dictionary_version=2`: **24,057 senses** (the flagged ones are omitted), 42,818 examples, 12,192 `accepted_answers`, 37,963 `sense_contexts`, 158 contexts, **1,261 `sense_aliases`** (WordNet synonyms for 784 senses), 7 indexes.
- 590 senses are flagged in `review_flags.json` (archaic/wrong/duplicate glosses). The importer **omits them from the DB** (`senses_skipped_flagged: 590`), so the shipped DB has **0 senses without examples** and **0 `needs_review` words** — all 4,966 are `ready`. `import_report.json`: `invalid_count: 0`, `file_errors: 0`.
- Triage of the flags: `need_review/03_review_flags/review_flags_triage.md` + `.csv` (the original 592-flag snapshot; `legendary` was fixed by hand on 2026-12-13 → 590 remain). Product decision executed: flagged senses deleted from the DB, words keeping ≥1 good sense stay.
- Status/handoff docs: `docs/PROJECT_STATUS_AND_HANDOFF.md`; cleanup ledger: `need_review/04_next_plan/cleanup_ledger.md` (steps 1–3 executed 2026-12-10; its remaining deletions still need user confirmation).

## Commands (Windows + PowerShell; invoke Python as `py`; cwd = `db_building/`)
- Validate batches (the only release gate; exit 0 = clean):
  `py validate_batches.py` · `--batches 41-67` · `--details 5` · `--quiet` · `--no-report`
- Rebuild the DB from `batch_output/`:
  `$env:VOCAB_DICT_VERSION="2"; py create_vocabulary_db.py; py import_to_db.py; py build_sense_aliases.py; py build_entry_ref.py`
- `build_sense_aliases.py` fills `sense_aliases` from WordNet (`py -m pip install wn`; `py -m wn download oewn:2023`). It must run after every rebuild because `create_vocabulary_db.py` wipes the table.
- `build_entry_ref.py` fills `entry_ref`: exactly one canonical sense per Oxford entry (5,001 lines of `words.txt`), joining POS/CEFR from `need_review/01_word_extraction/pdf_entries_5000.csv`. It must also run after every rebuild (same reason). Hand decisions live in `entry_ref_curation.json` (keyed by 1-based `words.txt` line); `--dry-run` reports, and every run rewrites the audit sheet `entry_ref_review.csv`. Current: 4,973 `ready` + 28 `flagged` (grammar-note-only glosses such as "Quá khứ phân… của lose", or homographs whose meaning `dictionary.db` lacks — e.g. `rock (music)`, `mine (belongs to me)`).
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

---

# app_dev/ — Android app

## Toolchain and commands (cwd = `app_dev/`)
- `. .\tools\env.ps1` exports `JAVA_HOME` / `ANDROID_HOME` / `GRADLE_HOME` from `.tooling/`. Always dot-source it first; without it `gradlew.bat` fails with "Failed setting boot class path".
- `.tooling/` (1.6 GB: Temurin JDK 21, android-sdk, Gradle 8.14.9) and `local.properties` are gitignored. Reinstall with `powershell -ExecutionPolicy Bypass -File tools\install-android-sdk.ps1`.
- `. .\tools\env.ps1; .\gradlew.bat :app:testDebugUnitTest` — unit tests (Robolectric). `. .\tools\env.ps1; .\gradlew.bat :app:assembleDebug` — APK.
- Never `Move-Item` a folder that contains a moved JDK while a Gradle daemon is alive: it leaves a partial tree and the JVM dies. `gradlew --stop` first, or delete and re-extract from `.tooling/downloads/*.zip`.

## Architecture
- Stack: Kotlin, Jetpack Compose, Room, fully offline. No HTTP layer — repositories are called directly.
- `vocabulary.sqlite` is a read-only asset installed into `filesDir` on first launch, keyed on `versionCode` (`data/db/VocabularyDatabase.kt`). `learning.db` is a **separate** Room database (`data/db/learning/`) — user data must never land in the asset file. Exported schema committed at `app/schemas/…/1.json`; bump `@Database(version=…)` with a migration on every change.
- `di/AppContainer.kt` is the hand-rolled composition root (`install(context, versionCode)`), `presentation/AppViewModelFactory.kt` maps ViewModel classes to it.
- `learning_state` rows are created lazily: `state()` returning `null` **is** the "new item" signal. Never seed 24,057 rows at install.
- `RoomLearningRepository` deliberately takes **no dispatcher** — suspend DAOs run on Room's executor and `withTransaction` needs that context; wrapping them in `withContext(io)` silently breaks `submit` atomicity.
- Every ViewModel wraps its first repository call in `withContext(io)` (injectable) because the first touch of `AppContainer.dictionary` installs the 14 MB asset copy — never let that start on the main thread.

## Status (2026-12-14)
Phases 1–4 done, **63 unit tests green**, `assembleDebug` green: dictionary repo, `learning.db`, review engine (`DefaultAnswerEvaluator`, `Sm2Scheduler`, `DefaultReviewService`), and the UI shell (NavHost + Home/Search/Review screens + ViewModels). Not built yet: Compose UI tests (`ui-test-junit4` is not a dependency), word detail screen, topic decks, reminders, progress charts. Vietnamese strings are literals inside composables — moving them to `strings.xml` is required before any localisation.

## iOS: impossible on Windows/Linux — macOS only

**There is no way to produce an iOS build on Windows or Linux. Do not attempt it.** This was investigated and fully reverted on 2026-12-14; the tree is Android-only on purpose.

Hard blockers, in order of who enforces them:
- **Apple's toolchain is macOS-only.** Linking a Kotlin/Native iOS binary, `xcrun`, `xcodebuild`, the iOS SDK, the simulator, and codesigning all exist only in Xcode. A Linux/Windows host can at best emit `.klib` files — never a `.framework`, `.app`, or `.ipa`.
- **Kotlin/Native does not cross-compile to Apple targets from Windows/Linux.** The Gradle `iosX64` / `iosArm64` / `iosSimulatorArm64` targets are registered but unlinkable there; `:shared:linkDebugFrameworkIosArm64` cannot succeed without the Apple linker.
- **A `.ipa` cannot be sideloaded as-is.** It needs codesigning with an Apple Developer certificate; iOS refuses unsigned apps. Even with a macOS machine you need a free/paid Apple developer account and a provisioning profile.

What this means in practice:
- Any iOS target **must** be built on macOS (a Mac, or a macOS CI runner such as GitHub Actions `macos-latest`). Budget for that or do not plan iOS.
- iOS cannot be verified from this repo's current Windows dev box at all: no compile, no test, no run.
- Android and iOS need genuinely different storage + UI stacks — Android's `android.database` and `androidx.compose` do not run on Kotlin/Native. A shared-code split would require migrating to `androidx.sqlite` + Room KMP and Compose Multiplatform, i.e. a full refactor, not a build-flag change.
- **Do not re-introduce a KMP/`shared/` module, `iosApp/`, or iOS Gradle targets here without explicit user instruction.** The Android app builds and tests green as a single `:app` module; keep it that way.

## graphify

This project has a knowledge graph at graphify-out/ with god nodes, community structure, and cross-file relationships.

When the user types `/graphify`, use the installed graphify skill or instructions before doing anything else.

Rules:
- When graphify-out/graph.json exists, use the graph before your first grep, search or source-file read for a codebase question, and put this rule in every subagent prompt that explores code. For a precise structural lookup, run a terse `file:line` command — `graphify def NAME`, `graphify callers NAME` / `graphify callees NAME` (add `--depth 3` for callers of callers), `graphify chain FROM TO`, `graphify importers FILE`, `graphify tests NAME`, or `graphify outline FILE`; `callers` already cross-checks with rg, so do not grep again to confirm. Use `graphify query "<question>"` for a broad question about how a feature spans files. Read raw files only for the lines these commands point to. Use `graphify path "<A>" "<B>"` for relationships and `graphify explain "<concept>"` for focused concepts. When the answer is under a Markdown heading, `graphify section "<heading>"` prints that section's text, so the .md need not be opened. These return a scoped subgraph, usually much smaller than GRAPH_REPORT.md or raw grep output.
- Dirty graphify-out/ files are expected after hooks or incremental updates; dirty graph files are not a reason to skip graphify. Only skip graphify if the task is about stale or incorrect graph output, or the user explicitly says not to use it.
- If graphify-out/wiki/index.md exists, use it for broad navigation instead of raw source browsing.
- Read graphify-out/GRAPH_REPORT.md only for broad architecture review or when query/path/explain do not surface enough context.
- After modifying code, run `graphify update .` to keep the graph current (AST-only, no API cost).
- A committed graphify-out/graph.json is rewritten whole on every build, so a large diff to it in a pull request is expected. Do not flag it as churn or suggest skipping the graph rebuild or its hooks.
