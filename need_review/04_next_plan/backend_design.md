# Backend Design — Android Offline Learning App (Option A + Kotlin)

Status: **IN PROGRESS — Phase 1 (`DictionaryRepository`) implemented 2026-12-14; Gradle skeleton builds.**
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
- The vocabulary database `dataset/vocabulary.sqlite` (~14.6 MB) is **generated outside the app**
  by the existing Python pipeline (AGENTS.md) and shipped as a **read-only** app asset. It changes
  only when a new pipeline build ships; it **never grows from user activity**.
- Static dictionary content and mutable user data are **separate SQLite files (Spec §5)**; that
  split is the core of the update story (see §7 below). All growth caused by user activity happens
  in the user-data database, never in `vocabulary.sqlite`.
- Avoid over-engineering: packages inside one `:app` Gradle module initially, not multi-module
  (Spec §22: lightweight, solo-dev understandable). Clean package boundaries preserve the option
  to split later.

## 2. Database artifacts (three separate files)

| Artifact | Contents | Created by | In the app? | Mutable |
|---|---|---|---|---|
| `dataset/vocabulary.sqlite` (~14.6 MB) | words, senses, contexts, sense_contexts, examples, accepted_answers, sources, `db_metadata` | Python pipeline | **Yes** — bundled as a read-only asset | Never |
| user-data SQLite (`learning.db`, Room) | learning_state, review_history (+ future config) | Room, on first app launch | **Yes** — app-private storage | Fully mutable; grows continuously with user activity |
| `dataset/dictionary.db` (~170 MB) | source Vietnamese meanings (pipeline input) | external dictionary source | **No — must never be shipped in the app** | Pipeline/dev machine only |

Rationale: the app bundles only the compact `vocabulary.sqlite` (~14.6 MB). The ~170 MB
`dataset/dictionary.db` is a **pipeline build-time source**, not app content: the app does not need
it at all right now, so it stays outside the APK (and is not deleted from the repo until the
pipeline stops using it). User activity is written to the separate user-data file, which grows
continuously; content updates replace `vocabulary.sqlite` and never touch the user data.
No cross-database foreign keys in SQLite — the user-data DB stores `sense_id`/`example_id` as plain
integers (id-based join at read time). The pipeline contract is append-only (senses/examples are
never deleted), orphaning is not expected, but the read layer treats a missing referenced id
defensively (skip + log, never crash).

## 3. Layers and package boundaries (Spec §22)

```
ui/ (Compose screens: Dictionary/WordDetail/Review/Progress)
presentation/ (ViewModels; owns timers, answer input, screen state)
domain/ (pure Kotlin, no Android deps)
    service/    DictionaryService, ReviewService, AnswerEvaluatorService, SrsScheduler (interface)
    model/      Word, Sense, Example, ReviewType, ReviewItem, ReviewSubmission,
                ReviewResult, LearningState, QueueConfig
data/
    dictionary/ DictionaryRepository (SQLiteOpenHelper over copied vocabulary.sqlite, read-only)
    learning/   LearningRepository (Room: DAOs, entities, migrations)
    db/         asset copy & version check, connection providers
```

Dependencies point downward only: `ui → presentation → domain ← data` (domain defines
interfaces, data implements them). The SRS algorithm lives behind `SrsScheduler` so it is
replaceable (Spec §15); ViewModels never touch SM-2 fields directly.

## 4. `vocabulary.sqlite` contract (existing schema + pipeline follow-ups)

`vocabulary.sqlite` is the only content DB shipped in the app; the ~170 MB `dataset/dictionary.db`
never enters the APK (see §2). Current schema (already built by the pipeline, id-prefixed pipeline
rules per AGENTS.md):

```sql
words(id, word UNIQUE, pronunciation, cefr, part_of_speech, word_source, status, created_at)
senses(id, word_id→words, meaning_vi NOT NULL, pos, sense_order DEFAULT 0, source_id, status, created_at)
contexts(id, name UNIQUE, created_at)
sense_contexts(id, sense_id, context_id, UNIQUE(sense_id, context_id))
examples(id, sense_id→senses, sentence, blank_sentence, answer, source_id, created_at)
accepted_answers(id, example_id→examples, answer)   -- 12,192 rows in the 2026-12-10 build; appends only
sense_aliases(id, sense_id→senses, alias, kind, verified, created_at)
    -- 1,261 WordNet synonyms / 784 senses (verified=1)
    -- + 656 Lesk-disambiguated candidates / 403 senses (verified=0)
sources(id, source_type, source_name, verified, created_at)
```

