# Các quyết định cần chốt trước khi làm bước tiếp theo

Mỗi mục dưới đây là một lựa chọn của bạn; tôi chưa tự quyết hay sửa dữ liệu.

---

## 1. App xử lý 373 từ / 592 sense `needs_review` thế nào?

Bối cảnh: 592 sense có gloss già/trùng/không minh hoạ được nên **không có example**, vì vậy từ chứa chúng bị đánh `status='needs_review'`. `senses.status` vẫn là `'ready'` — dấu hiệu duy nhất của một sense bị flag là **không có example**.

- [ ] **A. Ẩn cả từ** — app chỉ load `status='ready'`; đơn giản nhưng mất 373 từ khỏi app.
- [ ] **B. Hiện từ, ẩn sense bị flag** *(đề xuất)* — query bỏ các sense không có example; 592 sense tự động biến mất, 373 từ vẫn dùng được các nghĩa tốt. Không cần đổi schema, chi phí gần 0.
- [ ] **C. Sửa toàn bộ 592 gloss rồi sinh lại example** — dữ liệu tốt nhất, nhưng là việc lớn; ưu tiên theo `03_review_flags/review_flags_triage.md` (archaic 301, duplicate 62, …).

Nếu chọn B, cần chốt thêm: sense không có example có được hiện ở màn hình tra từ không? (Đề xuất: không.)
- hãy xóa 592 gloss khỏi sqlite nếu có, nhưng 373 từ đó nếu còn nghĩa tốt thì vẫn giữ lại, nếu như có 1 từ trong 373 từ đó bị mất nghĩa ( không có nghĩa tốt ) khi mà xóa 592 gloss thì hãy dùng web search để tìm kiếm lại
---

## 2. CEFR theo từng nghĩa hay theo từ?

Hiện tại `cefr_map.json` / DB lưu **1 level cho mỗi word record**; 330 từ bị mất level cao hơn (ví dụ `account` B1+B2 → chỉ còn B1; `arm` A1+C1 → A1). Chi tiết: `01_word_extraction/cefr_collapse_report.csv`.

- [ ] **A. Giữ nguyên** *(đề xuất tạm thời)* — nếu app chỉ dùng 1 level/từ để xếp độ khó.
- [ ] **B. Nâng schema lưu CEFR theo sense/entry** — nguồn đã có sẵn trong `pdf_entries_5000.csv`; cần đổi `dictionary.db` (thêm cột/bảng) và rebuild, ảnh hưởng hợp đồng dữ liệu với app.

Chỉ chọn B nếu app thực sự cần phân biệt độ khó giữa các nghĩa của cùng một từ.
- CEFR theo từ, sau khi theo từ thì sẽ xét tới mặt nghĩa của từ.
---

## 3. Xác nhận xoá các file không tái tạo được

Theo `04_next_plan/cleanup_ledger.md`, các file sau **chưa bị xoá** vì cần bạn xác nhận:

- [ ] `context_tmp(1..3)` — bản ghi 3 lần chạy context (24.584 dòng mỗi file), không script nào tái tạo được.
- [ ] `tmp` — output của `query_meanings.py`, đầu vào cho bước review thủ công.
- [ ] `ctx_input/` — 36 file chunk của 3 lần chạy context.
- [ ] `dataset/sql_query_example.ts`, `dataset/sql_test.ts` — thí nghiệm TS tay, không ai reference.

Đề xuất: giữ `context_tmp(1..3)` + `tmp` thêm một thời gian; có thể xoá `dataset/sql_*.ts` ngay nếu bạn không dùng.
xóa context_tmp(1...3), tmp và ctx_input/
---

## 4. Năm câu hỏi backend (trích `docs/backend-design.md` §10)

- [ ] 1. Daily new-item cap mặc định (spec gợi ý ~15/ngày) — chốt số cụ thể. // không cần
- [ ] 2. Rating flashcard: nhị phân (nhớ/không) hay 4 mức `again/hard/good/easy`? (Đề xuất 4 mức để SM-2 phát huy.) // 4 mức
- [ ] 3. UX màn Review (mỗi lần một thẻ?) và Progress (chỉ số đếm hay thêm streak/heatmap?). // review mỗi lần 1 thẻ, progress có thanh progress, chỉ số đếm/hoàn thành
- [ ] 4. `minSdk` / `targetSdk`, thiết bị mục tiêu, phiên bản Kotlin/Compose/Room. /// android 10
- [ ] 5. Xác nhận quy ước `db_metadata(dictionary_version)` và 3 index — không trộn DB cũ/mới. ///

Xem đầy đủ: `04_next_plan/backend_open_questions.md` và `04_next_plan/backend_design.md`.

---

## 5. Có thay `words.txt` / `words2.txt` bằng `dictionary/words.txt`?

- Tập từ **giống hệt** (4.953 spelling), nên thay hay không cũng không đổi dữ liệu DB.
- Đề xuất: **không thay**. Giữ `dictionary/words.txt` làm bằng chứng/nguồn tham chiếu; pipeline hiện tại đã ổn định. Nếu sau này muốn pipeline đọc trực tiếp từ PDF-extracted list thì mới tính.
// tôi đã thay bằng dictionary/words.txt
---

## Thứ tự đề xuất

1. Chốt **(1)** và **(4)** — ảnh hưởng thiết kế app.
2. Chốt **(3)** — dọn repo.
3. Chốt **(2)** — quyết định có đổi schema CEFR hay không.
4. Commit `AGENTS.md` + folder `need_review/` (nếu muốn lưu vào git).
5. Bắt đầu Android backend sau khi các mục trên được chốt.
