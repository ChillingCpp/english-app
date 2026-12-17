# CEFR_PREDICTION — Dự đoán CEFR theo từng **nghĩa** (sense)

Cùng cấp với `SuperTask.md` / `combines_task.md`. Đây là **instruction** (kế hoạch + thuật toán), chưa thực thi. CEFR cho sense đang nằm ở cột `senses.cefr`; tài liệu này định nghĩa cách **dự đoán đúng mức cho mỗi nghĩa** và cách **flag** nghĩa không phân loại được.

## 0. Trạng thái

| Hạng mục | Giá trị |
|---|---|
| Script hiện có | `db_building/extract_cefr.py` (word-level) → `db_building/build_sense_cefr.py` (sense-level) |
| Nguồn từ vựng | `cefr_map.json` (word → A1..C1, lấy mức **dễ nhất**) |
| Nguồn tham chiếu | **OALD** (Oxford) per-sense, **Cambridge Dictionary** per-sense, Oxford Dictionary, LDOCE sense list, `entry_ref` (sense canonical) |
| Cột đích | `senses.cefr` (`A1..C2`, hoặc `NULL` = chưa phân loại) |
| Danh sách flag | `db_building/review_flags.json` (key dạng `word|sense_order-1`) |
| DB | `db_building/dataset/vocabulary.sqlite` |

## 1. Vấn đề

CEFR trong bảng `words` (và `cefr_map.json`) là **word-level** và lấy **mức dễ nhất** của cả từ. Điều đó **sai cho nghĩa** vì một từ nhiều nghĩa có nhiều mức khác nhau.

Ví dụ đúng tinh thần của user:

- Tra `oxfordlearnersdictionaries.com` cho **`deal`** → từ mang **A2** (nghĩa "thoả thuận", phổ thông nhất).
- Nhưng **`deal` = gỗ tùng/gỗ thông** (chuyên ngành gỗ, xây dựng) là sense **C2** hoặc **không phân loại** — OALD không gán `cefr` cho sense "wood".
- Nếu không phân loại được ⇒ **flag**, **không bịa** mức.

⇒ CEFR phải gán **theo nghĩa**, không theo từ. `words` giữ nguyên, chỉ `senses.cefr` được quản lý ở đây.

## 2. Nguồn dữ liệu (thứ tự ưu tiên)

Ba từ điển chuẩn, được công nhận rộng rãi, dùng theo thứ tự ưu tiên (đối chiếu chéo khi lệch nhau):

1. **`entry_ref.sense_id`** — sense được Oxford chọn làm entry chính thức của từ; mang CEFR cấp entry. Độ tin cao nhất.
2. **Oxford (OALD)** per-sense (`oxfordlearnersdictionaries.com/definition/english/{word}_{n}`) — thuộc tính `cefr` **cho từng sense**. Đây là **nguồn chính** để dự đoán sense-level. Kèm `ox3000` (dấu *Oxford 3000*).
3. **Cambridge Dictionary** per-sense (`dictionary.cambridge.org/dictionary/english/{word}`) — nhãn CEFR (A1–C2) gắn theo từng nghĩa. **Đối chiếu chéo** với OALD.
4. **Oxford Dictionary** (`oxforddictionaries.com`) — tra nghĩa + mức độ phổ thông để xác nhận.
5. **LDOCE** sense list (phụ trợ) + marker tần suất S1/S2/W1… khi cần.
6. **`cefr_map.json`** — word-level, chỉ dùng làm fallback khi sense phụ không có chứng cứ riêng.
7. **WordNet** (`db_building/dataset/wordnet_dictionary/`) — chỉ để phân biệt hai sense có cùng gloss (≠ synset ⇒ không gộp), **không** dùng để gán CEFR.

> **Khi các nguồn lệch nhau:** lấy mức **cao hơn** (an toàn cho người học) và ghi lý do để user duyệt — **không** tự hạ mức.

## 3. Thuật toán dự đoán CEFR theo sense

Áp cho **từng sense** (không theo `words.cefr`). Xét lần lượt, dừng ở điều kiện đầu tiên khớp:

- **R0 — Canonical (entry_ref):** nếu `entry_ref.sense_id = sense.id` và `status='ready'` và có `cefr` hợp lệ ⇒ lấy đúng mức đó.
- **R1 — OALD + Cambridge per-sense:** nếu tìm được sense tương ứng trên OALD **hoặc** Cambridge và nguồn đó có gán `cefr` ⇒ lấy mức **cao nhất** quan sát được cho sense đó (không hạ xuống cho "đẹp"; nếu hai nguồn lệch nhau thì lấy mức cao hơn). Đây là chỗ bắt được `count_2 #4 crime = C2`, `iron_1 #5 golf = C2`, `point_1 #18 railway = C2`, `double_6 #5 doubles = C1`.
- **R2 — Word-level fallback:** sense phụ (`sense_order > 1`) không có chứng cứ riêng ⇒ lấy `cefr_map.json` của từ **+1 bậc** (leo thang), nhưng **không vượt C1** (C2 dành cho nghĩa cổ/hiếm — xem R3).
- **R3 — Marker cổ/ít dùng trong gloss:** nếu gloss chứa dấu hiệu cổ/xưa/ít dùng/lóng/văn học ⇒ **C2**. Regex hiện dùng trong `build_sense_cefr.py`:
  `cổ|xưa|ít dùng|hiếm dùng|không dùng nữa|lỗi thời|từ cũ|nghĩa cũ|từ lóng|thông tục|lóng|văn học|thơ ca|thi ca`
- **R4 — Không phân loại:** nếu **không** có `entry_ref`, **không** có OALD sense, và **không** có mức word-level ⇒ **KHÔNG đoán bừa**. Gán `NULL` và **flag** (mục 4).