**Pipeline follow-ups status:**
1. `db_metadata(key TEXT PRIMARY KEY, value TEXT NOT NULL)` with `dictionary_version`,
   `schema_version`, `created_at`, and `updated_at` is present in the current DB
   (`dictionary_version=2`) and in both `create_vocabulary_db.py` and `import_to_db.py`.
2. Explicit indexes (`idx_senses_word_id`, `idx_examples_sense_id`,
   `idx_accepted_answers_example_id`, plus `idx_words_word` and `sense_contexts` indexes)
   are already present in `create_vocabulary_db.py` and `vocabulary.sqlite`.

**Content policy for flagged senses (user decision 2026-12-13; implemented in the DB):** the 590
senses with no examples (`review_flags.json`) are omitted from the shipped `vocabulary.sqlite` by
`import_to_db.py`. `legendary` — the only word that had lost every sense — was fixed by hand with two
correct adjective senses. The 2026-12-13 build therefore has 4,966 words and **24,057 senses**, all
`ready` and all with examples; the app's read layer no longer needs to skip empty senses.

Only one word — `legendary` — loses all of its senses (2/2 flagged); the other 372 words keep at
least one good sense. `legendary` needs a replacement meaning before the removal build.

**Pre-release versioning:** no app has been shipped yet, so this and any other pre-release content
change do **not** require a `dictionary_version` bump (user decision 2026-12-13). From the first
shipped app onward, every content change must bump it (see §7).

**Accepted answers vs sense aliases:** `accepted_answers` stores alternative forms of the *example's own
answer* and only applies to that sentence. `sense_aliases` stores synonyms of the *sense* and is produced by
`build_sense_aliases.py` in two tiers: `verified=1` (`kind='synonym'`, single-synset WordNet words, safe) and
`verified=0` (`kind='synonym-disambiguated'`, Lesk-picked synset for polysemous words, audited at ~94% precision
on a 100-row sample). The app should accept `verified=1` freely and gate `verified=0` behind a flag until
re-audited. Evaluation order:
normalize → `example.answer` → that example's `accepted_answers` → `sense_aliases` (word-recall modes only)
→ explicit "I was right" override. Cloze/blank answers never accept a sense synonym.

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

## 5. User-data SQLite schema (`learning.db`, new, Room)

This is the only database that grows continuously with user activity. Learning state is
**per sense × review_type** (Spec §7): mastering one sense of "bank" never implies the others.

