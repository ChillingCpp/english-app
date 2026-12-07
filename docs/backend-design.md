# Backend Design — Android Offline Learning App (Option A + Kotlin)

Status: **PLANNING / DOCUMENT ONLY — no Android code written yet as of 2026-10-20.**
Decision owner: user. Decision recorded: Android offline app, backend embedded in the app
(orientation A), tech stack **Kotlin + Room/SQLite**, per `English Learning App — Implementation
Specification.md` (abbreviated below as **Spec**; section numbers reference that doc).

This doc is the design contract for the backend phase. Code work starts only after user
confirmation on each phase task.

---

## 1. Scope and guiding decisions

- The "backend" is the **in-app system layer** living between SQLite and the UI:
  domain services + repositories. It mediates all DB↔user logic; UI never touches SQL directly.
- Fully offline, single user, no server, no accounts (Spec §2, §20, §23).
- The vocabulary database `dataset/vocabulary.sqlite` is **generated outside the app** by the
  existing Python pipeline (AGENTS.md) and shipped as an app asset. It will keep growing
  (new records over time) — the app must handle content updates deliberately, never by regenerating user data.
- Static dictionary content and mutable learning data are **separate (Spec §5)**; that split is the
  core of the update story (see §7 below).
- Avoid over-engineering: packages inside one `:app` Gradle module initially, not multi-module
  (Spec §22: lightweight, solo-dev understandable). Clean package boundaries preserve the option
  to split later.

## 2. Two database files

| File | Contents | Created by | Mutable in app |
|---|---|---|---|
| `dictionary.db` | words, senses, contexts, sense_contexts, examples, accepted_answers, sources (+ planned `db_metadata`) | Python pipeline, shipped in `src/main/assets/` | READ-ONLY in the app |
| `learning.db` | learning_state, review_history (+ future config) | Room, on first app launch | Fully mutable |

Rationale: the dictionary file is replaced on content updates; learning data must never be wiped
by a dictionary upgrade, so it lives in a separate file. No cross-database foreign keys in SQLite —
`learning.db` stores `sense_id`/`example_id` as plain integers (id-based join at read time).
The pipeline contract is append-only (senses/examples are never deleted), orphaning is not
expected, but the read layer treats a missing referenced id defensively (skip + log, never crash).

## 3. Layers and package boundaries (Spec §22)

```
ui/ (Compose screens: Dictionary/WordDetail/Review/Progress)
presentation/ (ViewModels; owns timers, answer input, screen state)
domain/ (pure Kotlin, no Android deps)
    service/    DictionaryService, ReviewService, AnswerEvaluatorService, SrsScheduler (interface)
    model/      Word, Sense, Example, ReviewType, ReviewItem, ReviewSubmission,
                ReviewResult, LearningState, QueueConfig
data/
    dictionary/ DictionaryRepository (SQLiteOpenHelper over copied dictionary.db, read-only)
    learning/   LearningRepository (Room: DAOs, entities, migrations)
    db/         asset copy & version check, connection providers
```

Dependencies point downward only: `ui → presentation → domain ← data` (domain defines
interfaces, data implements them). The SRS algorithm lives behind `SrsScheduler` so it is
replaceable (Spec §15); ViewModels never touch SM-2 fields directly.

## 4. Dictionary.db contract (existing schema + pipeline follow-ups)

Current schema (already built by the pipeline, id-prefixed pipeline rules per AGENTS.md):

```sql
words(id, word UNIQUE, pronunciation, cefr, part_of_speech, word_source, status, created_at)
senses(id, word_id→words, meaning_vi NOT NULL, pos, sense_order DEFAULT 0, source_id, status, created_at)
contexts(id, name UNIQUE, created_at)
sense_contexts(id, sense_id, context_id, UNIQUE(sense_id, context_id))
examples(id, sense_id→senses, sentence, blank_sentence, answer, source_id, created_at)
accepted_answers(id, example_id→examples, answer)   -- 0 rows today, filled later
sources(id, source_type, source_name, verified, created_at)
```

**Pipeline follow-ups status:**
1. `db_metadata(key TEXT PRIMARY KEY, value TEXT NOT NULL)` with `dictionary_version`,
   `schema_version`, and `updated_at` has been added to `create_vocabulary_db.py` and
   `import_to_db.py` (takes effect on the next DB rebuild).