## 4. Quy tắc flag (nghĩa không phân loại được)

Khi một sense rơi vào R4 — hoặc khi OALD/LDOCE **không gán `cefr`** cho nó và cũng không có dấu hiệu cổ rõ ràng (ví dụ sense "wood" của `deal`, nghĩa rất chuyên ngành) — **ghi vào danh sách riêng** để người duyệt quyết:

- Key: `word|sense_order-1` (0-based index trong sense list gốc của batch — **không** đổi bởi việc đánh lại `sense_order`).
- Nơi ghi: `db_building/review_flags.json` mục `"flags"`, mỗi phần tử `{batch, key, word, meaning_vi, reason}`.
- `reason` nêu rõ: "OALD/LDOCE không gán CEFR cho nghĩa này" kèm ví dụ.
- Sense bị flag vẫn giữ trong DB với `senses.cefr = NULL` (chưa phân loại), **trừ khi** user quyết xoá hẳn (xem `combines_task.md` §3 Tầng D).

> Câu user đã ghi trong `combines_task.md`: *"nếu nghĩa của từ ( sense ) không thể phân loại theo `cefr` thì flag lại, danh sách riêng"* — mục 4 này chuẩn hoá đúng câu đó.

## 5. Ví dụ chuẩn: `deal`

| | Word-level | OALD per-sense | Kết quả |
|---|---|---|---|
| deal = thoả thuận | A2 | `deal_2 #1 business agreement` **B1** (ox3000) | giữ (B1) |
| deal = đối xử | A2 | `deal_2 #2 treatment` **B2** (ox3000) | **B2** |
| deal = chia bài | A2 | `deal_1 #1 cards` (không cefr) | theo R2/R4 |
| deal = gỗ tùng/thông | A2 | `deal_2 #4 wood` (**không cefr**) | **C2 / không phân loại ⇒ flag** |

⇒ `deal` word-level = A2 nhưng sense "wood" **không** được hưởng A2: hoặc **C2** (chuyên ngành gỗ), hoặc **flag**. Đây là ca kiểm thử bắt buộc.

## 6. Pipeline chạy

Đúng thứ tự trong rebuild (`create_vocabulary_db.py` → …):

1. `py extract_cefr.py` → cập nhật `cefr_map.json` (word-level) từ 2 PDF Oxford trong `dictionary/`.
2. `py import_to_db.py` → tạo sense.
3. `py build_entry_ref.py` → tạo `entry_ref` (sense canonical + POS/CEFR cấp entry).
4. `py build_sense_cefr.py [--dry-run]` → gán `senses.cefr` theo thuật toán mục 3. **Idempotent**, chỉ `UPDATE`.
5. `py build_sense_aliases.py` **sau** bước 4.

Biến môi trường: `VOCAB_DB` (mặc định `dataset/vocabulary.sqlite`). Chạy trong `db_building/`.

## 7. Thu thập chứng cứ OALD + Cambridge (method)

**OALD** — script tham chiếu: `oald_dump.py` (TMP). Với mỗi từ, duyệt `n = 1..8`:

```
GET https://www.oxfordlearnersdictionaries.com/definition/english/{word}_{n}
```

Parse `h1.headword`, `span.pos`; duyệt `h2.shcut` (signpost) và `li.sense` (một nghĩa mỗi `li`):

- `el.get('sensenum')` — số thứ tự nghĩa (`?` = idiom/cụm từ ⇒ **loại**, không map vào sense).
- `el.find('span','def')` — định nghĩa; `span.grammar` — hộp ngữ pháp.
- `el.get('cefr')` — **CEFR theo nghĩa** (`a1..c2`) ← nguồn chính của R1.
- `el.get('ox3000') == 'y'` — dấu Oxford 3000.
- URL `{word}_{n}`: `n` đếm theo thứ tự POS page (noun/verb/adj…). Mức hiển thị ở cấp từ là **dễ nhất**; `cefr` theo sense có thể cao hơn nhiều.

Giới hạn: trang có thể chặn/đổi DOM ⇒ nếu fetch lỗi thì **flag**, không suy diễn.

**Cambridge Dictionary** — đối chiếu chéo. URL `https://dictionary.cambridge.org/dictionary/english/{word}`:
mỗi nghĩa (block `.entry-body__el` / `div.pr.dsense`) mang nhãn CEFR trong `.epp-xref` (chuỗi `A1..C2`) khi từ thuộc khung người học. Lấy nhãn **theo nghĩa** để so với OALD; lệch ⇒ lấy mức cao hơn (mục 2). Trang có thể chặn bot (Cloudflare) ⇒ fetch lỗi thì **flag**.

## 8. Nghiệm thu

- Mỗi sense có `senses.cefr` ∈ `{A1,A2,B1,B2,C1,C2}` **hoặc** `NULL` kèm đúng 1 key flag.
- Ca `deal` (wood) và các ca OALD C2 (`count` crime, `iron` golf, `point` railway) **không** bị gán A2/B1.
- Không sense nào nhận mức **thấp hơn** mức OALD/Cambridge per-sense đã có chứng cứ.
- Khi OALD và Cambridge lệch mức: kết quả = mức **cao hơn**, kèm `reason` ghi rõ hai mức.
- `words.cefr` không đổi; không file nào ghi vào `batch_output/`/`batch_input/`.
- Chạy `build_sense_cefr.py --dry-run` in ra danh sách sẽ đổi trước khi ghi thật.

## 9. Ngoài phạm vi

- Không sửa `words.cefr`, không sửa `cefr_map.json` bằng tay (sinh từ PDF).
- Không gộp/xoá sense ở đây — việc đó thuộc `combines_task.md`.
- Không bịa mức cho nghĩa chuyên ngành hiếm: **flag**, không đoán.
