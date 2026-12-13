# 592 sense bị flag / 373 từ `needs_review`

## File trong folder này

| File | Nội dung |
|---|---|
| `review_flags.json` | Nguồn gốc: 592 flag, mỗi flag có `batch`, `key` (`word|sense_index`), `word`, `meaning_vi`, `reason`. Đây là file pipeline dùng để đánh `needs_review`. |
| `review_flags_triage.md` | Bản đọc cho người: phân nhóm 592 flag, giải thích lý do, gợi ý hướng xử lý từng nhóm. |
| `review_flags_triage.csv` | Bản máy đọc/Excel (UTF-8 BOM): `category, batch, word, key, meaning_vi, reason`. |

## Vì sao có flag

Một sense bị flag khi gloss tiếng Việt **không thể minh hoạ trung thực** bằng câu tiếng Anh tự nhiên — thường là gloss cổ, trùng nghĩa, hoặc không phải sense hiện đại của từ. Pipeline **không bịa example** cho các sense này; chúng được ghi vào `review_flags.json` và từ chủ bị đánh `needs_review`.

Đây là dữ liệu **đúng theo thiết kế**, không phải lỗi: 592 sense không có example, và `import_report.json` báo `invalid_count: 592` chính là số này.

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
| **Tổng** | **592** | **373** |

## Cần bạn chốt

App xử lý nhóm này thế nào — xem mục **1** trong `../04_next_plan/decisions_needed.md`.