2. Explicit indexes (`idx_senses_word_id`, `idx_examples_sense_id`,
   `idx_accepted_answers_example_id`, plus `idx_words_word` and `sense_contexts` indexes)
   are already present in `create_vocabulary_db.py` and `vocabulary.sqlite`.

Repository API (exact/prefix/case-insensitive search only — Spec §19, no fuzzy in MVP):

```kotlin
interface DictionaryRepository {
    fun search(query: String, limit: Int): List<WordSummary>            // exact first, then prefix
    fun getWord(word: String): Word?                                    // word + senses + contexts
    fun getExamples(senseId: Long): List<Example>                       // examples + accepted_answers
    fun contextById(id: Long): Context?                                 // topic review labels
    fun countsForQueue(): QueueSeedCounts                               // cheap aggregates for UI
}
```

Rule (Spec §4): always query matching records; never load the dictionary into memory.

## 5. Learning.db schema (new, Room)

Learning state is **per sense × review_type** (Spec §7): mastering one sense of "bank"
never implies the others.

```sql
CREATE TABLE learning_state (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    sense_id INTEGER NOT NULL,                        -- id in dictionary.db, plain int, NO FK
    review_type TEXT NOT NULL,                        -- flashcard | en_vi | vi_en | context_en
    status TEXT NOT NULL DEFAULT 'new',               -- new | learning | review | relearning
    due_at INTEGER NOT NULL,                          -- epoch ms
    interval_days REAL NOT NULL DEFAULT 0,
    ease_factor REAL NOT NULL DEFAULT 2.5,
    repetitions INTEGER NOT NULL DEFAULT 0,
    lapses INTEGER NOT NULL DEFAULT 0,
    last_review_at INTEGER,                           -- epoch ms or NULL
    created_at INTEGER NOT NULL,
    updated_at INTEGER NOT NULL,
    UNIQUE(sense_id, review_type)
);
CREATE INDEX learning_state_due_idx ON learning_state(due_at);

CREATE TABLE review_history (                      -- APPEND-ONLY (Spec §17)
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    sense_id INTEGER NOT NULL,
    example_id INTEGER,                             -- nullable; only meaningful for context_en
    review_type TEXT NOT NULL,
    presented_at INTEGER NOT NULL,
    answered_at INTEGER NOT NULL,
    retrieval_time_ms INTEGER,                      -- time of FIRST VALID retrieval
    first_attempt_time_ms INTEGER,                  -- time of first attempt (may be wrong answer)
    user_answer TEXT,
    normalized_answer TEXT,
    is_correct INTEGER NOT NULL,                    -- 0/1
    matched_answer TEXT,                            -- which primary/accepted answer matched
    attempt_count INTEGER NOT NULL DEFAULT 1,
    valid_retrieval_count INTEGER                   -- breadth metric, optional (Spec §14)
);
CREATE INDEX review_history_sense_idx ON review_history(sense_id, answered_at);
```

- `learning_state` rows are created **lazily**: "new" items = senses with no `learning_state` row,
  cropped by the daily-new cap. No bulk seeding of 25,966 rows at install.
- `review_history` is append-only; rows are never updated or deleted (Spec §17).
- Persistence across restarts is a required test (Spec §37) — Room origin, not in-memory.

## 6. Domain services and the review flow

```kotlin
interface AnswerEvaluatorService {
    fun normalize(input: String): String   // trim, lowercase, collapse whitespace, Unicode NFC
    fun evaluate(expected: AnswerSet, userAnswer: String): AnswerOutcome
    // AnswerSet = primary_answer + accepted_answers read from dictionary.db (Spec §12)
    // AnswerOutcome = Incorrect | Correct(matchedAnswer)
}

interface SrsScheduler {   // SM-2 initially; replaceable by design (Spec §15)
    fun nextState(state: LearningState, result: ReviewResult, now: Instant): LearningState
    fun newFor(senseId: Long, reviewType: ReviewType, now: Instant): LearningState
}

interface ReviewService {
    fun buildQueue(config: QueueConfig): List<ReviewItem>   // due first, then new; capped
    fun submit(item: ReviewItem, submission: ReviewSubmission): ReviewOutcome
    // submit runs atomically: evaluate → append review_history row → upsert learning_state via SrsScheduler
}
```

