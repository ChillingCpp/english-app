# Project Status Report & Agent Handoff Instructions

> ## ⚠️ UPDATE 2026-12-07 — the numbers below are stale
> Re-measured from the files on disk:
> - **`batch_output/batch_01..40.json` are DONE & verified** (40/67): 3,000 words, **17,391 senses, 32,231 examples, 6,408 accepted_answers**, 0 validation errors, 0 banned-template sentences. Batches 39–40 were regenerated on 2026-11-25 and audited 2026-12-07 (answer-in-sentence, exactly-one-blank, no answer leak, `____`→answer restores sentence, no mid-word blank, no duplicate sentence, no sense/context drift) → 0 errors.
> - **`batch_input/` is unchanged and still authoritative**: 4,966 words / 24,647 senses.
> - **`batch_output/batch_41..67.json` are still legacy** (27 batches, 1,966 words, **7,256 senses**), 1 fake-template example per sense, and their sense counts do NOT match `batch_input/`.
> - So "38/67" below should be read as **40/67**, and "39..67 / 2,116 words / 8,145 senses" as **41..67 / 1,966 words / 7,256 senses**. Block split for the next regeneration: **41–52** then **53–67**.
> - `AGENTS.md` carries the current snapshot; treat it as authoritative over this file's dated sections.

> **Last updated:** 2026-11-25  
> **Repo:** `E:\vibe_coding\english-app`  
> **Branch / HEAD:** `main` @ `c0ba931` (`Finalize vocab pipeline cleanup and add Android backend design`) + uncommitted progress on `batch_02..38` and `db_metadata`.

---

## 1. Executive Summary

This repository has two sequential phases:

1. **Phase 1 — Vocabulary Data Pipeline (Python → `dataset/vocabulary.sqlite`)**: **~70% done on final example regeneration.**
   - Upstream word lists, Vietnamese meanings, manual curation (`sus.json`, `add_meaning.json`), homograph splits, CEFR mapping, 3-run context labeling, and all 67 `batch_input/` files are **100% clean and finalized** (`4,966` words / `24,647` senses).
   - **Critical historical finding:** Prior to the rework, `batch_output/batch_02..67.json` and `dataset/vocabulary.sqlite` were populated by a deleted template script (`"Please remember <word>."`, `"Studying <word> helps learning."`, `"Regular exercise helps <word> good health."`, etc., plus trailing sense digits like `can1` and mid-word blank corruptions like `Ple____se remember ____.`).
   - **Current regeneration progress:**
     - **DONE & VERIFIED (`38/67` batches — `67.0%` of all senses):** `batch_output/batch_01.json` → `batch_output/batch_38.json` (**2,850 words, 16,502 senses, 30,549 natural examples, 5,941 `accepted_answers`, 0 validation errors, 0 template sentences**).
     - **REMAINING (`29/67` batches — `33.0%` of all senses):** `batch_output/batch_39.json` → `batch_output/batch_67.json` (**2,116 words, 8,145 senses**) still contain old pre-rework template data and mismatched sense counts.
   - **Schema updates completed:** `db_metadata` table (`dictionary_version`, `schema_version`, `created_at`, `updated_at`) and env overrides have been added to `create_vocabulary_db.py` and `import_to_db.py`. All 7 performance/uniqueness indexes already exist in `create_vocabulary_db.py`.
   - **Production DB (`dataset/vocabulary.sqlite`):** **NOT rebuilt yet** (intentionally left at old state until `batch_39..67` are regenerated so clean and legacy batches are never mixed).

2. **Phase 2 — Android Offline App & Embedded Backend (Kotlin + Room/SQLite)**: **Planning complete, 0 code written.**
   - Architecture decided by user: **Option A (embedded in-app backend) + Kotlin + Room/SQLite**, fully offline, two-DB split (`dictionary.db` read-only asset + `learning.db` mutable Room).
   - Detailed design contract written in `docs/backend-design.md`.
   - **Blocked on user confirmation** of 5 open design questions in `docs/backend-design.md §10`. **Do NOT write Android/Kotlin code until the user explicitly confirms.**

---

## 2. Detailed Status Matrix

### 2.1 Pipeline Stages

