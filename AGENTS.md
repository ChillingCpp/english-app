# AGENTS.md — english-app

- QUAN TRỌNG :
    - thay vì phải viết lại code cho project thì có thể lên các github để tìm các loại mã nguồn tương ứng cho vấn đề hiện tại, so sánh các loại mã nguồn với nhau so với tình hình hiện tại của dự án và chọn ra loại mã nguồn phù hợp nhất với dự án hiện tại
Two independent projects side by side. **Run every command from the folder that owns it**.

| Folder | What it is | Root docs |
|---|---|---|
| `db_building/` | Python pipeline producing `dataset/vocabulary.sqlite` | `Content Generation Task Specification.md`, `docs/PROJECT_STATUS_AND_HANDOFF.md` |
| `app_dev/` | Android app (Kotlin + Compose + Room), consumes the DB as read-only asset | `English Learning App — Implementation Specification.md`, `docs/backend-design.md` |

`app_dev/app/build.gradle.kts` copies `../db_building/dataset/vocabulary.sqlite` into the APK at `preBuild`.

---

# db_building/

Python pipeline: `dictionary/words.txt` (5,001 lines, Oxford 3000+5000; homographs `live1`/`live2`) → `dataset/vocabulary.sqlite`. Vietnamese glosses come from `dataset/dictionary.db` (~179 MB, gitignored); only `query_meanings.py` reads it. Spec: `Content Generation Task Specification.md`; user chat prompts override on conflict.

## Current state
- DB hiện tại = **`dataset/vocabulary_backup.sqlite`** (read-only backup): 4,956 words, **24,057 senses**, 42,818 examples, 12,192 `accepted_answers`, 37,963 `sense_contexts`, 1,917 `sense_aliases`, 4,991 `entry_ref`; `dictionary_version=2`. 0 senses without examples; `review_flags.json` 591 flags.
- **Rule chốt 2026-12-19** (chi tiết: `CEFR_prediction.md`, `combines_task.md`, kế hoạch `chot_plan.md`):
  - CEFR per-sense ưu tiên **Cambridge → OALD → EVP** (nguồn đầu tiên gán nhãn cho chính sense đó thắng; không MIN/MAX, không kế thừa mức của từ).
  - **C2 được GIỮ LẠI** + flag ẩn khỏi học; `NULL` cũng ẩn khỏi học; cả hai vẫn hiện khi tra từ điển. App ẩn bằng **1 checker đơn giản**: `s.cefr IN ('A1','A2','B1','B2','C1')` trong các query học (`sensesByContextAndLevel`, `levelCountsForContext`, `firstSenses`, `contextsWithCounts`) — không thêm cột DB.
  - **Tầng D** chỉ xoá sense vắng mặt ở **cả 3** nguồn OALD + Cambridge + EVP sau khi **đã fetch được** cả 3. **Cả 3 nguồn HTTP fail** ⇒ không xoá vắng mặt; sense `NULL` + flag + ghi `db_building/evidence_cache/MANUAL_CHECK.md` & `MANUAL_CHECK.json` (user tự tra).
  - Build mới: copy `vocabulary_backup.sqlite` → **`vocabulary1.sqlite`** → đổi tên **`vocabulary.sqlite`** (app vẫn đọc `dataset/vocabulary.sqlite`; bump `versionCode`). **`entry_ref` bị bỏ khỏi DB mới** (`DROP TABLE entry_ref` + xoá `db_metadata.entry_ref_ready`); backup giữ nguyên. Không đánh lại `sense_order` toàn cục (chỉ `chip`); `dictionary_version=3`.
  - `reports.md`, `reports2.md`, `reports3.md` chưa cập nhật theo rule mới (làm sau); `chot_plan.md` là kế hoạch đang chờ chốt cuối.

## Commands (PowerShell; cwd = `db_building/`)
- Validate batches (release gate, exit 0 = clean): `py validate_batches.py` · `--batches 41-67` · `--details 5` · `--quiet` · `--no-report`
- Rebuild DB (legacy): `$env:VOCAB_DICT_VERSION="2"; py create_vocabulary_db.py; py import_to_db.py; py build_sense_aliases.py; py build_entry_ref.py` (`build_sense_aliases.py` needs `wn` + `oewn:2023`; `build_entry_ref.py` uses `entry_ref_curation.json`, rewrites `entry_ref_review.csv`). **DB mới theo rule 2026-12-19 không có `entry_ref`** — áp bằng `chot_plan.md` Pha 4, không dùng `create_vocabulary_db.py` (script này xoá/tạo lại DB).
- Scripts printing Vietnamese: set `sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')` first.
- Example generation: `make_gen_chunks.py --batches NN` → agent writes `gen_parts/batch_NN/chunk_MM.json` per `prompts/GEN_EXAMPLES_BRIEF.md` → `merge_gen_examples.py` → `validate_batches.py`. Unillustrable sense: `{"key","review":"reason"}` (never fake examples). Never hand-edit `batch_output/`; rules live only in `batch_validation.py`.
- Grammar asset (Phase 1): edit `grammar_content.json` (original EN/VI content only) → `py build_grammar_db.py` → `dataset/grammar.sqlite` (copied into APK by `app/build.gradle.kts` `copyGrammarDb`).