```sql
CREATE TABLE learning_state (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    sense_id INTEGER NOT NULL,                        -- id in vocabulary.sqlite, plain int, NO FK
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
  cropped by the daily-new cap. No bulk seeding of 24,057 rows at install.
- `review_history` is append-only; rows are never updated or deleted (Spec §17).
- Persistence across restarts is a required test (Spec §37) — Room origin, not in-memory.

## 6. Domain services and the review flow

```kotlin
interface AnswerEvaluatorService {
    fun normalize(input: String): String   // trim, lowercase, collapse whitespace, Unicode NFC
    fun evaluate(expected: AnswerSet, userAnswer: String): AnswerOutcome
    // AnswerSet = primary_answer + accepted_answers read from vocabulary.sqlite (Spec §12)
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

## 7. Content update / versioning flow

1. Pipeline regenerates `vocabulary.sqlite` and bumps `dictionary_version` in `db_metadata` — from
   the first shipped app onward. Pre-release rebuilds may keep the same version (there is no
   installed app to notify).
2. App ships the new file as an asset; version check runs at app start:
   bundled version (read from asset without full copy: open asset via temp copy or
   read-only attach) vs stored version in `learning.db` metadata / DataStore.
3. If newer → copy asset to the files-dictionary path **atomically** (write temp file, fsync,
   rename over old). The user-data DB (`learning.db`) is untouched — it is the only file that grows
   with user activity, and a content update can never destroy it.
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

> **Status 2026-12-14 — RESOLVED, all questions closed.** Toolchain pinned and verified against
> the published AAR metadata (§4 of the shipped `app/build.gradle.kts`): AGP 8.13.2, Gradle 8.14.9,
> Kotlin 2.4.21, KSP 2.3.15, Compose BOM 2025.11.01 (ui 1.9.5 / material3 1.4.0), Room 2.8.5,
> `compileSdk 36`, `targetSdk 33`, `minSdk 29`, JVM target 17.
> Answers from `need_review/04_next_plan/decisions_needed.md`: 4-level rating
> (`again/hard/good/easy`); one review card per screen, with a progress bar and counts/completion;
> Android 10 baseline (`minSdk 29`); no fixed daily new-item default (the queue cap stays
> configurable). `db_metadata` + the indexes are already in the schema; pre-release rebuilds keep the
> same `dictionary_version`, and from the first shipped app every content change bumps it.
> Implementation may proceed without further confirmation.

1. ~~Daily new-item default cap~~ — **resolved 2026-12-13**: no fixed default; `QueueConfig` cap
   stays configurable, UI steers toward a small daily queue.
2. ~~Flashcard rating granularity~~ — **resolved 2026-12-13**: 4-level `again/hard/good/easy`.
3. ~~Review screen UX / progress metrics~~ — **resolved 2026-12-13**: one card per screen; progress
   bar plus counts/completion (no streak/heatmap in MVP).
4. ~~Kotlin/Compose/SDK pinning~~ — **resolved 2026-12-14**: see the status block above.
5. ~~Confirm pipeline follow-up timing for `db_metadata` + the 3 indexes (§4) — never silently mixed.~~
   **Resolved 2026-12-13:** `db_metadata` + the indexes are already in place. No `dictionary_version`
   bump while pre-release; from the first shipped app onward every content change bumps it. Never
   ship a changed DB without a bump once an app exists.

## 11. Reference product mechanics — Parroto (inspiration, not scope)

Reviewed 2026-12-13: <https://parroto.app/> and <https://parroto.app/vocabulary>. Parroto is an
online English platform; only its **vocabulary / SRS mechanics** are relevant to this offline app.

What to borrow:

- **Deck / topic organisation** — words grouped by context (travel, work, film, Oxford A1..C1,
  IELTS/TOEIC). Our offline equivalent already exists: `contexts` + `sense_contexts` (161 topics)
  and `words.cefr`; expose them as filters/decks.
- **Card content** — word + phonetics + Vietnamese meaning + example sentence(s), optionally audio.
  We have `words.pronunciation`, `senses.meaning_vi`, `examples.sentence`; audio can be on-device
  TTS (offline) instead of Parroto's online audio.
- **Daily SRS habit** — 10–15 new words/day plus reviews; short sessions beat weekend cramming. We
  keep the cap configurable (user decision: no fixed default) but steer the UX toward a small daily
  queue.
- **Progress & motivation** — daily streak, counts/completion, level assessment, weak-word review.
  We already support counts/completion + progress bar (user decision); streak/heatmap and weak-word
  lists are cheap additions over `review_history`.
- **Error review** — resurface items answered wrong. `review_history` records outcomes; a "weak
  words" queue is just a filter over it.

Deliberately out of scope (Parroto-only, needs online/AI/microphone):

- dictation, shadowing/pronunciation scoring, 1-on-1 community speaking, IELTS/TOEIC mock tests,
  games/vocab battles, video lessons.

Our differentiator: fully offline, dictionary-grade content (4,966 words / 24,057 senses / 42,818
examples) and the same SRS loop without a network.

## 12. Implementation log

| Phase | What exists | Verified |
|---|---|---|
| 0 | Gradle skeleton, `MainActivity` placeholder, project-local toolchain (`tools/install-android-sdk.ps1`, `tools/env.ps1`), DB asset copy wired into `preBuild` | `assembleDebug` green; APK 33.7 MB with `assets/vocabulary.sqlite` (13.98 MB) |
| 1 | `domain/model/Dictionary.kt`, `domain/repository/DictionaryRepository.kt`, `data/db/VocabularyDatabase.kt` (asset install keyed on `versionCode`, atomic temp-then-rename), `data/dictionary/SqliteDictionaryRepository.kt` | 13 Robolectric tests green against the shipped DB (counts, version, exact/prefix/case-insensitive search, LIKE-wildcard escaping, senses+contexts, accepted-answer join) |
| 2 | `domain/model/Learning.kt` (`ReviewType`, `LearningStatus`, `LearningState`, `ReviewRecord`), `domain/repository/LearningRepository.kt`, `data/db/learning/` (entities carrying the exact `learning_state` / `review_history` column names, two DAOs, `LearningDatabase`), `data/learning/RoomLearningRepository.kt` | 11 Robolectric tests green on a **real on-disk** DB, incl. close-and-reopen persistence, `UNIQUE(sense_id, review_type)` upsert, due ordering, append-only history |
| 3 | `domain/model/Evaluation.kt` (`AnswerSet`, `AnswerOutcome`, `MatchSource`, `Rating`, `RatingPolicy`), `domain/model/Review.kt` (`ReviewItem`, `QueueConfig`, `ReviewSubmission`, `ReviewOutcome`), `domain/service/` (`AnswerEvaluatorService`, `SrsScheduler` + `ReviewResult`, `ReviewService`), `data/evaluation/DefaultAnswerEvaluator.kt`, `domain/srs/Sm2Scheduler.kt`, `data/review/DefaultReviewService.kt`, plus `DictionaryRepository.firstSenses/senseById/aliases` and `LearningRepository.trackedSenseIds/transaction` | 28 new tests, **52 total green** (13 dictionary, 11 Room, 8 evaluator, 8 SM-2, 12 review service) |
| 4 | `di/AppContainer.kt` (lazy composition root, `install()` singleton), `presentation/` (`AppViewModelFactory`, `HomeViewModel`, `SearchViewModel`, `ReviewViewModel`), `ui/` (`AppNav` NavHost, `HomeScreen`, `SearchScreen`, `ReviewScreen`, `theme/Theme.kt`), `MainActivity` renders the NavHost; `LearningRepository.dueCount(now, reviewType)` added for the per-mode badges | **63 tests green** (13 dictionary, 11 Room, 8 evaluator, 8 SM-2, 13 review service, 7 review VM, 3 search VM); `assembleDebug` green. No Compose UI test yet — `ui-test-junit4` is not a dependency |

Notes for the next phase (polish):

- Every ViewModel wraps its first repository call in `withContext(io)`. The first touch of
  `AppContainer.dictionary` installs the 14 MB asset copy, and that must never start on the main
  thread. `io` is injectable so tests can share the test scheduler — do not replace it with a bare
  `Dispatchers.IO` or the VM tests hang until `advanceUntilIdle` gives up.
- `ReviewViewModel.start` is guarded by a `started` flag: recomposition re-invokes it and a second
  `buildQueue` would restart the session mid-card.
- UI strings are Vietnamese literals inside the composables. Moving them to `strings.xml` is a
  prerequisite for any localisation, but nothing is translated yet.
- `AppViewModelFactory` is a `when` on `modelClass`; a new ViewModel needs a branch there or
  `viewModel(factory = …)` throws.
- Still missing: Compose UI tests (`androidx.compose.ui:ui-test-junit4` + `ui-test-manifest` are not
  wired), word detail screen, topic/deck browsing, notifications, progress charts.

Notes carried from phase 3:

- `ReviewService.submit` is atomic through `LearningRepository.transaction` → `Room.withTransaction`.
  Because of that `RoomLearningRepository` takes **no dispatcher**: suspend DAO calls already run on
  Room's own executor, and wrapping them in `withContext(io)` moves work off the transaction context
  and breaks atomicity.
- ViewModels own input and therefore own `presentedAt` / `answeredAt` / `firstAttemptTimeMs` /
  `attemptCount`; they hand those in through `ReviewSubmission`. `ReviewService` never reads a clock
  for those — only its injected `clock` for the scheduling timestamp.
- `Rating`: typed modes derive it from speed (`RatingPolicy.fromTiming`, 1.5 s → EASY, 5 s → GOOD,
  slower → HARD, wrong → AGAIN); `flashcard` passes `selfRating` because there is nothing to grade.
- `allowSynonyms = true` only for `VI_EN`. A cloze uses `accepted_answers`, which describe one
  sentence; `sense_aliases` describe a whole meaning and would accept the wrong word.
- `EN_VI` is graded against `meaning_vi`, which is a comma-joined gloss (`"Thuộc, của, ở."`), so the
  service offers each `,`/`;`/`/` segment as an `accepted` alternate while the full gloss stays
  primary and stays the string shown on the card.
- A session targets exactly **one** `ReviewType` (`QueueConfig.reviewType`). Mixing modes would show
  the same word twice, since progress is tracked per (sense, reviewType).
- `DefaultAnswerEvaluator(acceptCandidateSynonyms = false)` keeps the unverified alias tier off; flip
  it per instance if the ~6 % unverified candidates ever become acceptable.

Notes carried from phase 2:

- `LearningDatabase.get(context)` is a process-wide singleton; `openForTest(context, name)` is the
  test seam and uses a real file, never in-memory, so persistence is genuinely exercised.
- `learning_state` rows are created lazily: `state()` returning `null` **is** the "new item" signal.
  Never seed 24,057 rows at install.
- `LearningState`/`ReviewRecord` are domain types; the entity stores `review_type`/`status` as the
  lowercase wire strings (`en_vi`, `relearning`, …) via `ReviewType.fromWire`/`wire`.
- Exported schema lives in `app/schemas/…/1.json` — commit it and bump `@Database(version=…)` with a
  migration whenever the schema changes.

Notes carried from phase 1:

- `VocabularyDatabase.get(context, versionCode)` is a process-wide singleton; `learning.db` must stay
  a separate Room database — never add user tables to the read-only file.
- `DictionaryRepository` is `suspend`-based and dispatches to `Dispatchers.IO` (injectable for tests).
- Search merges an exact query with a prefix query in memory, so results stay bounded by `limit`.
