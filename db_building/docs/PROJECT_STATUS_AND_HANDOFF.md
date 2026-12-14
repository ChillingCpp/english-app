# Project Status Report & Agent Handoff Instructions

> ## ✅ UPDATE 2026-12-13 — PHASE 1 COMPLETE; FLAGGED SENSES OMITTED FROM THE DB
> - `batch_output/batch_01..67.json`: `py validate_batches.py` → `67 batches | 4,966 words | 24,647 batch senses | 42,818 examples | errors=0 warnings=606` (590 flagged senses have no examples).
> - `dataset/vocabulary.sqlite` rebuilt 2026-12-13 (`VOCAB_DICT_VERSION=2`): 4,966 words · **24,057 senses** · 42,818 examples · 12,192 `accepted_answers` · 37,963 `sense_contexts` · 158 contexts · all 7 indexes · `db_metadata` (`schema_version=1`, `dictionary_version=2`).
> - The importer omits the 590 flagged senses (`senses_skipped_flagged: 590`): the shipped DB has **0 senses without examples** and **0 `needs_review` words**. `import_report.json`: `invalid_count: 0`, `file_errors: 0`. `legendary` (the only word that had lost every sense) was fixed by hand with 2 correct adjective senses.
> - The historical sections below are kept as archive. Only Track B (Android backend) remains, and it is still **planning only**.
> - Cleanup ledger: `need_remove.md`.

> **Last updated:** 2026-12-10  
> **Repo:** `E:\vibe_coding\english-app`  
> **Branch / HEAD:** `main`

---

## 1. Executive Summary

This repository has two sequential phases:

1. **Phase 1 — Vocabulary Data Pipeline (Python → `dataset/vocabulary.sqlite`)**: **COMPLETE (67/67 batches, DB rebuilt).**
   - Word lists, Vietnamese meanings, manual curation (`sus.json`, `add_meaning.json`), homograph splits, CEFR mapping, 3-run context labelling, and all 67 `batch_input/` files are finalized: `4,966` words / `24,647` batch senses (`24,057` in the DB after omitting flagged senses).
   - **Historical note:** before the rework, `batch_output/` and `vocabulary.sqlite` were populated by a deleted template script (`"Please remember <word>."`, `"Regular exercise helps <word> good health."`, plus trailing sense digits like `can1` and mid-word blank corruption like `Ple____se remember ____.`). All of that content has now been replaced by agent-written natural sentences.
   - **Final regeneration result:** **67/67 batches** — `4,966` words, `24,647` batch senses, `42,818` natural examples, `12,192` `accepted_answers`, `0` validation errors, `0` template sentences, `590` flagged senses (omitted from the DB; `0` words `needs_review`).
   - **Production DB:** `dataset/vocabulary.sqlite` rebuilt from scratch on 2026-12-10 (see the banner above for exact counts).
   - **Schema:** `db_metadata` (`dictionary_version`, `schema_version`, `created_at`, `updated_at`) and the env overrides (`VOCAB_DB`, `VOCAB_BATCH_DIR`, `VOCAB_REPORT`, `VOCAB_DICT_VERSION`) are in place; all 7 indexes exist.

2. **Phase 2 — Android Offline App & Embedded Backend (Kotlin + Room/SQLite)**: **Planning complete, 0 code written.**
   - Architecture decided by user: **Option A (embedded in-app backend) + Kotlin + Room/SQLite**, fully offline, two-DB split (`dictionary.db` read-only asset + `learning.db` mutable Room).
   - Detailed design contract written in `docs/backend-design.md`.
   - **Blocked on user confirmation** of 5 open design questions in `docs/backend-design.md §10`. **Do NOT write Android/Kotlin code until the user explicitly confirms.**

---

## 2. Detailed Status Matrix

### 2.1 Pipeline Stages

| Stage | Artifact(s) | Status | Verified Metrics |
|---|---|---|---|
| Word lists | `dictionary/words.txt` | **Done (Frozen)** | `5,001` lines from the two Oxford PDFs (3000 A1–B2 + 2000 B2–C1); homographs preserved (`live1`/`live2`, `bank (money)`/`bank (river)`); `a, an` split into two lines. |
| Meaning extraction & manual audit | `tmp`, `sus.json`, `add_meaning.json`, `words_data.json` | **Done** | `4,966` words, `24,647` batch senses, `0` empty words, homographs separated (`can1/2`, `close1/2`, `ring1/2`, `wind1/2`, etc.). |
| CEFR mapping | `cefr_map.json` | **Done** | `4,966 / 4,966` words mapped (never invent missing values). |
| 3-run context labeling | `context_tmp(1..3)`, `contexts_final.json` | **Done** | `0` conflicts; `0` senses missing `context_labels` in `batch_input/`. (`ctx_parts/` is scratch and now gitignored.) |
| Batch inputs | `batch_input/batch_01.json` .. `batch_67.json` | **Done** | `67` files (`75` words/batch, `16` in batch 67), `4,966` words, `24,647` batch senses. |
| Example generation (`01..67`) | `batch_output/batch_01.json` .. `batch_output/batch_67.json` | **Done & Audited** | `4,966` words, `24,647` batch senses, `42,818` examples, `12,192` `accepted_answers`, `0` errors, `0` templates, `590` flagged senses. |
| DB schema & importer scripts | `create_vocabulary_db.py`, `import_to_db.py` | **Done** | `db_metadata` table + `VOCAB_DB`, `VOCAB_BATCH_DIR`, `VOCAB_REPORT`, `VOCAB_DICT_VERSION` overrides; all 7 indexes. |
| Production SQLite rebuild | `dataset/vocabulary.sqlite`, `import_report.json` | **Done 2026-12-13** | 4,966 words · **24,057 senses** · 42,818 examples · 12,192 answers · 37,963 `sense_contexts` · 158 contexts · `dictionary_version=2` · **0** `needs_review`. |

