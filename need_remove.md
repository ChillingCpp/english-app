# need_remove.md — dọn dẹp repo & kế hoạch tiếp theo

Ngày kiểm tra: 2026-12-10. Trạng thái: `git status` sạch, HEAD = `d54a1c1` (`origin/main`).

Tổng quan: pipeline đã xong 67/67 batch, `dataset/vocabulary.sqlite` đã rebuild (4.966 words / 24.647 senses / 42.812 examples / 592 flags → 373 words `needs_review`). Phần còn lại là vệ sinh file tạm, sửa tài liệu lỗi thời, và chuyển sang phase backend Android (mới ở mức planning).

---

## A. Xoá ngay được (tái tạo / không còn dùng)

### A1. File sinh tự động, đã có `.gitignore` → xoá khỏi đĩa, KHÔNG cần sửa gì
| Path | Kích thước | Ghi chú |
|---|---|---|
| `__pycache__/` | ~0.3 MB | xoá bất cứ lúc nào |
| `gen_input/` | 1.5 MB / 378 files | `py make_gen_chunks.py` sinh lại; input để tái tạo `gen_parts` |
| `gen_parts/` | 2.6 MB / 351 files | output agent; `batch_output/` đã chứa kết quả cuối → **có thể xoá an toàn** |
| `validation_report.json` | 111 KB | `py validate_batches.py` sinh lại |

**Rủi ro:** gần bằng 0. Chỉ mất khả năng "xem lại agent đã viết gì" cho từng sense — nhưng `batch_output/` đã đủ.

### A2. File trung gian của pipeline context (đã hết vai trò, đang được TRACK trong git)
| Path | Kích thước | Vì sao xoá được |
|---|---|---|
| `context_tmp(1)`, `context_tmp(2)`, `context_tmp(3)` | 4.4 MB | chỉ `finalize_contexts.py` đọc; `contexts_final.json` đã sinh xong |
| `tmp` | 1.8 MB | output `query_meanings.py`; `words_data.json` đã sinh xong (còn `sus.json`/`add_meaning.json` là input người duyệt) |
| `ctx_input/` | 1.5 MB / 36 files | `make_ctx_chunks.py` sinh lại từ `words_data.json` |
| `ctx_parts/` | 1.9 MB / 256 files | output 3 run context; `context_tmp(1..3)` là kết quả merge |

**Rủi ro:** trung bình. Xoá thì muốn chạy lại bước context phải chạy lại 3 lượt agent (tốn thời gian, không tái tạo được bằng script). Nhưng kết quả cuối (`contexts_final.json`, `batch_input/`, `batch_output/`, `vocabulary.sqlite`) đã đủ để rebuild DB. **Đề xuất: xoá `ctx_parts/` (lớn, thừa), GIỮ `context_tmp(1..3)` + `tmp` làm bằng chứng/khả năng truy vết.**

### A3. Rác ngoài repo-scope trong `dataset/`
| Path | Kích thước | Ghi chú |
|---|---|---|
| `dataset/sql_query_example.ts` | 12.6 KB | không script/doc nào tham chiếu; dùng thử SQLite từ TypeScript — lạc đề với pipeline Python |
| `dataset/sql_test.ts` | 4.2 KB | như trên |

**Rủi ro:** thấp, nhưng là file người viết tay → **hỏi user trước khi xoá** (có thể là thử nghiệm còn giá trị).

---

## B. Cần sửa, không xoá (sai lệch tài liệu)

| Vấn đề | Chi tiết | Hành động |
|---|---|---|
| `AGENTS.md` mô tả `main.py` | AGENTS.md ghi "`main.py` is a one-off PDF→markdown converter" nhưng **file không tồn tại** | Xoá câu đó, hoặc khôi phục `main.py` nếu user còn giữ |
| `AGENTS.md` số liệu cũ | Ghi "40/67 batches", "41..66 still hold old fake templates", "`vocabulary.sqlite` has not yet been rebuilt" — cả ba đều **sai** sau hôm nay | Cập nhật snapshot sang: 67/67 sạch, DB rebuilt, 42.812 examples, 592 flags / 373 `needs_review` |
| `docs/PROJECT_STATUS_AND_HANDOFF.md` | Dòng 3 tự nhận "numbers below are stale" nhưng nội dung dưới vẫn là 41–66 fake templates | Rút gọn thành status hiện tại; giữ phần "step-by-step handoff manual" |
| `import_report.json` bị track | 113 KB, sinh bởi `import_to_db.py`; commit gần nhất chỉ thêm mỗi file này | Thêm vào `.gitignore`, bỏ track (`git rm --cached`) |
| `review_flags.json` bị track | 156 KB, sinh bởi `merge_gen_examples.py` | **Giữ track** — nó là nguồn của `needs_review`, cần cho tính tất định của lần import sau |

