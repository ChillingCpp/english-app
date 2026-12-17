# Graph Report - english-app  (2026-12-17)

## Corpus Check
- 231 files · ~3,322,825 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 179 file(s) not represented in the graph (top: .jsonl 93, .exc 5, .csv 5)
- WARNING: 179 of 416 files seen (43%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 908 nodes · 2109 edges · 49 communities (38 shown, 11 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 151 edges (avg confidence: 0.81)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `9d2eb76e`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- ReviewType
- ReviewViewModelTest.kt
- ReviewScreen.kt
- LearningState
- AppNav.kt
- RoomLearningRepositoryTest.kt
- RoomLearningRepository
- AnswerSet
- sql_query_example.ts
- Example Chunk Generation Workflow
- DefaultReviewServiceTest.kt
- SqliteDictionaryRepository
- 1. Bảng gộp cuối: 23 → 9 sense (pos-pure)
- re
- merge_gen_examples.py
- COMBINES_TASK — Gộp các nghĩa tương đương trong `vocabulary.sqlite`
- ReviewViewModelTest
- Learning State
- REPORTS — Mẫu gộp nghĩa (P0, chưa ghi DB)
- build_entry_ref.py
- validate_batches.py
- json
- Sense Model
- Word Set → Lesson → Card Model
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
- install-android-sdk.ps1
- Quality Gate / status = needs_review
- Repo Cleanup Ledger & 4-Step Next Plan
- Flag Category Taxonomy
- Source and Provenance

## God Nodes (most connected - your core abstractions)
1. `ReviewType` - 56 edges
2. `DictionaryRepository` - 33 edges
3. `SqliteDictionaryRepository` - 31 edges
4. `ReviewItem` - 30 edges
5. `SenseRef` - 26 edges
6. `QueueConfig` - 26 edges
7. `ReviewViewModel` - 25 edges
8. `Context` - 24 edges
9. `LearningState` - 24 edges
10. `AppNav()` - 22 edges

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

## Communities (49 total, 11 thin omitted)

### Community 0 - "ReviewType"
Cohesion: 0.07
Nodes (20): DefaultAnswerEvaluator, DefaultReviewService, DefaultStudyService, AppContainer, Lesson, lessonsFrom(), SenseRef, ReviewType (+12 more)

### Community 1 - "ReviewViewModelTest.kt"
Cohesion: 0.08
Nodes (7): WordSummary, SearchUiState, SearchViewModel, SearchScreen(), WordRow(), SearchViewModelTest, FakeDictionary

### Community 2 - "ReviewScreen.kt"
Cohesion: 0.06
Nodes (14): MainActivity, ReviewUiState, ReviewViewModel, ContextRow(), HomeScreen(), AnswerInput(), AnswerReveal(), LessonScreen() (+6 more)

### Community 3 - "LearningState"
Cohesion: 0.11
Nodes (11): Rating, AGAIN, EASY, GOOD, HARD, LearningState, ReviewOutcome, ReviewSubmission (+3 more)

### Community 4 - "AppNav.kt"
Cohesion: 0.05
Nodes (19): SenseRelation, AppViewModelFactory, HomeUiState, HomeViewModel, StudyBrowseUiState, StudyBrowseViewModel, WordDetailUiState, WordDetailViewModel (+11 more)

### Community 5 - "RoomLearningRepositoryTest.kt"
Cohesion: 0.07
Nodes (21): toModel(), LearningStatus, LEARNING, NEW, RELEARNING, REVIEW, ReviewRecord, SqliteDictionaryRepositoryTest (+13 more)

### Community 6 - "RoomLearningRepository"
Cohesion: 0.10
Nodes (8): LearningStateDao, ReviewHistoryDao, LearningDatabase, LearningStateEntity, ReviewHistoryEntity, RoomLearningRepository, toEntity(), open()

### Community 7 - "AnswerSet"
Cohesion: 0.14
Nodes (11): AnswerOutcome, Correct, Incorrect, AnswerSet, MatchSource, ACCEPTED, CANDIDATE_SYNONYM, PRIMARY (+3 more)

### Community 8 - "sql_query_example.ts"
Cohesion: 0.13
Nodes (16): DictionaryMeaning, DictionaryPronunciation, DictionaryRelation, DictionaryTranslation, getDb(), getStatements(), getSuggestions(), getWordData() (+8 more)

### Community 9 - "Example Chunk Generation Workflow"
Cohesion: 0.11
Nodes (14): CEFR Collapse (330 words), 47 Duplicate Groups Kept, Oxford PDF Extraction (5000 entries), 590 Review Flag Snapshot, Five Backend Open Questions, Parroto Reference App Comparison, Q5: db_metadata dictionary_version Convention, Decision 2: CEFR per Word vs per Sense (open) (+6 more)

### Community 11 - "SqliteDictionaryRepository"
Cohesion: 0.05
Nodes (14): VocabularyDatabase, collect(), firstOrNull(), SqliteDictionaryRepository, ExampleRow, Head, Context, ContextCount (+6 more)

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
Cohesion: 0.12
Nodes (16): 0. Trạng thái, 10. Nghiệm thu, 1. Mục tiêu, 2. Phạm vi, 3.1. Cách tra nguồn Anh–Việt đối chiếu, 3. Định nghĩa "tương đương" — 3 tầng, 4. Quy tắc gộp (merge policy), 5. Quy trình SQL (6 bước, chạy trong 1 transaction) (+8 more)

### Community 18 - "Learning State"
Cohesion: 0.18
Nodes (11): AppContainer (hand-rolled DI root), Answer Normalization, Learning State, Retrieval Time Metric, Review History (append-only), Review Selection / Queue, SM-2 Algorithm, Testing Requirements (+3 more)

### Community 19 - "REPORTS — Mẫu gộp nghĩa (P0, chưa ghi DB)"
Cohesion: 0.12
Nodes (15): Ca KHÔNG gộp (đối chứng — tôi đã loại), Chờ bạn chốt 4 điểm, Nhóm 10 — `double` (V, B1, 26 nghĩa) → gộp **3 → 1** (demo N>2), Nhóm 1 — `chip` (V, B1, 23 nghĩa) → gộp 2, Nhóm 2 — `count` (V, 10 nghĩa) → gộp 2, Nhóm 3 — `deal` (V, B1, 16 nghĩa) → gộp 2, Nhóm 4 — `dress` (V, A2, 15 nghĩa) → gộp 2, Nhóm 5 — `iron` (V, B2, 13 nghĩa) → gộp 2 (+7 more)

### Community 20 - "build_entry_ref.py"
Cohesion: 0.26
Nodes (10): apos(), base_key(), build_word_index(), load_curation(), load_entries(), main(), parse_cefr(), parse_pos() (+2 more)

### Community 21 - "validate_batches.py"
Cohesion: 0.23
Nodes (7): compare_batch(), cross_word_duplicates(), _finish(), load_json(), main(), parse_batch_spec(), quality_code()

### Community 24 - "json"
Cohesion: 0.27
Nodes (6): build_chunks(), chunk_payload(), examples_needed(), main(), output_is_complete(), parse_batch_spec()

### Community 25 - "Sense Model"
Cohesion: 0.24
Nodes (9): sense_aliases (WordNet synonyms), vocabulary.sqlite Schema, Accepted Answers (validated set), Context Model, Example Model, Retrieval Breadth (valid_retrieval_count), Sense Model, relation_word (synonyms/antonyms/collocations) (+1 more)

### Community 26 - "Word Set → Lesson → Card Model"
Cohesion: 0.20
Nodes (10): entry_ref (one canonical sense per Oxford entry), Four Review Modes, Parroto's Five Study Modes, IPA US / IPA UK Pronunciation Fields, Word Set → Lesson → Card Model, Parroto → Kotlin Port Plan, Review Session (100-card cap), Revert entry_ref, Query senses Directly (+2 more)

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

## Knowledge Gaps
- **52 isolated node(s):** `VI_EN`, `FLASHCARD`, `Incorrect`, `CONTEXT_EN`, `EN_VI` (+47 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 232 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **11 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ReviewType` connect `ReviewType` to `ReviewViewModelTest.kt`, `ReviewScreen.kt`, `LearningState`, `AppNav.kt`, `RoomLearningRepositoryTest.kt`, `RoomLearningRepository`, `DefaultReviewServiceTest.kt`, `ReviewViewModelTest`?**
  _High betweenness centrality (0.078) - this node is a cross-community bridge._
- **What connects `VI_EN`, `FLASHCARD`, `Incorrect` to the rest of the system?**
  _52 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `ReviewType` be split into smaller, more focused modules?**
  _Cohesion score 0.0711849957374254 - nodes in this community are weakly interconnected._
- **Why does `DictionaryRepository` connect `ReviewType` to `ReviewViewModelTest.kt`, `DefaultReviewServiceTest.kt`, `SqliteDictionaryRepository`, `AppNav.kt`?**
  _High betweenness centrality (0.040) - this node is a cross-community bridge._
- **Should `ReviewViewModelTest.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.0821256038647343 - nodes in this community are weakly interconnected._
- **Why does `AppContainer` connect `ReviewType` to `ReviewScreen.kt`, `LearningState`, `AppNav.kt`, `RoomLearningRepository`, `SqliteDictionaryRepository`?**
  _High betweenness centrality (0.035) - this node is a cross-community bridge._
- **Should `ReviewScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.061668289516390785 - nodes in this community are weakly interconnected._