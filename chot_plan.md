# KẾ HOẠCH CHỐT TOÀN BỘ DATABASE — 30 từ đã duyệt + ~4,926 từ còn lại (tạo `vocabulary1.sqlite`)

> Trạng thái: **CHỜ CHỐT CUỐI** — chưa chạy bất kỳ lệnh ghi DB nào.
> Căn cứ: `CEFR_prediction.md` + `combines_task.md` + 3 reports đã duyệt (`reports.md`, `reports2.md`, `reports3.md`) + **rule mới user chốt 2026-12-19** (ưu tiên nguồn CEFR, C2 giữ + ẩn khỏi học, xử lý khi cả 3 nguồn HTTP fail).
> **Tên file DB (đã chốt):**
> - Nguồn chỉ đọc (backup): `db_building/dataset/vocabulary_backup.sqlite` — user đã tự đổi tên từ `vocabulary.sqlite`; SHA256 `1222307EF96C17596B2D6471CB496A6D21DA75D785BDFC83209AE342E1E7E118`, 23,166,976 B.
> - File build ra: `db_building/dataset/vocabulary1.sqlite` → sau khi verify xong **đổi tên thành `vocabulary.sqlite`** để app dùng.
> - App vẫn đọc `../db_building/dataset/vocabulary.sqlite` (không sửa đường dẫn), bump `versionCode` để máy cài lại asset.
> - `vocabulary_backup.sqlite` **không bao giờ bị ghi** trong suốt kế hoạch.

---

## 0. Nguyên tắc chung

1. **Hai phạm vi**:
   - **Phạm vi A — 30 từ trong 3 reports**: áp quyết định đã chốt, **có điều chỉnh theo rule mới** (3 ô CEFR đổi do ưu tiên Cambridge trước; 4 sense C2 được phục hồi thay vì xoá; 14641 gộp vào 14635 — xem §0.2).
   - **Phạm vi B — ~4,926 từ còn lại** (23,621 sense chưa xử lý): xử lý theo cùng phương pháp (CEFR per-sense, gộp cùng-pos, gloss rõ ràng, NULL+flag, Tầng D) nhưng **không sinh report markdown** — quyết định ghi JSON theo batch, qua validator + **user duyệt từng batch** trước khi ghi DB.
2. **CEFR — thứ tự ưu tiên (rule mới, thay cho "lệch lấy cao hơn" cũ)**:
   - Mỗi sense, xét theo thứ tự **Cambridge → OALD (Oxford) → EVP**; nguồn **đầu tiên có nhãn CEFR cho chính sense đó** thắng. Nguồn không gán nhãn cho sense thì bỏ qua, sang nguồn kế.
   - Không kế thừa mức của từ; không tự chế; EVP chỉ tra tay bổ sung khi Cambridge + OALD đều không nhãn.
   - Nguồn **HTTP request fail** = chưa biết, **không phải vắng mặt**: dùng nguồn kế có nhãn; sense còn lại không nhãn ⇒ `NULL` + flag + danh sách chờ crawl lại. Nếu **cả 3 nguồn đều HTTP fail** cho một từ ⇒ **không xoá** sense nào theo "vắng mặt", flag sense chưa rõ và **xuất file cho user tự kiểm tra thủ công**.