---

## C. Cân nhắc (không phải rác, nhưng nặng)

| Path | Kích thước | Nhận xét |
|---|---|---|
| `dataset/dictionary.db` | 170.7 MB | **gitignored**, không nằm trong repo — đúng. Không đụng. |
| `batch_output/` | 19.1 MB / 67 files | **đang track**. Đây là nguồn duy nhất của DB; phải giữ. Nhưng `.git` đã 30 MB. Nếu sau này đổi định dạng, cân nhắc nén hoặc chuyển sang artifact ngoài repo. **Hiện tại: giữ nguyên.** |
| `batch_input/` | 5.3 MB / 67 files | track, thiết yếu (validator so sánh sense count). Giữ. |
| `dictionary/5000.pdf`, `dont_touch.pdf` | 197 KB | source PDF; `dont_touch.pdf` tên ám chỉ không sửa → giữ. |
| `dataset/vocabulary.sqlite` | 14 MB | track. Đây là **artifact build** — về lý thuyết có thể gitignore và rebuild bằng 2 lệnh, nhưng app Android sẽ consume nó. **Giữ track** (hoặc chuyển thành release asset ở phase backend). |

---

## D. Kế hoạch tiếp theo (đề xuất, chưa thực thi)

### Bước 1 — Vệ sinh (rủi ro thấp, ~10 phút)
1. Xoá `__pycache__/`, `gen_input/`, `gen_parts/`, `validation_report.json`.
2. `git rm -r --cached ctx_parts` + xoá thư mục (thêm `ctx_parts/` vào `.gitignore`).
3. Thêm `import_report.json` vào `.gitignore`, `git rm --cached import_report.json`.
4. Chạy `py validate_batches.py && py import_to_db.py` để xác nhận vẫn 0 lỗi sau khi dọn.
   → Kỳ vọng: `errors=0`, DB counts không đổi.

### Bước 2 — Cập nhật tài liệu (rủi ro thấp, ~15 phút)
5. Viết lại section "Current handoff snapshot" trong `AGENTS.md`: 67/67, DB rebuilt, số liệu mới, bỏ nhắc `main.py`.
6. Rút `docs/PROJECT_STATUS_AND_HANDOFF.md` về trạng thái hiện tại (giữ phần hướng dẫn handoff, xoá phần 41–66 fake).
7. Commit: `chore: clean scratch files, refresh handoff docs`.

### Bước 3 — Xử lý 592 flag / 373 từ `needs_review` (rủi ro trung bình)
8. Xuất danh sách `needs_review` ra CSV/JSON để review theo nhóm lý do (archaic gloss, duplicate sense, gloss rỗng).
9. Với mỗi từ: hoặc thêm sense đúng vào `batch_output` + `review_flags` (qua `gen_parts` rồi merge lại), hoặc chấp nhận `needs_review` và ẩn khỏi app.
10. Quyết định sản phẩm: app có hiển thị từ `needs_review` không? (nếu không, cần cột/filter trong schema learning DB).

### Bước 4 — Chuyển sang backend Android (phụ thuộc quyết định user)
11. Đọc `docs/backend-design.md` §10 — các câu hỏi thiết kế chưa resolve **phải chốt với user trước khi viết code**.
12. Chốt 3 điểm chặn: (a) SM-2 tham số, (b) xử lý `needs_review` trong app, (c) versioning `db_metadata.dictionary_version` khi update content.
13. Sau khi chốt: scaffold project Kotlin + Room, import `vocabulary.sqlite` làm read-only asset.

---

## E. Tóm tắt nhanh

**Xoá an toàn ngay:** `__pycache__/`, `gen_input/`, `gen_parts/`, `ctx_parts/`, `validation_report.json`.
**Xoá sau khi xác nhận:** `context_tmp(1..3)`, `tmp`, `ctx_input/`, `dataset/sql_*.ts`.
**Không xoá:** `batch_input/`, `batch_output/`, `review_flags.json`, `words_data.json`, `contexts_final.json`, `sus.json`, `add_meaning.json`, `cefr_map.json`, `dataset/vocabulary.sqlite`, `dataset/dictionary.db`.
**Sửa:** `AGENTS.md` (main.py + số liệu), `docs/PROJECT_STATUS_AND_HANDOFF.md`, `.gitignore` (+`import_report.json`, +`ctx_parts/`).