### 2.2 Git State (as of 2026-12-10)

Working tree clean. The pipeline is committed in a series of `feat(B3): regenerate batch NN` commits plus one `build: rebuild vocabulary.sqlite …` commit. `need_remove.md` records the cleanup decisions (which scratch directories are safe to delete and which artifacts must be kept).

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

### 3.3 Track A — How the regeneration was completed (DONE, kept as a record)

The full regeneration of `batch_output/batch_41..67.json` was performed with the **chunk workflow**, which is
the supported path and is documented in `prompts/GEN_EXAMPLES_BRIEF.md` + `prompts/EXAMPLE_RULES.md`:

```powershell
py make_gen_chunks.py --batches 41-66 --chunk-size 24   # -> gen_input/batch_NN/chunk_MM.json
# an agent writes gen_parts/batch_NN/chunk_MM.json per the brief
py merge_gen_examples.py --part gen_parts/batch_NN/chunk_MM.json   # fast self-check, must print errors=0
py merge_gen_examples.py --batches NN                              # refuses incomplete batches, writes batch_output/
py validate_batches.py --batches NN                                # release gate
```

Note that `gen_input/` and `gen_parts/` are scratch and are **gitignored**; `batch_output/` is the committed
artifact. A sense whose Vietnamese gloss cannot be illustrated honestly is written as
`{"key": "...", "review": "reason"}`; `merge_gen_examples.py` records it in `review_flags.json` and
`import_to_db.py` omits that sense from the DB (the batch keeps it as the audit trail).

**Historical gotcha (still worth knowing):** the old pre-rework `batch_output/batch_41..67.json` contained
fake template sentences (`"Please remember <word>."`, `"Regular exercise helps <word> good health."`) with
sense counts that did not match `batch_input/`. They were never used as a seed — every batch was regenerated
fresh from `batch_input/`.

#### Final rebuilt-DB audit (executed 2026-12-10, all values verified)

| Check | Expected | Actual |
|---|---|---|
| `words` | 4,966 | ✅ 4,966 |
| `senses` | 24,057 (24,647 batch − 590 flagged) | ✅ 24,057 |
| `senses` without `context_labels` | 0 | ✅ 0 |
| `senses` without examples | 0 (the 590 flagged senses are omitted) | ✅ 0 |
| `words` with `status='needs_review'` | 0 | ✅ 0 |
| `senses_skipped_flagged` | 590 | ✅ 590 |
| Trailing-digit answers (`answer GLOB '*[0-9]'`) | 0 | ✅ 0 |
| `import_report.json` `file_errors` | 0 | ✅ 0 |
| `db_metadata` rows | 4 keys | ✅ `schema_version`, `created_at`, `dictionary_version`, `updated_at` |
| All 7 indexes | present | ✅ present |

Rebuild command (idempotent; run it whenever `batch_output/` changes):

```powershell
$env:VOCAB_DICT_VERSION = "2"
py create_vocabulary_db.py; py import_to_db.py
```

`import_to_db.py` reports `invalid_count: 0` / `file_errors: 0` and `senses_skipped_flagged: 590` — the flagged
senses are intentionally omitted, so the shipped DB has no empty senses and no `needs_review` words.

---

### 3.4 Track B — Android Backend Phase (After User Confirmation)

Do **not** scaffold Android/Kotlin code until the user explicitly approves `docs/backend-design.md` and resolves the 5 open questions in `docs/backend-design.md §10`:
1. Default daily new-item cap (spec suggests ~15/day).
2. Flashcard rating granularity: binary (recalled/not) vs 4-level (`again/hard/good/easy`).
3. Review screen UX (one-review-per-screen?) & Progress metrics (counts only vs streak/heatmap).
4. `minSdk` / `targetSdk`, target devices, Kotlin/Compose/Room version pinning.
5. Confirm `db_metadata` version convention (already added to pipeline scripts as `dictionary_version` integer string).
