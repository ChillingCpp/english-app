# CEFR_PREDICTION — Dự đoán CEFR theo từng **nghĩa** (sense)

Instruction đi kèm `combines_task.md` (chưa thực thi). `words.cefr` giữ nguyên; tài liệu này quản lý `senses.cefr`.

## 0. Trạng thái

| Hạng mục | Giá trị |
|---|---|
| Nguồn map | `db_building/cefr_map.json` — **map theo sense** `"word\|sense_order"` (1-based), 28 key, 0 C2, sinh bởi `TMP/make_cefr_sense.py` |
| Nguồn tham chiếu | OALD per-sense · Cambridge Dictionary per-sense · **EVP** per-sense (guideword) · Oxford Dictionary · LDOCE · `entry_ref` (có điều kiện) |
| Cột đích | `senses.cefr` (`A1..C2` hoặc `NULL`) |
| Flag | `db_building/review_flags.json`, key `word\|sense_order-1` (0-based) |
| Script cũ | `build_sense_cefr.py` còn R2/R3 lỗi (kế thừa word-level, suy C2 từ gloss) — **không dùng** cho tới khi sửa |

## 1. Vấn đề

CEFR của `words` là **word-level, mức dễ nhất** — sai cho từ nhiều nghĩa. `deal` = A2 (thoả thuận) nhưng `deal` = gỗ tùng/thông là nghĩa chuyên ngành, OALD không gán CEFR ⇒ phải **flag**, không bịa. `dress` "đẽo gọt gỗ/đá" từng bị gán A2 vô cớ do kế thừa từ `dress`. ⇒ CEFR phải theo **từng nghĩa**.

## 2. Nguồn dữ liệu — **ưu tiên CEFR per-sense: Cambridge → OALD → EVP** (2026-12-19)

Thứ tự áp cho từng sense: nguồn **đầu tiên gán nhãn cho chính sense đó** thắng; nguồn không gán nhãn cho sense thì bỏ qua, không chặn nguồn sau:

1. **Cambridge Dictionary** (`dictionary.cambridge.org/dictionary/english/{word}`) — nhãn A1–C2 theo từng nghĩa. **Ưu tiên 1**.
2. **OALD** (`oxfordlearnersdictionaries.com/definition/english/{word}_{n}`) — thuộc tính `cefr` per-sense + `ox3000`. **Ưu tiên 2**.
3. **English Vocabulary Profile (EVP)** (`englishprofile.org/?menu=evp-online`) — khung A1–C2 của Cambridge University Press & Assessment, gán mức **theo từng nghĩa** qua cột **Guideword** (`abandon | LEAVE` = B2, `abandon | STOP DOING` = C1). Bản British/American, ~15,700 entry (kể cả phrase/idiom). Cách tra + giới hạn: §7.3. **Ưu tiên 3** — chỉ tra tay khi Cambridge + OALD đều không nhãn cho sense đó.
4. **`entry_ref.sense_id`** — legacy R0 (chỉ dùng khi chốt 3 reports trước 2026-12-19, sense không có chứng cứ per-sense). **DB mới không còn `entry_ref`** ⇒ không dùng R0 cho phần còn lại.
5. **Oxford Dictionary** (`oxforddictionaries.com`), **LDOCE** (sense list, tần suất S1/S2/W1) — chỉ tham khảo, không gán CEFR.

> **WordNet đã bị loại** (2026-12-18): không dùng cho CEFR, cho gloss, hay cho **sự tồn tại** của sense — hợp với xử lý AI, không phù hợp người học. Chỉ còn là dependency kỹ thuật của `build_sense_aliases.py`.

> **Lệch nguồn (2026-12-19)**: bỏ "lấy mức cao hơn"/"mức cao nhất". Ưu tiên tuyệt đối **Cambridge → OALD → EVP**: Cambridge có nhãn cho sense ⇒ lấy Cambridge (kể cả thấp hơn OALD); Cambridge không nhãn ⇒ xét OALD; cả hai không nhãn ⇒ xét EVP. Hết nhãn cho chính sense đó ⇒ **`NULL` + flag**, không kế thừa mức của từ. Ví dụ: `fan 5151` Cambridge B1, OALD C1 ⇒ **B1**; `mark 8942` Cambridge A2, OALD B1 ⇒ **A2**; `step 14808` Cambridge B1, OALD B2 ⇒ **B1**.

