# Graph Report - english-app  (2026-12-19)

## Corpus Check
- 240 files · ~3,335,250 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 115 file(s) not represented in the graph (top: .jsonl 93, .csv 5, .xml 3)
- WARNING: 115 of 361 files seen (32%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1110 nodes · 2720 edges · 67 communities (47 shown, 20 thin omitted)
- Extraction: 92% EXTRACTED · 8% INFERRED · 0% AMBIGUOUS · INFERRED: 218 edges (avg confidence: 0.76)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `eb5caaca`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- LearningRepository
- ReviewViewModel.kt
- StudyScreens.kt
- LearningState
- AppNav.kt
- RoomLearningRepositoryTest.kt
- RoomLearningRepository
- ReviewItem
- sql_query_example.ts
- Example Chunk Generation Workflow
- DefaultReviewServiceTest.kt
- SqliteDictionaryRepository
- 1. Bảng gộp cuối: 23 → 9 sense (pos-pure)
- re
- merge_gen_examples.py
- COMBINES_TASK — Gộp các nghĩa tương đương trong `vocabulary.sqlite`
- ReviewViewModel
- Learning State
- 2. Chi tiết từng nhóm
- build_entry_ref.py
- validate_batches.py
- StudyService
- json
- Sense Model
- Word Set → Lesson → Card Model
- 2. Chi tiết từng nhóm
- Relational Entity Structure (words/senses/contexts/examples/answers/sources)
- learning.db User-Data Schema
- extract_cefr.py
- build_sense_aliases.py
- vocabulary.sqlite Schema Contract
- Content Generation Pipeline
- Accepted Answers Contract
- Core Product Principle (lightweight, offline-first, context-aware)
- query_meanings.py
- ReviewService
- Repository as Source of Truth
- learning.db (separate Room database)
- FakeDictionary
- ReviewType
- install-android-sdk.ps1
- Quality Gate / status = needs_review
- Repo Cleanup Ledger & 4-Step Next Plan
- Flag Category Taxonomy
- Source and Provenance
- DictionaryRepository
- CEFR_PREDICTION — Dự đoán CEFR theo từng **nghĩa** (sense)
- Example
- ContextCount
- LessonKey
- FakeDictionary
- MainActivity.kt
- 2. Chi tiết từng nhóm
- SearchScreen.kt
- WordDetailScreen.kt
- ReviewScreen.kt
- WordSummary
- QueueSeedCounts

## God Nodes (most connected - your core abstractions)
1. `ReviewType` - 79 edges
2. `SenseRef` - 45 edges
3. `LessonKey` - 42 edges
4. `ReviewItem` - 42 edges
5. `DictionaryRepository` - 38 edges
6. `LearningState` - 36 edges
7. `SqliteDictionaryRepository` - 35 edges
8. `ReviewViewModel` - 31 edges
9. `Rating` - 29 edges
10. `QueueConfig` - 28 edges

## Surprising Connections (you probably didn't know these)
- `CEFR Belongs to Sense, Not Word` --references--> `Sense Model`  [INFERRED]
  SuperTask.md → app_dev/English Learning App — Implementation Specification.md
- `Lazy learning_state Rows` --references--> `Learning State`  [INFERRED]
  AGENTS.md → app_dev/English Learning App — Implementation Specification.md
- `learning.db (separate Room database)` --shares_data_with--> `Learning State`  [INFERRED]
  AGENTS.md → app_dev/English Learning App — Implementation Specification.md
- `Card Learning Status (new/learning/reviewing/mastered)` --conceptually_related_to--> `Learning State`  [INFERRED]
  parroto.md → app_dev/English Learning App — Implementation Specification.md
- `Parroto → Kotlin Port Plan` --references--> `Learning State`  [INFERRED]
  parroto.md → app_dev/English Learning App — Implementation Specification.md

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **Word→Sense→Context→Example Content Model** — db_building_content_generation_task_specification_word_sense_context_example, db_building_content_generation_task_specification_context_labels, db_building_content_generation_task_specification_example_sentence_requirements, db_building_content_generation_task_specification_accepted_answers_contract, db_building_content_generation_task_specification_relational_entity_structure [EXTRACTED 1.00]
- **Embedded Backend Service Layer** — db_building_need_review_04_next_plan_backend_design_dictionary_repository, db_building_need_review_04_next_plan_backend_design_answer_evaluator_service, db_building_need_review_04_next_plan_backend_design_srs_scheduler, db_building_need_review_04_next_plan_backend_design_review_service [EXTRACTED 1.00]
- **Example Generation Contract (schema, blanks, answers, banned filler)** — db_building_prompts_gen_examples_brief_example_chunk_workflow, db_building_prompts_gen_examples_brief_blank_sentence_contract, db_building_prompts_gen_examples_brief_accepted_answers_rule, db_building_prompts_gen_examples_brief_banned_template_sentences [EXTRACTED 1.00]
- **Core Learning Loop (word → sense → context → recall → SRS)** — app_dev_english_learning_app_implementation_specification_word_model, app_dev_english_learning_app_implementation_specification_sense_model, app_dev_english_learning_app_implementation_specification_context_model, app_dev_english_learning_app_implementation_specification_review_modes, app_dev_english_learning_app_implementation_specification_spaced_repetition_engine [EXTRACTED 1.00]
- **Offline Content Supply Chain** — app_dev_english_learning_app_implementation_specification_content_generation_pipeline, agents_vocabulary_pipeline, agents_vocabulary_sqlite, app_dev_english_learning_app_implementation_specification_offline_packaging, app_dev_english_learning_app_implementation_specification_database_versioning [EXTRACTED 1.00]
- **Review Dossier Reading Path** — db_building_need_review_01_word_extraction_extraction_report_pdf_extraction, db_building_need_review_03_review_flags_readme_flag_snapshot, db_building_need_review_04_next_plan_decisions_needed_decision_needs_review, db_building_need_review_04_next_plan_backend_open_questions_backend_questions [EXTRACTED 1.00]
- **Flag Suppression Chain (no fake example -> review flag -> sense dropped from DB)** — db_building_need_review_03_review_flags_readme_no_fake_example_principle, db_building_prompts_gen_examples_brief_review_flag_escape_hatch, db_building_need_review_03_review_flags_readme_flag_snapshot, db_building_need_review_04_next_plan_decisions_needed_decision_needs_review [INFERRED 0.85]
- **Flagged-Sense Disposition Flow** — db_building_need_review_03_review_flags_review_flags_triage_review_flag, db_building_need_review_03_review_flags_review_flags_triage_needs_review_status, db_building_need_review_03_review_flags_review_flags_triage_product_decision_options, db_building_need_review_03_review_flags_review_flags_triage_legendary_fix [INFERRED 0.85]
- **Lesson Hierarchy Port (context → CEFR → lesson → review)** — supertask_learning_hierarchy, supertask_cefr_on_sense, parroto_lesson_model, parroto_port_plan, supertask_review_batch_50 [INFERRED 0.85]

## Communities (67 total, 20 thin omitted)

### Community 0 - "LearningRepository"
Cohesion: 0.12
Nodes (6): RoomLearningRepository, toModel(), ReviewRecord, LearningRepository, FakeLearning, FakeLearning

### Community 3 - "LearningState"
Cohesion: 0.06
Nodes (17): Rating, AGAIN, EASY, GOOD, HARD, LearningState, LearningStatus, LEARNING (+9 more)

### Community 4 - "AppNav.kt"
Cohesion: 0.10
Nodes (7): AppViewModelFactory, AppNav(), modeOf(), Routes, StudyMode, FLASHCARD, VI_EN

### Community 5 - "RoomLearningRepositoryTest.kt"
Cohesion: 0.09
Nodes (18): SqliteDictionaryRepositoryTest, `a pair without a row is new`(), `an old database is migrated and gains the lesson progress table`(), `due count ignores rows scheduled in the future`(), `due sense ids are filtered by review type`(), `due sense ids are ordered by deadline and capped`(), `history is appended and read newest first`(), `history of another sense is not returned`() (+10 more)

### Community 6 - "RoomLearningRepository"
Cohesion: 0.05
Nodes (12): LearningStateDao, LessonProgressDao, LessonProgressRow, ReviewHistoryDao, LearningDatabase, LearningStateEntity, LessonProgressEntity, ReviewHistoryEntity (+4 more)

### Community 7 - "ReviewItem"
Cohesion: 0.06
Nodes (22): DefaultAnswerEvaluator, DefaultReviewService, AppContainer, SenseRef, AnswerOutcome, Correct, Incorrect, AnswerSet (+14 more)

### Community 8 - "sql_query_example.ts"
Cohesion: 0.13
Nodes (16): DictionaryMeaning, DictionaryPronunciation, DictionaryRelation, DictionaryTranslation, getDb(), getStatements(), getSuggestions(), getWordData() (+8 more)

### Community 9 - "Example Chunk Generation Workflow"
Cohesion: 0.11
Nodes (14): CEFR Collapse (330 words), 47 Duplicate Groups Kept, Oxford PDF Extraction (5000 entries), 590 Review Flag Snapshot, Five Backend Open Questions, Parroto Reference App Comparison, Q5: db_metadata dictionary_version Convention, Decision 2: CEFR per Word vs per Sense (open) (+6 more)

### Community 11 - "SqliteDictionaryRepository"
Cohesion: 0.16
Nodes (5): collect(), firstOrNull(), SqliteDictionaryRepository, ExampleRow, Head

### Community 12 - "1. Bảng gộp cuối: 23 → 9 sense (pos-pure)"
Cohesion: 0.10
Nodes (19): 0. Vì sao "23 → 4" không chạy được, 1. Bảng gộp cuối: 23 → 9 sense (pos-pure), 2. Sense mới: vi mạch (điện/CNTT), 3 example (đã đối chiếu `prompts/EXAMPLE_RULES.md` + `batch_validation.py`), 3. Tác động, 4. Tuỳ chọn: giữ gloss hẹp làm alias, 5. Câu hỏi cần chốt, 5 sense đứng một mình (không gộp, không xoá) (+11 more)

### Community 14 - "re"
Cohesion: 0.17
Nodes (7): clean_headword(), has_trailing_sense_digit(), headword_pattern(), validate_example(), validate_example_quality(), clean_head(), word_source()

### Community 15 - "merge_gen_examples.py"
Cohesion: 0.20
Nodes (9): validate_context_labels(), expected_keys(), load_json(), main(), merge_batch(), parse_batch_spec(), part_items(), update_review_flags() (+1 more)

### Community 16 - "COMBINES_TASK — Gộp các nghĩa tương đương trong `vocabulary.sqlite`"
Cohesion: 0.13
Nodes (14): 0. Trạng thái, 10. Nghiệm thu, 1. Mục tiêu, 2. Phạm vi, 3.1 CEFR theo nghĩa, 3. Định nghĩa "tương đương" — Tầng A/B/C (gộp) + Tầng D (xoá hẳn), 4. Quy tắc gộp (merge policy), 5. Quy trình SQL (B0–B6, 1 transaction) (+6 more)

### Community 17 - "ReviewViewModel"
Cohesion: 0.15
Nodes (5): ReviewUiState, ReviewViewModel, Session, ReviewViewModelTest, FakeService

### Community 18 - "Learning State"
Cohesion: 0.18
Nodes (11): AppContainer (hand-rolled DI root), Answer Normalization, Learning State, Retrieval Time Metric, Review History (append-only), Review Selection / Queue, SM-2 Algorithm, Testing Requirements (+3 more)

### Community 19 - "2. Chi tiết từng nhóm"
Cohesion: 0.11
Nodes (17): 1. Tổng hợp, 2.11 — Sense chưa chốt CEFR (`cefr = NULL`): 26 sense, 2. Chi tiết từng nhóm, 3. review_flags.json cần thêm, 4. Ảnh hưởng sau khi làm, 5. Trạng thái, Nhóm 10 — `double` (V, A2): 26 → **8 sense**, Nhóm 1 — `chip` (N,V, A2): 23 → **5 sense** (+9 more)

### Community 20 - "build_entry_ref.py"
Cohesion: 0.26
Nodes (10): apos(), base_key(), build_word_index(), load_curation(), load_entries(), main(), parse_cefr(), parse_pos() (+2 more)

### Community 21 - "validate_batches.py"
Cohesion: 0.23
Nodes (7): compare_batch(), cross_word_duplicates(), _finish(), load_json(), main(), parse_batch_spec(), quality_code()

### Community 22 - "StudyService"
Cohesion: 0.15
Nodes (9): Lesson, lessonsFrom(), StudyService, StudyBrowseUiState, StudyBrowseViewModel, LessonListScreen(), LessonRow(), LevelScreen() (+1 more)

### Community 24 - "json"
Cohesion: 0.27
Nodes (6): build_chunks(), chunk_payload(), examples_needed(), main(), output_is_complete(), parse_batch_spec()

### Community 25 - "Sense Model"
Cohesion: 0.24
Nodes (9): sense_aliases (WordNet synonyms), vocabulary.sqlite Schema, Accepted Answers (validated set), Context Model, Example Model, Retrieval Breadth (valid_retrieval_count), Sense Model, relation_word (synonyms/antonyms/collocations) (+1 more)

### Community 26 - "Word Set → Lesson → Card Model"
Cohesion: 0.20
Nodes (10): entry_ref (one canonical sense per Oxford entry), Four Review Modes, Parroto's Five Study Modes, IPA US / IPA UK Pronunciation Fields, Word Set → Lesson → Card Model, Parroto → Kotlin Port Plan, Review Session (100-card cap), Revert entry_ref, Query senses Directly (+2 more)

### Community 27 - "2. Chi tiết từng nhóm"
Cohesion: 0.11
Nodes (17): 1. Tổng hợp, 2.11 — Sense chưa chốt CEFR (`cefr = NULL`): 42 sense, 2. Chi tiết từng nhóm, 3. review_flags.json cần thêm, 4. Ảnh hưởng sau khi làm (chỉ 10 từ này, **chưa** cộng `reports.md`), 5. Trạng thái, Nhóm 10 — `witness` (N,V, B2): 11 → **8 sense**, Nhóm 1 — `balance` (N,V, B1): 17 → **9 sense** (+9 more)

### Community 28 - "Relational Entity Structure (words/senses/contexts/examples/answers/sources)"
Cohesion: 0.24
Nodes (9): Context Labels, Data Integrity Requirements, Indexing Requirements, JSON → SQLite Migration Tool, Relational Entity Structure (words/senses/contexts/examples/answers/sources), SQLite as Source of Truth, Word → Sense → Context → Example Model, Rebuilt-DB Audit Table (+1 more)

### Community 29 - "learning.db User-Data Schema"
Cohesion: 0.20
Nodes (9): retrieval_time_ms Metric, Track B Android Blocked on User Confirmation, DictionaryRepository, Backend Implementation Log (Phases 0–4), learning.db User-Data Schema, learning_state Table, review_history Table (append-only), Three Database Artifacts (+1 more)

### Community 30 - "extract_cefr.py"
Cohesion: 0.29
Nodes (5): build(), clean_head(), entries(), headword(), main()

### Community 31 - "build_sense_aliases.py"
Cohesion: 0.31
Nodes (4): lemma_name(), synset_bag(), synsets_for(), tokens()

### Community 32 - "vocabulary.sqlite Schema Contract"
Cohesion: 0.25
Nodes (7): Pipeline Completion State (2026-12-13), legendary Hand Fix, needs_review Word Status, Review Flag (unillustratable sense), Content Update & Versioning Flow, vocabulary.sqlite Schema Contract, Pipeline Completion State (archived copy)

### Community 33 - "Content Generation Pipeline"
Cohesion: 0.25
Nodes (5): Example Generation Workflow (chunk → part → merge → validate), Two-Project Repo Layout (db_building + app_dev), Vocabulary Pipeline (db_building), Content Generation Pipeline, Offline Database Packaging

### Community 34 - "Accepted Answers Contract"
Cohesion: 0.29
Nodes (4): Accepted Answers Contract, Contextual Active Recall (Fill-in-the-blank), Answer Evaluation Order / Alias Gating, AnswerEvaluatorService

### Community 35 - "Core Product Principle (lightweight, offline-first, context-aware)"
Cohesion: 0.33
Nodes (4): Offline-First Requirement, Gamification Layer (streak, quests, leaderboard, 11 games), Parroto Information Architecture, Sổ Tay Vựng (personal notebook)

### Community 36 - "query_meanings.py"
Cohesion: 0.29
Nodes (3): get_word_info(), pick_pronunciation(), try_query()

### Community 37 - "ReviewService"
Cohesion: 0.40
Nodes (5): Four-level Rating (again/hard/good/easy), ReviewService, Review Types (flashcard / en_vi / vi_en / context_en), SrsScheduler (SM-2), Backend Testing Plan

### Community 38 - "Repository as Source of Truth"
Cohesion: 0.40
Nodes (4): graphify Knowledge Graph, Agent Handoff Protocol, Git Rules for Agent Collaboration, Task State Docs (TASKS.md / SESSION.md)

### Community 39 - "learning.db (separate Room database)"
Cohesion: 0.40
Nodes (3): Dictionary Search (SQLite-backed), Performance Requirements (low memory), Word Model

### Community 41 - "ReviewType"
Cohesion: 0.14
Nodes (5): ReviewType, CONTEXT_EN, EN_VI, FLASHCARD, VI_EN

### Community 42 - "install-android-sdk.ps1"
Cohesion: 0.60
Nodes (3): Expand-SingleRoot(), Get-VerifiedFile(), Write-Ok()

### Community 43 - "Quality Gate / status = needs_review"
Cohesion: 0.40
Nodes (3): Quality Gate / status = needs_review, Chunk Workflow (make_gen_chunks → gen_parts → merge → validate), Chunk Workflow (archived copy)

### Community 45 - "Repo Cleanup Ledger & 4-Step Next Plan"
Cohesion: 0.40
Nodes (5): Repo Cleanup Ledger & 4-Step Next Plan, Do-Not-Delete Tracked Set, Safe-to-Delete Scratch Set, Stale Documentation Repair (AGENTS.md, handoff), Decision 3: Delete Non-Regenerable Files

### Community 48 - "Flag Category Taxonomy"
Cohesion: 0.67
Nodes (3): Archaic/Obsolete Flag Category (301 senses), Duplicate/Near-duplicate Gloss Category (62 senses), Flag Category Taxonomy

### Community 54 - "DictionaryRepository"
Cohesion: 0.21
Nodes (5): SenseRelation, Word, DictionaryRepository, WordDetailUiState, WordDetailViewModel

### Community 55 - "CEFR_PREDICTION — Dự đoán CEFR theo từng **nghĩa** (sense)"
Cohesion: 0.15
Nodes (12): 0. Trạng thái, 1. Vấn đề, 2. Nguồn dữ liệu (ưu tiên giảm dần, đối chiếu chéo khi lệch), 3. Thuật toán (áp cho từng sense, xét lần lượt, dừng ở điều kiện đầu tiên khớp), 4. Flag, 5. Ca chuẩn, 6. Pipeline rebuild, 7.3 English Vocabulary Profile (EVP) (+4 more)

### Community 57 - "ContextCount"
Cohesion: 0.24
Nodes (3): ContextCount, HomeUiState, HomeViewModel

### Community 58 - "LessonKey"
Cohesion: 0.20
Nodes (4): DefaultStudyService, LessonKey, LessonSession, DefaultStudyServiceTest

### Community 61 - "2. Chi tiết từng nhóm"
Cohesion: 0.11
Nodes (17): 1. Tổng hợp, 2.11 — Sense chưa chốt CEFR (`cefr = NULL`): 26 sense, 2. Chi tiết từng nhóm, 3. review_flags.json cần thêm, 4. Ảnh hưởng sau khi làm (chỉ 10 từ này, **chưa** cộng `reports.md`), 5. Trạng thái, Nhóm 10 — `watch` (N,V, A1): 12 → **7 sense**, Nhóm 1 — `address` (N,V, A1): 12 → **7 sense** (+9 more)

### Community 63 - "WordDetailScreen.kt"
Cohesion: 0.27
Nodes (4): Sense, PartOfSpeech, SenseCard(), WordDetailScreen()

### Community 64 - "ReviewScreen.kt"
Cohesion: 0.49
Nodes (9): AnswerInput(), AnswerReveal(), LessonProgressHeader(), LessonScreen(), modeLabel(), RatingButtons(), ReviewCard(), ReviewScaffold() (+1 more)

## Knowledge Gaps
- **52 isolated node(s):** `Incorrect`, `CONTEXT_EN`, `EN_VI`, `FLASHCARD`, `VI_EN` (+47 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 276 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **20 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ReviewType` connect `ReviewType` to `LearningRepository`, `ReviewViewModel.kt`, `StudyScreens.kt`, `LearningState`, `AppNav.kt`, `ReviewScreen.kt`, `RoomLearningRepository`, `ReviewItem`, `RoomLearningRepositoryTest.kt`, `DefaultReviewServiceTest.kt`, `ReviewViewModel`, `StudyService`, `ReviewViewModelTest.kt`, `ContextCount`, `LessonKey`?**
  _High betweenness centrality (0.077) - this node is a cross-community bridge._
- **What connects `Incorrect`, `CONTEXT_EN`, `EN_VI` to the rest of the system?**
  _52 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `LearningRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.12183908045977011 - nodes in this community are weakly interconnected._
- **Why does `DictionaryRepository` connect `DictionaryRepository` to `WordSummary`, `QueueSeedCounts`, `ReviewViewModel.kt`, `RoomLearningRepository`, `ReviewItem`, `FakeDictionary`, `SqliteDictionaryRepository`, `StudyService`, `ReviewViewModelTest.kt`, `Example`, `ContextCount`, `LessonKey`, `FakeDictionary`?**
  _High betweenness centrality (0.047) - this node is a cross-community bridge._
- **Should `StudyScreens.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.1383399209486166 - nodes in this community are weakly interconnected._
- **Why does `AppContainer` connect `ReviewItem` to `LearningRepository`, `LearningState`, `AppNav.kt`, `RoomLearningRepository`, `SqliteDictionaryRepository`, `DictionaryRepository`, `StudyService`, `LessonKey`, `MainActivity.kt`?**
  _High betweenness centrality (0.036) - this node is a cross-community bridge._
- **Should `LearningState` be split into smaller, more focused modules?**
  _Cohesion score 0.06296296296296296 - nodes in this community are weakly interconnected._