3. **Giữ lại**: (a) sense **có CEFR** (kể cả **C2**), (b) sense **chưa chốt** ⇒ `cefr = NULL`. Sense gộp vào anchor và sense **xoá Tầng D** mới biến khỏi DB.
4. **Tầng D (chỉ còn 1 nhánh)**: sense **không có nghĩa trong cả 3 nguồn OALD + Cambridge + EVP** ⇒ xoá hẳn. **Bỏ nhánh 1 (nguồn gán C2 ⇒ xoá)**: sense C2 được **giữ lại**, ghi flag **không đưa vào học tập trong app**, vẫn hiện trong tra từ điển.
5. **Ẩn khỏi học tập trong app** (NULL và C2) — **đã chốt: chỉ cần 1 checker đơn giản trong app, KHÔNG thêm cột DB**: giữ row trong DB; tra từ điển (`getWord`, `search`) hiện đủ mọi sense. Phần học dùng **1 điều kiện dùng chung** `s.cefr IN ('A1','A2','B1','B2','C1')` (helper/SQL clause trong `SqliteDictionaryRepository`) áp cho `sensesByContextAndLevel`, `levelCountsForContext`, `firstSenses` (chặn seed review queue của `DefaultReviewService`) và các query đếm phục vụ học (`contextsWithCounts`/`counts` nếu tính cho màn học). Sense `NULL` và `'C2'` bị loại khỏi mọi luồng học; không đổi schema DB.
6. **Backup bất biến**: `vocabulary_backup.sqlite` chỉ đọc. Toàn bộ sửa đổi trên **`vocabulary1.sqlite`** (bản copy), **1 transaction duy nhất**, chỉ chạy MỘT lần ở cuối (Pha 4) sau khi mọi batch đã `approved`.
7. **`entry_ref` KHÔNG có trong DB mới**: `DROP TABLE entry_ref` + xoá `db_metadata.entry_ref_ready`; dữ liệu entry_ref chỉ còn trong backup. App không tham chiếu bảng này (grep `app_dev/`: 0 match).
8. Không đánh lại `sense_order` toàn DB (giữ key flag `word|order-1`); chỉ chip renumber (chip không có flag key nào).

### 0.2 Chênh lệch phạm vi A do rule mới (đã rà soát)
- **3 ô CEFR đổi vì ưu tiên Cambridge trước OALD** (đều thuộc reports3 / dec3):
  - `fan` **5151**: C1 → **B1** (OALD c1, Cambridge B1 — Cambridge thắng).
  - `mark` **8942**: B1 → **A2** (OALD b1, Cambridge A2).
  - `step` **14808**: B2 → **B1** (OALD b2, Cambridge B1).
  - Các trường hợp Cambridge ≥ OALD cũ giữ nguyên; các sense chỉ một nguồn có nhãn giữ nguyên.