## Traps
- `create_vocabulary_db.py` **deletes/recreates** the DB and defaults `dictionary_version` to `"1"` — set `VOCAB_DICT_VERSION`.
- `import_to_db.py` reads `words.txt`, `dictionary/words2.txt`, `cefr_map.json` from cwd; idempotent. Env: `VOCAB_DB`, `VOCAB_BATCH_DIR`, `VOCAB_BATCH_GLOB`, `VOCAB_REPORT`, `VOCAB_DICT_VERSION`.
- `build_sense_aliases.py` and `build_entry_ref.py` must run after **every** legacy rebuild; DB mới (`vocabulary1.sqlite` → `vocabulary.sqlite`) **bỏ `entry_ref`** nên không chạy `build_entry_ref.py`.

## Data contracts / hard constraints
- `tmp` has CRLF endings (`$`-anchored grep fails). Context agent output = TSV `word<TAB>meaning_index<TAB>labels`; never key on gloss text.
- Never drop lines (`words.txt` ≥ 3000, `dictionary/words2.txt` ≥ 2000); keep sense suffixes (`do1`/`do2`); never invent CEFR/sources/synonyms (`cefr_map.json` absence = unknown).
- **WordNet is not an evidence source** (2026-12-18, user deleted `dataset/wordnet_dictionary/`): never use it for CEFR, gloss wording, or deciding whether a sense exists — it suits AI tasks, not learners. `wn` remains only a technical dependency of `build_sense_aliases.py`. Sense absent from all 3 learner dictionaries (OALD/Cambridge/EVP) after successful fetch ⇒ delete (Tầng D, `combines_task.md`); **C2 kept + flag hidden-from-learning**; all-3 HTTP fail ⇒ NULL + flag + `evidence_cache/MANUAL_CHECK.md/.json`, never delete as absent.
- **Keep**: `batch_input/`, `batch_output/`, `review_flags.json`, `words_data.json`, `contexts_final.json`, `sus.json`, `add_meaning.json`, `cefr_map.json`, `dataset/vocabulary.sqlite`, `dataset/vocabulary_backup.sqlite` (**read-only, never write**), `dataset/categories.json`.
- **Don't delete without confirmation**: `context_tmp(1..3)`, `tmp`, `ctx_input/`, `dataset/sql_*.ts`.
- Gitignored scratch (safe to regenerate): `gen_input/`, `gen_parts/`, `ctx_parts/`, `__pycache__/`, `validation_report.json`, `import_report.json`, `dataset/dictionary.db`.

---

# app_dev/ — Android

## Toolchain (cwd = `app_dev/`)
- `. .\tools\env.ps1` first (exports `JAVA_HOME`/`ANDROID_HOME`/`GRADLE_HOME`); without it Gradle fails.
- `. .\tools\env.ps1; .\gradlew.bat :app:testDebugUnitTest` · `:app:assembleDebug` (63 unit tests green).
- `.tooling/` (1.6 GB) + `local.properties` gitignored; reinstall via `tools\install-android-sdk.ps1`. Don't `Move-Item` a folder with a live JDK while a Gradle daemon runs.

## Architecture
- Kotlin, Compose, Room, fully offline. `AppContainer.kt` is the composition root; `AppViewModelFactory.kt` maps ViewModels.
- `vocabulary.sqlite` read-only asset copied to `filesDir`, keyed on `versionCode` (`data/db/VocabularyDatabase.kt`); `learning.db` is a separate Room DB (`data/db/learning/`, schema in `app/schemas/…/1.json`, bump version + migration on change).
- `learning_state` rows lazy (`state()` null = new item). `RoomLearningRepository` takes no dispatcher (iterators run on Room executor; `withTransaction` needs it). Each ViewModel wraps its first repo call in `withContext(io)` (first Dictionary touch copies 14 MB asset).
- Vietnamese strings are literals in composables — move to `strings.xml` before localisation.
- Not built: Compose UI tests, word detail screen, topic decks, reminders, progress charts.

## iOS: impossible here (macOS only)
No iOS build/test on Windows/Linux: Apple toolchain (`xcodebuild`, iOS SDK, codesigning) is macOS-only; Kotlin/Native can't link Apple targets; `.ipa` needs codesigning + provisioning. Do **not** re-add KMP/`shared/`/`iosApp/`/iOS targets — keep single `:app` module.

## graphify
Knowledge graph at `graphify-out/`. Use the graph before grepping/reading for codebase questions (`graphify query/def/callers/explain/path/section/outline`; `graphify-out/wiki/index.md` for navigation). After code changes run `graphify update .` (AST-only). Large diffs to `graphify.json` are expected — don't flag or skip rebuild.