Behavior details:

- **Normalization (Spec §11)**: trim, lowercase, collapse internal whitespace, Unicode
  normalization (NFC). Diacritics are NEVER stripped: Vietnamese meaning answers (EN→VI) can
  only be distinguished by diacritics. No fuzzy matching, no LLM judging — accept only the
  explicit primary/accepted set (Spec §12).
- **Review types (Spec §10)**: `flashcard` (self-report recall), `en_vi`, `vi_en`, `context_en`
  (prompt = `blank_sentence`, validated answer = example's `answer` + its `accepted_answers`).
- **Timing (Spec §13–14)**: ViewModels measure `presented_at` / `answered_at` and per-keypress
  attempt data (they own input). They pass a `ReviewSubmission` (times, user_answer,
  attempt_count) into `ReviewService.submit`, which produces the history row and SRS update.
  Primary speed metric = first-VALID-retrieval time; never penalize for missing synonyms.
- **Review selection (Spec §18)**: due items ordered by `due_at` first, then new items
  (senses lacking state, ordered by word/sense_order), with `QueueConfig` caps — e.g. a
  session of Due 37 / New 15 must be possible without ever forcing the whole dictionary.
  Topic reviews filter through `sense_contexts`/`contexts`; sense reviews filter to one sense.
- **Rating into SM-2**: derived per review type from (is_correct, retrieval_time); mapping is
  a documented constant in the SM-2 implementation; deterministic and unit-tested (Spec §37).

## 7. Content update / versioning flow (answers "DB will keep growing")

1. Pipeline regenerates `vocabulary.sqlite` with a bumped `dictionary_version` in `db_metadata`.
2. App ships the new file as an asset; version check runs at app start:
   bundled version (read from asset without full copy: open asset via temp copy or
   read-only attach) vs stored version in `learning.db` metadata / DataStore.
3. If newer → copy asset to the files-dictionary path **atomically** (write temp file, fsync,
   rename over old). `learning.db` is untouched — user learning data can never be destroyed
   by a content update.
4. Newly imported senses automatically appear as "new" items in future queues (they simply lack
   `learning_state` rows). Obsolete senses: defensive read-time skip only; no destructive cleanup.
5. Never mix incompatible schemas (Spec §21): if a future dictionary schema bump needs
   `learning.db` awareness, that triggers an explicit migration step, never a silent overwrite.

## 8. Concurrency, transactions, timing (Spec §38)

- Everything runs on the calling thread's coroutine dispatcher with SQL access moved to IO.
- `submit()` is a single Room transaction (history insert + state upsert must be atomic).
- No background services, no caching layer, no in-memory dictionaries; SQLite queries only.
- Restart-safety requirement: `learning_state` + `review_history` survive process death
  (Room on-disk warranty) — "must be persistent across restarts" is also a test case.

## 9. Testing plan (Spec §37)

| Area | Framework | Required cases |
|---|---|---|
| Normalization | JUnit | equivalence of case/whitespace/Unicode variants; diacritics preserved |
| Answer matching | JUnit | primary match, accepted match, invalid answer → Incorrect, `matched_answer` recorded |
| Sense separation | JUnit + in-memory Room | per-sense state never leaks across senses of same word |
| Retrieval timing | JUnit | first-attempt vs first-valid-retrieval recorded separately; attempt_count correct |
| SRS scheduling | JUnit | deterministic outputs for fixed inputs; SM-2 progression + lapse path |
| Persistence | Room (disk fixture) | state/history survive restart simulation |
| Dictionary repo | Robolectric JUnit | search exact/prefix/case-insensitivity; example + accepted_answers joins |

## 10. Open questions for the user (before/while coding)

1. Daily new-item default cap (Spec §18 example suggests ~15/day) — confirm numeric default.
2. Flashcard rating granularity: binary (recalled/not) or 4-level (again/hard/good/easy)?
3. Any UI/UX decisions for Review screens (one-review-per-screen flow?) and Progress metrics
   (counts only, or streak/heatmap too)?
4. Kotlin/Compose minimum SDK & target devices; install of Room version pinning.
5. Confirm pipeline follow-up timing for `db_metadata` + the 3 indexes (§4) — never silently mixed.