| Stage | Artifact(s) | Status | Verified Metrics |
|---|---|---|---|
| Word lists | `words.txt`, `dictionary/words2.txt` | **Done (Frozen)** | `3,307` lines (`2,988` unique) + `2,013` lines (`1,997` unique). Hard constraint: never drop lines. |
| Meaning extraction & manual audit | `tmp`, `sus.json`, `add_meaning.json`, `words_data.json` | **Done** | `4,966` words, `24,647` senses, `0` empty words, homographs separated (`can1/2`, `close1/2`, `ring1/2`, `wind1/2`, etc.). |
| CEFR mapping | `cefr_map.json` | **Done** | `4,966 / 4,966` words mapped (never invent missing values). |
| 3-run context labeling | `context_tmp(1..3)`, `contexts_final.json`, `ctx_conflicts.json` | **Done** | `0` conflicts; `0` senses missing `context_labels` in `batch_input/`. |
| Batch inputs | `batch_input/batch_01.json` .. `batch_67.json` | **Done** | `67` files (`75` words/batch, `16` in batch 67), `4,966` words, `24,647` senses. |
| Example generation (`01..38`) | `batch_output/batch_01.json` .. `batch_38.json` | **Done & Audited** | `2,850` words, `16,502` senses, `30,549` examples, `5,941` `accepted_answers`, `0` errors, `0` templates. |
| Example generation (`39..67`) | `batch_output/batch_39.json` .. `batch_67.json` | **Pending** | `2,116` words, `8,145` senses remaining. Currently hold old fake templates. |
| DB schema & importer scripts | `create_vocabulary_db.py`, `import_to_db.py` | **Updated** | Added `db_metadata` table + `VOCAB_DB`, `VOCAB_BATCH_DIR`, `VOCAB_BATCH_GLOB`, `VOCAB_REPORT`, `VOCAB_DICT_VERSION`. |
| Production SQLite rebuild | `dataset/vocabulary.sqlite`, `import_report.json` | **Pending** | Must run AFTER `batch_39..67` are complete. |

### 2.2 Uncommitted Git Changes (as of 2026-11-25)

Base commit: `c0ba931` (`Finalize vocab pipeline cleanup and add Android backend design`).  
Currently modified / untracked in working tree (not yet committed):
- `batch_output/batch_02.json` through `batch_output/batch_38.json` (37 newly regenerated clean batch files)
- `create_vocabulary_db.py` (added `db_metadata` table + `VOCAB_DB`/`VOCAB_DICT_VERSION` env vars)
- `import_to_db.py` (added `db_metadata` upsert + `VOCAB_BATCH_GLOB`/`VOCAB_DICT_VERSION` env vars)
- `docs/backend-design.md` (updated §4 pipeline follow-up status)
- `docs/PROJECT_STATUS_AND_HANDOFF.md` (this report)
- `AGENTS.md` (added current handoff snapshot section)

> **Recommendation:** Commit `batch_02..38` + script/doc updates as a clean checkpoint before or after finishing `batch_39..67`.

---

## 3. Handoff Instructions for the Next Agent

### 3.1 Mandatory First Reads (Read Before Acting)
1. `AGENTS.md` — hard constraints, Windows/`py`/UTF-8 rules, pipeline order, data contracts.
2. `prompts/EXAMPLE_RULES.md` — authoritative quality rules for generating English examples, blanks, and `accepted_answers`.
3. `import_to_db.py` — exact validation rules (`validate_example`) and DB import behavior. The rules themselves live in `batch_validation.py`.
4. `validate_batches.py` — the release gate: run it after every regeneration (`--batches N-M --details 5`); it reports drift against `batch_input/`, banned templates, blank/answer errors and duplicate sentences.
5. `docs/backend-design.md` — full Android backend architecture & §10 open questions (if moving to Phase 2).

### 3.2 Environment Rules (Windows + PowerShell)
- Invoke Python as `py` (e.g., `py import_to_db.py`).
- Any inline/file Python script printing Vietnamese **must** set:
  ```python
  import sys, io
  sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
  ```
- Never touch or drop lines from `words.txt` (≥3000 lines) or `dictionary/words2.txt` (≥2000 lines).
- `dataset/dictionary.db` is gitignored (~179 MB); do not track or modify it.

---

### 3.3 Track A — How to Complete `batch_39..67` & Rebuild `dataset/vocabulary.sqlite`

#### Step A1: Verify Current Batch Status Before Starting
Run a quick verification check confirming `batch_01..38` are clean and listing exact remaining batches (`39..67`):
- Check exact `(word, pos, meaning_vi)` match between `batch_input/batch_XX.json` and `batch_output/batch_XX.json`.
- Check `missing_ex == 0`, `val_errs == 0`, and **all 11 banned template patterns == 0**.

#### Step A2: Regenerate `batch_39.json` → `batch_67.json` (29 batches, 2,116 words, 8,145 senses)
Use parallel workflow orchestration (e.g., `run_workflow` with `model="flash"`, `wave_size=12`) split into **2 blocks**:
- **Block 1:** `batch_39..52` (14 batches, ~4,300 senses, ~95 chunks)
- **Block 2:** `batch_53..67` (15 batches, ~3,850 senses, ~85 chunks)

