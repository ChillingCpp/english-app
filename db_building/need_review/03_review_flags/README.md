# 590 sense bị flag (snapshot gốc: 592) / 0 từ `needs_review`

> **Cập nhật 2026-12-13:** `legendary` đã được fix bằng 2 sense ADJ đúng → còn **590 flag**. Build DB 2026-12-13 bỏ 590 sense này khỏi `vocabulary.sqlite`; DB có 24.057 senses / 42.818 examples / 0 từ `needs_review`. Các file triage là snapshot lịch sử 592 flag.

## File trong folder này

| File | Nội dung |
|---|---|
| `review_flags.jsonc` | Audit trail: 590 flag còn lại, mỗi flag có `batch`, `key` (`word|sense_index`), `word`, `meaning_vi`, `reason`. `import_to_db.py` dùng file gốc `review_flags.json` để bỏ sense bị flag khỏi DB. |
| `review_flags_triage.md` | Bản đọc cho người: phân nhóm 592 flag (snapshot lịch sử; nay còn 590), giải thích lý do, gợi ý hướng xử lý từng nhóm. |
| `review_flags_triage.csv` | Bản máy đọc/Excel (UTF-8 BOM): `category, batch, word, key, meaning_vi, reason`. |

## Vì sao có flag

Một sense bị flag khi gloss tiếng Việt **không thể minh hoạ trung thực** bằng câu tiếng Anh tự nhiên — thường là gloss cổ, trùng nghĩa, hoặc không phải sense hiện đại của từ. Pipeline **không bịa example** cho các sense này; chúng được ghi vào `review_flags.json` và từ chủ từng bị đánh `needs_review`. Từ 2026-12-13, importer bỏ hẳn các sense này khỏi DB.

Đây là dữ liệu **đúng theo thiết kế**, không phải lỗi: snapshot gốc có 592 sense không có example. Build 2026-12-13 đã bỏ 590 sense này khỏi DB, nên `import_report.json` báo `invalid_count: 0` và `senses_skipped_flagged: 590`.

## Phân nhóm nhanh

| Nhóm | Senses | Words |
|---|---|---|
| archaic/obsolete | 301 | 210 |
| cần người quyết (other) | 135 | 107 |
| duplicate/near-duplicate gloss | 62 | 60 |
| không minh hoạ tự nhiên được | 43 | 42 |
| gloss không phải sense của từ | 23 | 23 |
| rare/technical | 21 | 19 |
| gloss rỗng/garbled | 6 | 6 |
| proper noun | 1 | 1 |
| **Tổng (snapshot gốc)** | **592** | **373** |

## Đã chốt & thực thi

App xử lý nhóm này thế nào — xem mục **1** trong `../04_next_plan/decisions_needed.md`: xoá sense bị flag khỏi DB, giữ từ còn ≥1 nghĩa tốt; `legendary` đã được fix thủ công.