- **4 sense C2 trước bị xoá Tầng D nhánh 1 ⇒ phục hồi, giữ + flag ẩn học**:
  - `count` **3158** (OALD count_2 #4 crime = C2) — gloss 'Điểm trong lời buộc tội.', pos N.
  - `face` **5029** (Cambridge RESPECT C2) — 'Thể diện, sĩ diện.', pos N.
  - `mark` **8943** (OALD c2, Đồng Mác) — 'Đồng Mác (tiền Đức).', pos N.
  - `stamp` **14635** (Cambridge stamp verb MOVE FOOT = C2) — 'Giậm (chân).', pos V.
- **`stamp` 14641** ('Giậm chân.', V, trùng nghĩa 14635) trước bị xoá "đi theo anchor C2" ⇒ **ĐÃ CHỐT: gộp làm member của 14635** (cùng word, cùng pos V, cùng nghĩa; giữ anchor 14635 C2 + flag ẩn khỏi học).
- **6 sense C2 đã được giữ trong decisions cũ** (nay flag ẩn học): `address` 309, 312; `court` 3209; `mark` 8939; `order` 10049, 10052. ⇒ Tổng **10 sense C2** trong phạm vi A (124 chốt gồm 10 C2 + 94 NULL = **218 sống**; member **125** — đã gồm 14641→14635; xoá **94**).
- Toàn DB hiện có **302 sense C2** (496 sense_contexts) — phạm vi B sẽ xử lý lại theo rule mới; mọi sense C2 còn lại cũng giữ + ẩn khỏi học.

---

## Pha 0 — Chuẩn bị (không đụng file DB nào)

| # | Việc | Chi tiết |
|---|---|---|
| 0.1 | Kiểm SHA nguồn | Hash `vocabulary_backup.sqlite` = `1222307E…E118`; lệch ⇒ dừng. Dọn file rác `vocabulary.sqlite-shm` / `vocabulary.sqlite-wal` còn sót (nếu user đồng ý). |
| 0.2 | Trích quyết định 30 từ + override rule mới | Gom 3 nguồn vào `TMP\chot_apply.json`: glosses sống; cefr chốt + NULL; merges; deletes; newsense chip (A2 + 3 examples); flag key mới. Áp override: 3 flip (fan 5151, mark 8942, step 14808), phục hồi 4 C2 (3158, 5029, 8943, 14635), gộp 14641→14635, danh sách C2-hidden (10 sense A). Đọc bằng importlib plan1-3, `ast.literal_eval` CHIP/OVR/NUL/GLOSS_FIX trong gen3, json dec2/dec3 — **không** exec gen3. |
| 0.3 | Ánh xạ CEFR phạm vi A | Gốc gen3 (`OVR` 20, `NUL` 26, anchor giữ mức DB) → áp rule mới: Cambridge-first ⇒ 3 flip trên; C2 phục hồi = C2; newsense chip A2; tổng **124 mức chốt + 94 NULL = 218 sống**. Assert 10 sense C2 (6 cũ + 4 phục hồi) đánh dấu hidden. |
| 0.4 | Assert phạm vi A | anchor/member/delete rời nhau; member cùng word_id + cùng pos (trừ `chip`, `deal` đã duyệt); sống 218, member 125, xoá 94; levels ∈ {A1..C2, NULL}; mỗi sense sống ≥ 1 example; 14641 cùng word `stamp` + pos V với 14635. |
| 0.5 | Snapshot số trước | Đếm 8 bảng (gồm `entry_ref`) + `accepted_answers` + `db_metadata` → `TMP\chot_counts_before.json`. |

## Pha 1 — Thu thập chứng cứ cho ~4,926 từ (chỉ đọc, cache được, chạy lại được)

| # | Việc | Chi tiết |
|---|---|---|
| 1.1 | Tìm nguồn có sẵn trước | Theo AGENTS.md: soát GitHub/HuggingFace/dataset nguồn mở đã crawl OALD/Cambridge/LDOCE/EVP trước khi tự crawl; dùng nếu có per-sense CEFR + sense list đạt chất lượng. |
| 1.2 | Crawl OALD | Script kiểu `oald_dump3.py`: `{word}_1.._N` (dừng khi 404), UA Mozilla/5.0, `html.parser`; cache `db_building/evidence_cache/oald/{word}.txt`, ~1 req/s, resume theo file đã có. ~10k trang. |
| 1.3 | Crawl Cambridge | Direct bị Cloudflare chặn 403 (đã kiểm chứng lại). **Cơ chế fallback (đã chốt): xếp thứ tự từ dễ → khó, thử cái dễ nhất trước; fail thì tự động fallback xuống bước kế; giữ TẤT CẢ giải pháp, không loại bỏ bước nào.** Thang fallback: **(1)** `r.jina.ai` mặc định (đơn giản nhất) → **(2)** `r.jina.ai` + API key + header `x-no-cache:true`, `x-engine:browser` → **(3)** `r.jina.ai` + `x-proxy:auto` (gói trả phí, proxy xoay) hoặc `x-proxy-url` (proxy riêng http/https/socks) → **(4)** tự host Jina Reader OSS (`ghcr.io/jina-ai/reader:oss`) + proxy ra ngoài → **(5)** dịch vụ unlocker trả phí: Firecrawl / ScraperAPI / ScrapingBee / ZenRows / Bright Data Web Unlocker / Oxylabs / Crawlbase → **(6)** trình duyệt thật Playwright/Patchright/Puppeteer + stealth + `curl_cffi` giả TLS Chrome + proxy residential/ISP + delay → **(7)** nguồn thay thế/archive: Wayback Machine (`web.archive.org/web/<year>/https://dictionary.cambridge.org/dictionary/english/{word}`), Common Crawl, dataset Cambridge trên HF/GitHub, translate.goog. Mỗi từ: thử lần lượt từ (1) lên; bước nào trả trang Cambridge hợp lệ (có sense/nhãn) ⇒ dừng, cache `evidence_cache/cambridge/{word}.md`; chỉ khi **hết thang** vẫn fail mới ghi `FAILED.txt` + `MANUAL_CHECK` (nếu cả OALD+EVP cũng fail). Retry mỗi bước 2 lần trước khi xuống bước kế. |
| 1.4 | EVP | Chỉ tra bổ sung khi Cambridge + OALD đều không nhãn cho sense nghi ngờ — không crawl hàng loạt (EVP không scrape per-sense tự động được). |
| 1.5 | Quy tắc xử lý chứng cứ (rule mới) | **CEFR:** Cambridge → OALD → EVP, nguồn đầu tiên có nhãn cho chính sense thắng. **Nhánh xử lý sense:** (1) *Có mặt* ở ≥1 nguồn, không nguồn nào gán nhãn ⇒ giữ + `NULL` + flag. (2) *Không có nghĩa ở cả 3 nguồn* (đã fetch thành công cả 3, xác nhận vắng mặt) ⇒ xoá hẳn Tầng D. (3) *Có nguồn gán C2* ⇒ **giữ** + flag ẩn khỏi học tập. **HTTP fail:** fetch fail = chưa biết, không tính là vắng mặt; dùng nguồn kế nếu có nhãn; sense không còn nhãn ⇒ NULL + flag + `FAILED.txt` để crawl lại; **nếu cả 3 nguồn đều HTTP fail cho 1 từ** ⇒ không xoá sense nào của từ đó theo "vắng mặt", flag toàn bộ sense chưa rõ và **xuất file kiểm tra thủ công** `db_building/evidence_cache/MANUAL_CHECK.md` + `MANUAL_CHECK.json` (**đã tạo sẵn 2 file template rỗng, `items: []`**; sẽ điền dần ở Pha 1): word, batch, từng nguồn + URL + HTTP status/error, danh sách sense id/pos/gloss để user tự tra. |

## Pha 2 — Ra quyết định theo batch (phạm vi B)

| # | Việc | Chi tiết |
|---|---|---|
| 2.1 | Đơn vị batch | Theo `batch_input/batch_01..67.json`, xử lý tuần tự 01 → 67; mỗi batch ~50–75 từ. |
| 2.2 | File quyết định | `db_building/chot_decisions/batch_NN.json` schema: `{word: {groups:[{anchor,merge[],pos,gloss}], cefr:{id:[mức,reason]}, delete:[{id,reason}]}}`; sense sống = anchor (kể cả singleton); sense C2 ghi rõ level C2 (tự flag hidden-from-learning); không có nhãn ⇒ không ghi cefr (thành NULL + flag lúc áp). |
| 2.3 | Quy tắc nội dung | Gộp chỉ cùng `pos` (**không** ngoại lệ mới); causative giữ tách; gloss viết lại rõ một nghĩa (rule 2026-12-19); CEFR per-sense **Cambridge → OALD → EVP** (không kế thừa mức từ, không tự chế); C2 giữ + flag; xoá chỉ Tầng D "vắng mặt cả 3 nguồn"; luôn ghi reason kèm nguồn đã tra + trạng thái fetch. |
| 2.4 | Validator mỗi batch | `chot_validate.py`: schema, anchor/member/delete rời nhau, cùng word_id + pos, level hợp lệ, **không có C2 trong delete**, flag-key format, gloss khác rỗng, không đụng 30 từ phạm vi A, id tồn tại DB, từ nằm trong `MANUAL_CHECK` (cả 3 nguồn fail) không được có delete. Batch fail ⇒ sửa xong mới trình duyệt. |
| 2.5 | Checkpoint | Mỗi batch pass validator = mốc an toàn; tiến độ ghi `chot_decisions/PROGRESS.md` (`draft` → `validated` → `approved`). |

## Pha 3 — Duyệt theo từng batch (lặp đến khi batch đạt độ hoàn hảo)

**Quy trình cho MỖI batch (01 → 67), không chuyển batch khi batch hiện tại chưa đạt:**
1. Soạn `batch_NN.json` theo Pha 2 → chạy `chot_validate.py` (phải pass).
2. Trình user **tóm tắt ngắn của batch**: số từ, số sense sống/chốt/NULL/gộp/xoá/C2-hidden; các từ thay đổi lớn; case dễ tranh cãi (sense lạ, gloss khó tách, sense bị xoá, từ nằm trong `MANUAL_CHECK`) kèm reason + nguồn.
3. User phản hồi (duyệt / sửa từng từ). Mọi yêu cầu sửa áp lại vào `batch_NN.json`, chạy lại validator, **trình lại**.
4. Batch chỉ được đánh dấu `approved` trong `PROGRESS.md` khi user nói rõ "batch này đạt". Sau đó mới sang batch kế.
5. Batch đã `approved` không sửa nữa (nếu phát hiện lỗi chéo batch thì mở lại có ghi chú lý do và duyệt lại).

Chỉ khi **cả 67 batch đều `approved`** (và `MANUAL_CHECK` đã được user xử lý hoặc đồng ý để NULL+flag) mới chạy Pha 4.

## Pha 4 — Xây `vocabulary1.sqlite` (1 transaction, gộp cả A + B)

Tiền đề: copy `vocabulary_backup.sqlite → vocabulary1.sqlite`, `PRAGMA foreign_keys=ON`, `BEGIN`.

| # | Bước | SQL/chi tiết |
|---|---|---|
| 4.1 | **Gloss** | `UPDATE senses SET meaning_vi=?` cho mọi sense sống (A: 218; B: theo decisions). |
| 4.2 | **Gộp** | Với từng member (A: 125 gồm 14641; B: đếm lúc chạy): contexts `INSERT OR IGNORE`→anchor; relations retarget dedupe 3 cột; aliases move dedupe; xong `DELETE` member (cascade examples/accepted_answers). Không đụng `entry_ref` (bị drop ở 4.3). |
| 4.3 | **Bỏ `entry_ref`** | `DROP TABLE entry_ref;` + `DELETE FROM db_metadata WHERE key='entry_ref_ready'`. DB mới không có bảng entry_ref; backup vẫn giữ. |
| 4.4 | **Xoá Tầng D** | `DELETE` mọi id trong danh sách xoá (chỉ nhánh "vắng mặt cả 3 nguồn"; A: 94; B: theo decisions); cascade tự động. Không bao giờ xoá sense C2. |
| 4.5 | **Trim example** | Sense sống giữ đúng **1 câu (id nhỏ nhất)** — trừ newsense chip (giữ 3 câu như reports.md). |
| 4.6 | **Newsense chip** | INSERT order 1 + renumber sense chip cũ 2..N. |
| 4.7 | **CEFR** | `UPDATE cefr` cho mọi sense chốt (A: 124 — gồm 3 flip + 10 C2; B: theo decisions) + `SET cefr=NULL` cho sense sống không có quyết định mức (A: 94; B: tính lúc chạy). |
| 4.8 | **Flags** | `review_flags.json` + key xoá + key NULL + **key C2-hidden** (A: 94 xoá + 94 NULL + 10 C2; B: đếm lúc chạy; reason C2 ghi rõ "CEFR C2 — giữ nhưng ẩn khỏi học tập"); ghi atomic; `cefr_map.json` không đụng. |
| 4.9 | **Metadata** | `dictionary_version='3'`, `updated_at` = giờ UTC hiện tại; `schema_version` giữ nguyên. |
| 4.10 | **COMMIT** | Assert trong-transaction pass hết mới commit; lỗi ⇒ `ROLLBACK` + xoá `vocabulary1.sqlite`. |

## Pha 5 — Kiểm chứng (`vocabulary1.sqlite`)

1. **Phạm vi A**: đếm từng từ khớp reports đã chỉnh rule mới: reports.md **71** = 45 chốt + 26 NULL (phục hồi 3158, 14635; 14641 gộp 14635); reports2 **82** = 40 + 42 (phục hồi 5029); reports3 **65** = 39 + 26 (phục hồi 8943) — tổng **218** = 124 + 94. Verify 3 flip: fan 5151 B1, mark 8942 A2, step 14808 B1. Verify 10 sense C2 còn sống + flagged hidden; 14641 không còn row (đã gộp member); gloss/CEFR đúng id.
2. **Phạm vi B**: đếm từ DB đối chiếu decisions đã duyệt 100% (sống/chốt/NULL/gộp/xoá/C2); senses sau = 24,057 − (member + delete) + 1 newsense (A: 125 member, 94 delete); examples/contexts/relations/aliases đối chiếu `chot_counts_before.json` − delta từ decisions. Không sense nào bị xoá chỉ vì C2; mọi C2 còn lại nằm trong danh sách hidden.
3. **`entry_ref`**: `sqlite_master` không có `entry_ref`; backup vẫn còn.
4. **Toàn vẹn**: `integrity_check`, `foreign_key_check` 0 violation, 0 row mồ côi; không sense nào của 30 từ ngoài danh sách sống.
5. **Spot-check 10 sense** in nguyên văn (flip fan 5151, C2 phục hồi 3158/5029/8943/14635, C2 kept 309/10052, NULL, member gộp, newsense chip, 1 sense B).
6. **App dry-run** (sau khi app patch ẩn C2/NULL): chạy đúng các query học `sensesByContextAndLevel`, `levelCountsForContext`, `firstSenses` ⇒ không sense NULL/C2 nào vào bài học/bucket/queue; `getWord` vẫn trả đủ sense C2/NULL cho tra từ điển.
7. **Backup nguyên vẹn**: SHA256 `vocabulary_backup.sqlite` trước = sau.

## Pha 6 — Bàn giao app + đồng bộ tài liệu

1. **App ẩn C2/NULL khỏi học tập — ĐÃ CHỐT: 1 checker đơn giản trong app, không đổi schema DB.** Trong `SqliteDictionaryRepository` thêm 1 điều kiện/helper dùng chung cho CEFR học được: `s.cefr IN ('A1','A2','B1','B2','C1')`; áp vào các query phục vụ học: `firstSenses` (chặn seed review queue của `DefaultReviewService`), `levelCountsForContext` (không trả bucket C2), `sensesByContextAndLevel` (chỉ A1..C1), `contextsWithCounts`/`counts` (đếm sense học được nếu dùng cho màn học). `getWord`/`search` (tra từ điển) **không lọc** ⇒ vẫn hiện đủ sense NULL/C2. Chạy `:app:testDebugUnitTest` + thêm unit test chứng minh NULL/C2 bị ẩn khỏi học nhưng vẫn hiện khi tra.
2. **Đổi tên**: `vocabulary1.sqlite` → `vocabulary.sqlite` (app đọc như cũ); `vocabulary_backup.sqlite` giữ nguyên tên, không ghi/xoá; dọn `vocabulary.sqlite-shm`/`-wal` sót.
3. **Bump `versionCode`** `app_dev/app/build.gradle.kts` (1 → 2) để app copy asset DB mới.
4. **Đồng bộ tài liệu quy tắc**: `CEFR_prediction.md`, `combines_task.md`, `AGENTS.md` **đã cập nhật rule mới ngay 2026-12-19**; còn lại **3 reports** (`reports.md`, `reports2.md`, `reports3.md`) cập nhật sau (3 flip, 4 sense C2 phục hồi, 14641 gộp, C2 flag; bỏ ghi "C2⇒xoá"); cuối cùng cập nhật `AGENTS.md` nhật ký DB mới (`vocabulary.sqlite`, dictionary_version 3, entry_ref bỏ, số liệu cuối, ghi chú `batch_input/` còn tên có số đuôi).
5. Không git commit — user tự quyết.

## Rủi ro & rollback

- Pha 1–3 chỉ sinh file (evidence cache + decisions JSON + MANUAL_CHECK) — sai sửa batch đó, DB chưa hề bị đụng.
- Pha 4 một transaction duy nhất; fail ⇒ rollback + xoá file, không trạng thái nửa vời.
- Verify lệch ⇒ dừng, báo cáo lệch bao nhiêu ở đâu, **không tự vá số**.
- Khối lượng ~4,926 từ × 3 nguồn — chạy nhiều phiên; tiến độ bảo toàn qua cache + decisions + `PROGRESS.md` + `MANUAL_CHECK`.
- Cambridge dễ chặn: có `FAILED.txt` + fallback bypass; từ fail cả 3 nguồn không bị xoá oan.
- Không có `entry_ref` trong DB mới: chỉ ảnh hưởng công cụ curation nội bộ, không thuộc app.

## Quyết định đã chốt

| # | Vấn đề | Chốt |
|---|---|---|
| 1 | Tên DB / app nhận DB | `vocabulary_backup.sqlite` = backup nguồn; build `vocabulary1.sqlite` → đổi tên `vocabulary.sqlite`; app dùng `vocabulary.sqlite`; bump `versionCode` |
| 2 | Duyệt phạm vi B | Theo từng batch, lặp đến khi batch đạt độ hoàn hảo; chỉ sang batch kế khi batch hiện tại `approved` |
| 3 | CEFR per-sense | Ưu tiên **Cambridge → OALD → EVP**; nguồn đầu tiên có nhãn cho chính sense thắng; không kế thừa mức từ; không bịa |
| 4 | Sense C2 | **Giữ lại** + flag **không đưa vào học tập trong app**; vẫn hiện trong tra từ điển (bỏ Tầng D nhánh 1) |
| 5 | Thiếu chứng cứ / HTTP fail | Có mặt nhưng không nguồn nào gán nhãn ⇒ giữ + NULL + flag; không có nghĩa trong cả 3 nguồn (fetch OK) ⇒ xoá Tầng D; **cả 3 nguồn HTTP fail** ⇒ không xoá theo vắng mặt, flag + xuất file cho user tự kiểm tra thủ công |
| 6 | `review_flags.json` | Cập nhật trong Pha 4 (gồm key xoá + NULL + C2-hidden) |
| 7 | `entry_ref` | Không đưa vào DB mới — `DROP TABLE entry_ref`, giữ trong `vocabulary_backup.sqlite` |
| 8 | Cơ chế ẩn C2/NULL khỏi học | **1 checker đơn giản trong app** (`s.cefr IN ('A1','A2','B1','B2','C1')`), không thêm cột DB; tra từ điển vẫn hiện đủ |
| 9 | `stamp` 14641 | **Gộp làm member của 14635** (C2, giữ + flag ẩn học); phạm vi A: member 125, sống 218, xoá 94 |
| 10 | Bypass Cambridge | **Thang fallback từ dễ → khó**, giữ tất cả giải pháp; fail bước nào tự xuống bước kế (7 bước ở Pha 1.3); hết thang mới `FAILED.txt` + `MANUAL_CHECK` |
| 11 | File kiểm tra thủ công | Đã tạo `db_building/evidence_cache/MANUAL_CHECK.md` + `MANUAL_CHECK.json` (template rỗng, `items: []`); điền dần ở Pha 1 khi cả 3 nguồn HTTP fail |
| 12 | Cập nhật tài liệu | `CEFR_prediction.md`, `combines_task.md`, `AGENTS.md`: **đã cập nhật ngay 2026-12-19**; 3 reports làm sau |

## Câu hỏi — đã được user trả lời (2026-12-19)

Cả 5 câu hỏi trước đã có câu trả lời, đã đưa vào kế hoạch. **Không còn câu hỏi mở**; trạng thái kế hoạch: **chờ user chốt lần cuối** trước khi chạy Pha 0/1.
