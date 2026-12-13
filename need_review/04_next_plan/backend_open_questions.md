# Backend — câu hỏi cần bạn chốt trước khi viết code

Trích nguyên văn §10 của `docs/backend-design.md` (bản đầy đủ nằm ở `backend_design.md` trong cùng folder).

## 10. Open questions for the user (before/while coding)

1. Daily new-item default cap (Spec §18 example suggests ~15/day) — confirm numeric default.
2. Flashcard rating granularity: binary (recalled/not) or 4-level (again/hard/good/easy)?
3. Any UI/UX decisions for Review screens (one-review-per-screen flow?) and Progress metrics
   (counts only, or streak/heatmap too)?
4. Kotlin/Compose minimum SDK & target devices; install of Room version pinning.
5. Confirm pipeline follow-up timing for `db_metadata` + the 3 indexes (§4) — never silently mixed.