## 3. Thuật toán (áp cho từng sense, xét lần lượt, dừng ở điều kiện đầu tiên khớp)

- **R0 — canonical (entry_ref), legacy:** chỉ áp cho 3 reports chốt trước 2026-12-19; DB mới không còn `entry_ref` ⇒ **không áp dụng** cho phần còn lại.
- **R1 — ưu tiên per-sense Cambridge → OALD → EVP:** nguồn **đầu tiên** trong thứ tự này gán `cefr` cho **chính sense đó** ⇒ lấy đúng mức đó, dừng. Cambridge có nhãn ⇒ thắng OALD/EVP dù thấp hơn. Ví dụ: `fan` quạt điện `5151` Cambridge B1, OALD C1 ⇒ **B1**; `mark 8942` Cambridge A2, OALD B1 ⇒ **A2**; `step 14808` Cambridge B1, OALD B2 ⇒ **B1**; `point_1 #12 sharp end` Cambridge `SHARP END` = B2 ⇒ **B2**.
- **R2 — fallback word-level:** **ĐÃ BỎ** (không lấy `words.cefr`/map word-level +1, cap C1 gán cho sense).
- **R3 — C2:** **ĐÃ BỎ việc xoá sense C2** (2026-12-19). **C2 chỉ khi một nguồn gán C2 cho chính sense đó** (theo ưu tiên R1) ⇒ **giữ sense**, `senses.cefr='C2'`, ghi flag trong `review_flags.json` (lý do "C2 — ẩn khỏi học tập"); checker app ẩn C2 và NULL khỏi phần học, vẫn hiện khi tra từ điển. Không suy C2 từ gloss, không lấy C2 của từ.
- **R4 — không phân loại:** không nguồn nào gán nhãn cho chính sense đó ⇒ `cefr = NULL` + flag (§4).

## 4. Flag & ẩn khỏi phần học

- Key `word|sense_order-1` (0-based, không đổi bởi việc đánh lại `sense_order`).
- Ghi `review_flags.json` → `flags[]`: `{batch, key, word, meaning_vi, reason}`; `reason` ghi rõ nguồn đã tra (vd "OALD/Cambridge không nhãn cho nghĩa này") hoặc "C2 — ẩn khỏi học tập".
- **NULL** (`cefr IS NULL`) và **C2** (`cefr='C2'`) vẫn giữ trong DB, hiện đầy đủ trong tra từ điển, nhưng **không vào phần học của app** bằng **1 checker đơn giản trong app**: lọc mức học được `s.cefr IN ('A1','A2','B1','B2','C1')` ở `sensesByContextAndLevel`, `levelCountsForContext`, `firstSenses` (seed hàng đợi review), `contextsWithCounts`/`counts`. Không thêm cột DB.
- Chỉ sense Tầng D (không có nghĩa trong cả 3 nguồn, đã fetch OK cả 3) mới bị xoá khỏi DB.

## 5. Ca chuẩn

| | Word-level | OALD per-sense | Kết quả |
|---|---|---|---|
| deal = thoả thuận | A2 | `deal_2 #1` **B1** | B1 |
| deal = đối xử | A2 | `deal_2 #2` **B2** | **B2** |
| deal = chia bài | A2 | `deal_1 #1` không cefr | **NULL + flag** |
| deal = gỗ tùng/thông | A2 | `deal_2 #4` không cefr | **NULL + flag** |
| dress = đẽo gọt gỗ/đá, hồ vải, thuộc da | A2 | `dress_2 #8` không cefr | **NULL + flag** |
| dress = băng bó, đắp thuốc | A2 | `dress_2 #5` **C1** | **C1** |

## 6. Pipeline rebuild

1. `py extract_cefr.py` → map CEFR **word-level** từ PDF Oxford (cho `words.cefr`). `cefr_map.json` đã là map sense ⇒ xuất word-level ra file riêng (vd `cefr_word_map.json`) trước khi chạy `import_to_db.py` (nếu không `cefr_map.get(word)` trả `None` và xoá `words.cefr`).
2. `py import_to_db.py` → sense. 3. `py build_entry_ref.py` → entry_ref.
4. Áp bảng CEFR per-sense (`combines_task.md` §5 B4) — `build_sense_cefr.py` cũ **không dùng** cho tới khi sửa theo §3.
5. `py build_sense_aliases.py` sau bước 4.