**Proven Generation & Validation Architecture (already succeeded with 0 failures on `batch_02..38`):**
1. **Chunking:** Group words into chunks of **≤48 senses** (slice single huge words >48 senses by `sense_index` if any).
2. **Schema keying:** Key LLM output strictly on `(word, sense_index)` (0-based index into that word's `senses` array in `batch_input`). Merge generated `examples` back into `batch_input` verbatim so `meaning_vi`, `pos`, `source`, `context_labels`, `pronunciation`, `cefr`, and `part_of_speech` never drift.
3. **CRITICAL GOTCHA — Do NOT seed from old `batch_output/batch_39..67.json`!**
   - Old files in `batch_output/batch_39..67.json` contain fake template sentences, including `"Regular exercise helps <word> good health."`, which can fool naive validators if you try to reuse existing examples from `batch_output/`.
   - Always generate `batch_39..67` fresh from `batch_input/batch_39..67.json`, and only resume from your own clean checkpoint directory if interrupted.
4. **Mandatory 11 Banned Template Patterns (reject all):**
   - `^Please remember\b`
   - `^Studying .+ helps learning\.?$`
   - `^Meeting friends through\b`
   - `^Regular exercise helps .+ good health\.?$`
   - `^Plants and\b`
   - `^Research on\b`
   - `is important for career success\.?$`
   - `^Managing .+ is important\.?$`
   - `is needed for trips\.?$`
   - `affects family life\.?$`
   - `is useful at home\.?$`
5. **Mandatory Validation Rules (must match `import_to_db.py` + extra strict checks):**
   - Non-empty `sentence` (≥4 words), `blank_sentence`, `answer`.
   - No trailing sense digit in `answer` unless the word itself is pure digits.
   - **Numbered homographs remaining in `batch_39..67` (8 words):** `wind1`, `wind2` (batch 40), `bow1`, `bass1` (batch 43), `content2` (batch 46), `minute2` (batch 55), `pension1` (batch 58), `recount1` (batch 60). In `sentence`, `blank_sentence`, and `answer`, always use the clean English form without digits (`wind`, `bow`, `bass`, `content`, `minute`, `pension`, `recount`).
   - `answer` appears as a whole word in `sentence` (`(?<!\w)answer(?!\w)`, case-insensitive).
   - `blank_sentence` contains **exactly 1** blank marker (`____`), **no** mid-word blank (`[A-Za-z]_{2,}|_{2,}[A-Za-z]`), and **does not** contain `answer` anywhere (no answer leak).
   - Replacing `____` with `answer` in `blank_sentence` reproduces `sentence` verbatim (case-insensitive).
   - `accepted_answers`: drop-in synonyms only for that exact sentence/sense (conservative; `[]` when unsure), deduplicated and never matching `answer`.
   - No duplicate sentences across senses of the same word.
   - Auto-retry only failed/missing `(word, sense_index)` entries up to 2 times.
6. **Quota (HTTP 429) Resilience:**
   - Detect HTTP 429 / `RESOURCE_EXHAUSTED` immediately; **stop remaining waves**, save completed chunks to a checkpoint file, **never overwrite `batch_output/batch_XX.json` with incomplete data**, parse `Resets in XmYs`, wait via timer (`schedule`), and resume cleanly.
   - *(Note: Individual flash quota previously handled ~150–240 chunks before a ~16-minute reset window.)*

*(Reference script from the previous session is stored at `C:\Users\Admin\.gemini\antigravity-cli\brain\5eee6fa7-8011-46b1-865e-e6ecbfe5ab42\scratch\gen_examples_full.py` — already patched to include `Regular exercise helps .+ good health` and disable loading from legacy `batch_output` when `ignore_existing_output=True`.)*

#### Step A3: Rebuild & Audit Production `dataset/vocabulary.sqlite`
Once **all 67/67 batches** pass strict validation:
1. Rebuild DB cleanly from scratch:
   ```powershell
   $env:VOCAB_DICT_VERSION = "2"
   py create_vocabulary_db.py && py import_to_db.py
   ```
2. Verify **ALL** acceptance criteria on `dataset/vocabulary.sqlite` and `import_report.json`:
   - `words` = **4,966**
   - `senses` = **24,647**
   - `senses` without examples = **0**
   - `senses` without contexts = **0**
   - `words` with `status != 'ready'` (`needs_review`) = **0**
   - `import_report.json`: `invalid_count == 0`, `file_errors == 0`
   - Trailing-digit answers (`answer GLOB '*[0-9]'`) = **0**
   - Banned template hits = **0**
   - Cross-word / intra-word duplicate sentences audited (near-0 / 0)
   - `db_metadata` table contains `dictionary_version`, `schema_version`, `created_at`, `updated_at`
   - All 7 indexes present (`idx_words_word`, `idx_senses_word_id`, `idx_examples_sense_id`, `idx_sense_contexts_sense_id`, `idx_sense_contexts_context_id`, `idx_accepted_answers_example_id`, `idx_accepted_answers_unique`)
3. Delete any temporary test DBs/reports in the repo before committing.
4. Commit the finalized `batch_output/`, `dataset/vocabulary.sqlite`, and `import_report.json`.

---

### 3.4 Track B — Android Backend Phase (After User Confirmation)

Do **not** scaffold Android/Kotlin code until the user explicitly approves `docs/backend-design.md` and resolves the 5 open questions in `docs/backend-design.md §10`:
1. Default daily new-item cap (spec suggests ~15/day).
2. Flashcard rating granularity: binary (recalled/not) vs 4-level (`again/hard/good/easy`).
3. Review screen UX (one-review-per-screen?) & Progress metrics (counts only vs streak/heatmap).
4. `minSdk` / `targetSdk`, target devices, Kotlin/Compose/Room version pinning.
5. Confirm `db_metadata` version convention (already added to pipeline scripts as `dictionary_version` integer string).
