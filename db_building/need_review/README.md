# need_review — hồ sơ để bạn xác nhận dữ liệu và chốt kế hoạch tiếp theo

Folder này gom **mọi thứ cần đọc để kiểm chứng** việc trích xuất từ 2 PDF Oxford, việc DB khớp 67 batch, và các quyết định còn treo trước khi sang backend Android.

> Đây là **bản copy/snapshot** để review. Nguồn gốc vẫn nằm ở `dictionary/`, `batch_output/`, `review_flags.json`, `docs/` và `dataset/vocabulary.sqlite`.
>
> **Cập nhật 2026-12-13:** `legendary` đã được fix (2 sense ADJ đúng) → còn **590 flag**. DB hiện có **24.057 senses / 42.818 examples / 0 từ `needs_review`**; 590 sense bị flag đã bị bỏ khỏi DB. Các file triage dưới đây là **snapshot lịch sử 592 flag**.

## Cấu trúc

```
need_review/
├─ README.md                        ← file này: đọc gì, theo thứ tự nào
├─ 01_word_extraction/              ← bằng chứng đã đọc hết 2 PDF + danh sách từ
│  ├─ extraction_report.md          ← đọc trước: 3000 + 2000 entry, 5000 → 4966
│  ├─ words_from_2_pdfs.txt         ← 5.001 dòng, giữ nguyên từ trùng
│  ├─ pdf_entries_5000.csv          ← TỪNG entry gốc: source, headword, full entry
│  ├─ duplicates_kept.csv           ← 47 nhóm trùng, kèm entry gốc của từng PDF
│  ├─ cefr_collapse_report.csv      ← 330 từ bị gộp mất CEFR level (nếu muốn lossless)
│  └─ extract_from_pdfs.py          ← chạy lại để tái tạo danh sách từ
├─ 02_database_verification/        ← bằng chứng DB = đúng 67 batch
│  ├─ db_vs_batches.md              ← đọc trước: bảng đối chiếu 0 lệch
│  ├─ db_stats.json                 ← counts/metadata/indexes máy đọc
│  └─ verify_db_vs_batches.py       ← chạy lại, in PASS/FAIL
├─ 03_review_flags/                 ← 590 sense bị flag (snapshot gốc: 592)
│  ├─ README.md                     ← giải thích 3 file dưới
│  ├─ review_flags.jsonc            ← audit trail 590 flag còn lại (bản gốc)
│  ├─ review_flags_triage.md        ← phân nhóm + hướng xử lý
│  └─ review_flags_triage.csv       ← bản Excel
└─ 04_next_plan/                    ← quyết định & tài liệu cho bước sau
   ├─ decisions_needed.md           ← ĐỌC CUỐI: checklist 5 quyết định
   ├─ cleanup_ledger.md             ← file nào xoá được / phải giữ
   ├─ project_status.md             ← trạng thái pipeline hiện tại
   ├─ backend_design.md             ← thiết kế backend đầy đủ
   └─ backend_open_questions.md     ← §10: 5 câu hỏi cần chốt
```

## Thứ tự đọc đề xuất

1. `01_word_extraction/extraction_report.md` — kiểm chứng 2 PDF.
2. `02_database_verification/db_vs_batches.md` — kiểm chứng DB.
3. `03_review_flags/README.md` + `review_flags_triage.md` — snapshot 592 flag gốc (nay còn 590).
4. `04_next_plan/decisions_needed.md` — chốt hướng đi.

Muốn kiểm tra độc lập thì chạy:

```powershell
py need_review/01_word_extraction/extract_from_pdfs.py
py need_review/02_database_verification/verify_db_vs_batches.py
```

## Số liệu then chốt

| Câu hỏi | Trả lời |
|---|---|
| 2 PDF có bao nhiêu mục? | **3.000 + 2.000 = 5.000** |
| File từ có bao nhiêu dòng? | **5.001** (tách `a, an`) |
| Bao nhiêu spelling unique? | **4.953** |
| Pipeline có bao nhiêu word record? | **4.966** = 4.953 + 13 cặp giữ riêng |
| Có sót từ nào không? | **Không** — tập từ PDF = `words_data.json`, 0 thiếu/0 thừa |
| DB có khớp 67 batch? | **Khớp 100%** — 0 lệch trên words/senses/examples/answers/contexts/CEFR |
| Bao nhiêu từ `needs_review`? | **0 từ** (590 sense bị flag đã bị bỏ khỏi DB; snapshot gốc: 373 từ / 592 sense) |
| Có mất metadata nào? | **Có**: CEFR bị gộp còn 1 level/từ ở **330 từ**; POS gốc PDF không vào DB |

## Checklist trước khi sang bước tiếp theo

- [x] Chốt cách app xử lý `needs_review` — đã thực thi: xoá sense bị flag khỏi DB, giữ từ còn nghĩa tốt
- [ ] Chốt CEFR theo từ hay theo nghĩa (mục 2 — đề xuất: giữ theo từ trước)
- [ ] Xác nhận xoá `context_tmp(1..3)`, `tmp`, `ctx_input/`, `dataset/sql_*.ts` (mục 3)
- [ ] Trả lời 5 câu hỏi backend §10 (mục 4)
- [ ] Quyết định có thay `words.txt`/`words2.txt` bằng `dictionary/words.txt` (mục 5 — đề xuất: không)

Chi tiết từng mục: `04_next_plan/decisions_needed.md`.