Chạy trong `db_building/`; env `VOCAB_DB`.

## 7. Thu thập chứng cứ (method)

**OALD** — `oald_dump.py` (TMP), `GET .../definition/english/{word}_{n}`, `n = 1..8`. Parse `span.pos`; `h2.shcut` (signpost); `li.sense`: `sensenum` (`?` = idiom ⇒ loại), `span.def`, `span.grammar`, `cefr` attr (nguồn ưu tiên 2), `ox3000='y'`.
**Cambridge** — `dictionary.cambridge.org/dictionary/english/{word}`; nhãn CEFR trong `.epp-xref` theo từng block nghĩa (`.entry-body__el` / `div.pr.dsense`); trang chặn bot (Cloudflare, trả 403) ⇒ phải bypass.

**Bypass Cambridge (2026-12-19) — chuỗi fallback từ dễ → khó, giữ tất cả, thử lần lượt:**
1. `r.jina.ai` reader mặc định (`https://r.jina.ai/https://dictionary.cambridge.org/dictionary/english/{word}`).
2. `r.jina.ai` có API key + `x-no-cache: true` / `x-engine: browser` (tránh cache lỗi, tránh engine curl bị challenge).
3. `r.jina.ai` + `x-proxy: auto` hoặc `x-proxy-url` (proxy xoay vòng của Jina / proxy riêng).
4. Self-host Jina Reader OSS (Docker `ghcr.io/jina-ai/reader:oss`) + proxy riêng.
5. Dịch vụ unblocker/scraping API có credit free: Firecrawl, ScraperAPI, ScrapingBee, ZenRows, Bright Data Unlocker, Oxylabs, Crawlbase.
6. Trình duyệt thật headless (`Playwright`/`Patchright`/`curl_cffi` giả TLS Chrome) + residential/ISP proxy.
7. Nguồn thay thế/archive: snapshot Wayback Machine (`web.archive.org`), Common Crawl, dataset có sẵn trên GitHub/HuggingFace, proxy translate.goog.

Thứ tự trên chỉ là **thứ tự thử trước sau**; không loại bỏ giải pháp nào — cái trước fail thì tự động fallback xuống cái sau. Chỉ khi **cả chuỗi** fail cho một từ mới coi là "nguồn không lấy được" ⇒ ghi vào file manual-check (§7.4), **không** kết luận sense vắng mặt, **không** xoá Tầng D vì vắng mặt.

### 7.3 English Vocabulary Profile (EVP)

- **URL**: `https://englishprofile.org/?menu=evp-online&dict=uk` (British) / `&dict=us` (American).
- **Cột**: `Base Word | Guideword | Level | Part of Speech | Topic | Details`; **15,696** entry UK / **15,389** US.
- **Guideword = định danh nghĩa** ⇒ khớp guideword với gloss mới tính; chỉ khớp từ/POS là không đủ. Ví dụ: `a | NOT PARTICULAR | A1`, `a | AMOUNTS | A2`, `abandon | LEAVE | B2`, `abandon | STOP DOING | C1`, `a balanced diet/meal | B2 | phrase`.
- **Cách lấy**: gõ Base Word vào ô Search (trong trình duyệt) → ghi lại đúng `Base Word + Guideword + Level + POS`.
- **Giới hạn (kiểm 2026-12-18)**: SPA Bubble.io, tìm client-side. Fetch thẳng = shell JS ~15 KB; `r.jina.ai` chỉ render 20 hàng đầu không lọc (`&search=`, `&word=`, `&page=` bị bỏ qua); `/evp/{word}`, `/wordlists`, `/wordlists/evp`, `sitemap.xml`, `/api/1.1/obj/*` = 404; `evp.englishprofile.org` chết; browse MCP offline. ⇒ **tra tay trong trình duyệt**; không mở được trang thì không coi là đã tra EVP.
- **Vai trò**: nguồn ưu tiên 3 (sau Cambridge và OALD). Chỉ xét khi Cambridge + OALD đều không gán nhãn cho chính sense đó; có entry đúng guideword ⇒ lấy mức EVP (kể cả thấp hơn nguồn khác). Không có entry cho nghĩa đó ⇒ không phải chứng cứ. EVP C2 cho chính nghĩa ⇒ giữ sense C2 + flag ẩn khỏi phần học (không xoá).

### 7.4 Khi cả 3 nguồn HTTP request fail — file manual-check

Fetch fail (403/429/timeout/5xx/proxy lỗi) **không phải** "nguồn không có nghĩa". Nếu Cambridge, OALD và EVP đều fail cho một từ:
- **Không** xoá sense nào của từ đó theo Tầng D (không chứng minh được vắng mặt);
- Sense chưa có nhãn CEFR ⇒ `cefr = NULL` + flag ẩn khỏi học;
- Ghi từ đó vào **2 file** để user tự kiểm tra thủ công:
  - `db_building/evidence_cache/MANUAL_CHECK.md` — bảng dễ đọc (word, batch, nguồn/URL/status, sense id, order, pos, gloss, cefr_user, note);
  - `db_building/evidence_cache/MANUAL_CHECK.json` — cùng dữ liệu dạng máy đọc: `{generated_at, items:[{word, batch, sources:{cambridge:{url,status,error}, oald:{...}, evp:{...}}, senses:[{id, sense_order, pos, gloss, cefr_auto, cefr_user, note}]}]}`.
- Từ trong MANUAL_CHECK được tra lại khi bypass chạy được, hoặc user tự tra và ghi `cefr_user`; khi áp lại theo R1/R4.

## 8. Nghiệm thu

- Mỗi sense: `cefr` ∈ `{A1..C2}` hoặc `NULL` + đúng 1 flag (mỗi sense NULL hoặc C2 đều có flag ẩn khỏi học tập).
- `deal` (wood), `dress` (đẽo gọt) không được gán A2/B1 kế thừa.
- CEFR lấy theo ưu tiên **Cambridge → OALD → EVP** (nguồn đầu tiên gán nhãn cho chính sense đó thắng; không lấy MIN/MAX giữa các nguồn); `reason` ghi rõ nguồn + mức.
- **C2 theo nguồn được GIỮ LẠI** + flag hidden-from-learning (không xoá Tầng D; `stamp` 14635 giậm chân vẫn sống, `stamp` 14641 gộp vào 14635).
- **Cả 3 nguồn HTTP request fail** (không fetch được) ⇒ không xoá theo Tầng D nhánh vắng mặt; sense để `NULL` + flag + ghi vào `evidence_cache/MANUAL_CHECK.md` & `MANUAL_CHECK.json` cho user tự tra.
- Evidence EVP ghi đủ `Base Word + Guideword + Level + POS`; không bịa guideword.
- Mỗi sense giữ lại có đúng 1 example (`MIN(id)`); riêng newsense `chip` giữ 3 example như `reports.md`. `words.cefr` không đổi; không ghi `batch_input/`/`batch_output/`.
- `cefr_map.json`: 28 key `word|order`, 0 key C2, không key word-level trần (legacy; không sửa trong đợt áp DB).

## 9. Ngoài phạm vi

- Không sửa `words.cefr`; không sửa `cefr_map.json` bằng tay (sinh bởi `TMP/make_cefr_sense.py`). Không gộp/xoá sense ở đây (`combines_task.md`).
- Không bịa mức cho nghĩa hiếm; không suy C2 từ gloss: thiếu chứng cứ ⇒ `NULL` + flag. Nghĩa quá cổ/kì lạ/không có trong bất kỳ từ điển đối chứng nào (OALD, Cambridge, EVP — **đã fetch được** và xác nhận vắng mặt ở cả 3) thì xoá hẳn (Tầng D, `combines_task.md` §3), không giữ `NULL`. Sense C2 **không** bị xoá.
- Ẩn C2/NULL khỏi phần học chỉ dùng **1 checker đơn giản trong app** (`s.cefr IN ('A1','A2','B1','B2','C1')`); không thêm cột `learnable` vào DB; tra từ điển vẫn hiện đủ sense.
