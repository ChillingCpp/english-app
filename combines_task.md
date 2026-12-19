# COMBINES_TASK — Gộp các nghĩa tương đương trong `vocabulary.sqlite`

Kế hoạch, **chưa thực thi**. Mẫu duyệt: `reports.md` (10 từ) + `reports2.md` (10 từ thứ hai) + `reports3.md` (10 từ thứ ba). CEFR theo sense: `CEFR_prediction.md`.

## 0. Trạng thái

| Hạng mục | Giá trị |
|---|---|
| DB | Source read-only backup: `db_building/dataset/vocabulary_backup.sqlite`, 23,166,976 B, SHA256 `1222307EF96C17596B2D6471CB496A6D21DA75D785BDFC83209AE342E1E7E118`; build `vocabulary1.sqlite` → đổi tên `vocabulary.sqlite` (`chot_plan.md`) |
| words / senses | 4,956 / 24,057 (0 sense thiếu example/context) |
| Giai đoạn | **Rule mới 2026-12-19 đã cập nhật** (`CEFR_prediction.md`, `chot_plan.md`); chưa chạy UPDATE/DELETE nào lên DB |
| `reports.md` | Bản cũ trước rule 2026-12-19 (sẽ cập nhật sau): 173 → 69 sense; sẽ thành **71 = 45 chốt + 26 `NULL`** (giữ lại `count` 3158 + `stamp` 14635 C2) |
| `reports2.md` | Bản cũ (sẽ cập nhật sau): 152 → 81; sẽ thành **82 = 40 + 42** (giữ lại `face` 5029 C2) |
| `reports3.md` | Bản cũ (sẽ cập nhật sau): 111 → 64; sẽ thành **65 = 39 + 26** (giữ lại `mark` 8943 C2) |
| Ngưỡng xoá (Tầng D) | **Chỉ còn 1 cớ**: sense quá cổ/kì lạ/**không có trong cả 3 từ điển đối chứng** (OALD, Cambridge, EVP) sau khi **đã fetch được** cả 3 ⇒ xoá hẳn, không gộp. **WordNet không tính**. Sense **C2 theo nguồn được GIỮ + flag ẩn khỏi học** (không xoá). Cả 3 nguồn **HTTP fail** ⇒ không xoá vắng mặt; `NULL` + flag + `MANUAL_CHECK.md/.json` |
| CEFR | theo sense, ưu tiên **Cambridge → OALD → EVP** (nguồn đầu tiên có nhãn cho chính sense thắng); `CEFR_prediction.md` |
| Ẩn khỏi phần học | Sense `cefr = NULL` hoặc `cefr = 'C2'` vẫn ở DB + hiện khi tra từ điển; app ẩn khỏi học bằng **1 checker đơn giản** `s.cefr IN ('A1','A2','B1','B2','C1')` |

## 1. Mục tiêu

Mỗi `word`, các sense có `meaning_vi` trùng/tương đương (cùng `pos`) được gộp thành **một sense**, giữ toàn bộ dữ liệu con (`examples`, `accepted_answers`, `sense_aliases`, `sense_contexts`, `sense_relations`); `entry_ref` chỉ còn trong `vocabulary_backup.sqlite` (DB mới bỏ). Ví dụ nhóm `(A,B)` → `A`; nhóm ≥3 → anchor nhỏ nhất.

## 2. Phạm vi

**Trong:** `senses` + dữ liệu con trực thuộc; `review_flags.json`.
**Ngoài:** không xoá `words`, không đổi `words.cefr`, không sửa `batch_input/`, `batch_output/`, `contexts`, `sources`, `db_metadata.schema_version`. **`entry_ref`: DB mới bỏ hẳn** (`DROP TABLE entry_ref` + xoá key `entry_ref_ready` trong `db_metadata`); `vocabulary_backup.sqlite` giữ nguyên `entry_ref`.

## 3. Định nghĩa "tương đương" — Tầng A/B/C (gộp) + Tầng D (xoá hẳn)

Gộp chỉ khi **cùng `pos`**. Ngoại lệ đã duyệt: `chip` và `deal` gộp trộn N,V (`pos = 'N,V'`) — chi tiết trong `reports.md`.

- **Tầng A — trùng chuẩn hoá** (NFC → lowercase → bỏ dấu câu → gộp khoảng trắng → bỏ ngoặc đơn). Đo được **12 nhóm/12 sense dư**. `Giậm (chân).` ≡ `Giậm chân.`
- **Tầng B — gần trùng** (Jaccard token tiếng Việt ≥ 0.6, bỏ stopword). Đo được **353 nhóm/365 sense dư**. Cần duyệt tay (bắt cả causative sai: `Chạy.` vs `Cho chạy.`).
- **Tầng C — tương đương ngữ nghĩa** (thủ công). Đối chiếu:
  1. `db_building/dataset/ref/thichhoc-en-vi/*.jsonl` — từ điển Anh–Việt độc lập (CC BY-SA 4.0). Tra trước khi sửa gloss. Cách tra: `headword`, `pos`, `senses_vi[]`, `senses_en[]`, `gloss_en[]`, `source`. Chấp nhận gộp nếu `senses_vi` của **cả hai** gloss cùng trỏ về **một** `senses_en`. Dữ liệu có lỗi cắt phụ âm ⇒ **không chép gloss từ nó**; mơ hồ thì hỏi user.
  2. Cambridge + OALD — tra nghĩa tiếng Anh theo sense để xác nhận (không dùng để gán CEFR, không dùng `dictionary.db` — nguồn gốc DB, vòng tròn). Nếu hai từ điển tách nghĩa khác nhau ⇒ không gộp.

**WordNet đã bị loại khỏi mọi quyết định ngữ nghĩa** (2026-12-18, user xoá `dataset/wordnet_dictionary/`): không dùng làm chứng cứ cho gloss, cho **sự tồn tại** của sense, hay cho CEFR — WordNet hợp cho xử lý AI, không hợp cho người học. Chỉ còn là dependency kỹ thuật của `build_sense_aliases.py` (`wn` + `oewn:2023`).

### Tầng D — xoá hẳn (rule 2026-12-19)

Chỉ còn **một** cớ xoá hẳn: **không đối chứng được** — nghĩa **quá cổ, kì lạ, hoặc không tìm thấy trong cả 3 từ điển đối chứng** (OALD, Cambridge, EVP) **sau khi đã fetch được** cả 3 (fetched OK mà vắng mặt) ⇒ xoá hẳn, không gộp. **WordNet không được tính** (đã bị loại, §3). Phải ghi rõ đã tra nguồn nào. Ví dụ: `face` 5042 "Hồ (chè)" — không có trong OALD/Cambridge ⇒ xoá; `balance` 949 "Quả lắc đồng hồ" chỉ có WordNet ⇒ xoá.

- **BỎ nhánh 1 cũ "C2 theo nguồn ⇒ xoá"** (2026-12-19): sense được nguồn gán **C2** cho chính sense đó (OALD `cefr=c2`, Cambridge C2, EVP C2 đúng guideword) **được GIỮ LẠI** + flag ẩn khỏi phần học; vẫn hiện khi tra từ điển (xem `CEFR_prediction.md` §3–§4). Không tự suy C2 từ gloss, không lấy C2 của từ.
- **Cả 3 nguồn HTTP request fail** (không fetch được — không phải "tra được mà không có"): **không** xoá theo nhánh vắng mặt; sense để `NULL` + flag + ghi `db_building/evidence_cache/MANUAL_CHECK.md` & `MANUAL_CHECK.json` để user tự tra.
- Sense không có chứng cứ CEFR per-sense **nhưng vẫn là nghĩa dùng được** ⇒ `cefr = NULL` + flag, **không** xoá (phân biệt với vắng mặt cả 3 nguồn). Sense cổ không đạt C2 ⇒ gộp nếu tương đương.
- Lịch sử: các sense từng bị xoá theo nhánh 1 cũ (C2) — `count` 3158 (`count_2#4` c2), `face` 5029 ("Thể diện", Cambridge RESPECT C2), `mark` 8943 (OALD c2), `stamp` 14635 + 14641 (Cambridge MOVE FOOT C2) — nay **GIỮ LẠI** (C2 + flag ẩn); `stamp` 14641 gộp vào 14635. `deal` 3552/3553: 3552 giữ `NULL` + flag, 3553 gộp vào 3552.
- Nhánh vắng mặt đã áp khi rà 70 sense `NULL` của `reports2.md` — **29 sense**, chỉ đối chiếu OALD + Cambridge: `balance` 946/947/948/949/957, `face` 5035/5039/5042, `fish` 5602/5603/5609/5611/5613/5615, `fit` 5619, `melt` 9129/9130, `net` 9621/9627, `ride` 12570/12571/12577/12578/12579, `wheel` 16890/16893/16894/16901/16906 — vẫn xoá (cần xác nhận đã fetch được cả 3 nguồn; nếu nguồn nào HTTP fail ⇒ chuyển `MANUAL_CHECK`).
- Sense Tầng D không nằm trong `_merge_map`; xử lý ở **B0**; bền qua rebuild bằng key `review_flags.json`.

### 3.1 CEFR theo nghĩa

Xem `CEFR_prediction.md`. Tóm tắt: lấy mức **per-sense** theo ưu tiên **Cambridge → OALD → EVP** (nguồn đầu tiên gán nhãn cho chính sense đó thắng; nguồn không có nhãn bị bỏ qua; không MIN/MAX giữa các nguồn); hết chứng cứ ⇒ `NULL` + flag; **C2 giữ + flag ẩn khỏi học**; cả 3 nguồn HTTP fail ⇒ không xoá, `NULL` + flag + `MANUAL_CHECK`. Bỏ hẳn fallback word-level +1 và suy C2 từ gloss. `entry_ref` (R0) chỉ là legacy của dữ liệu cũ; DB mới không dùng.

## 4. Quy tắc gộp (merge policy)

| Trường | Quy tắc |
|---|---|
| `anchor` | sense có `sense_order` nhỏ nhất trong nhóm; giữ `id` này, xoá id còn lại |
| `meaning_vi` | Bản sạch nhất trong nhóm (bỏ ngoặc rỗng, sửa lỗi cắt chữ); chỉ khác dấu câu ⇒ lấy anchor. Không tự thêm nghĩa mới |
| `pos` | Giống nhau (trừ ngoại lệ `chip`/`deal`) |
| `cefr` | Chứng cứ **per-sense của chính anchor** theo ưu tiên **Cambridge → OALD → EVP** (nguồn đầu tiên có nhãn thắng; không MIN/MAX giữa các nguồn, không MIN nhóm, không word-level); không có ⇒ `NULL` + flag; **C2 ⇒ giữ + flag ẩn khỏi học** |
| `sense_order` | **Không đánh lại toàn cục** (giữ key flag `word\|order-1` ổn định); chỉ renumber sense của `chip` khi thêm newsense (chip không có flag key) |
| `examples` | Hợp nhất, khử trùng `sentence`; **giữ đúng 1 example/sense** (MIN `id`) |
| `accepted_answers` | Đi theo `example_id`, không đổi |
| `sense_aliases` | Hợp nhất `INSERT OR IGNORE` (unique `sense_id, alias`), giữ `verified` cao nhất |
| `sense_contexts` | Hợp nhất `INSERT OR IGNORE` |
| `sense_relations` | Hợp nhất `INSERT OR IGNORE` |
| `entry_ref.sense_id` | **Bỏ khỏi DB mới** (`DROP TABLE entry_ref`, xoá `db_metadata.entry_ref_ready`); không retarget; `vocabulary_backup.sqlite` giữ nguyên |
| `senses.status` | Anchor giữ nguyên (`ready`) |
| Xoá sense | `DELETE` sau repoint + union, trong **1 transaction** |
| Xoá hẳn (Tầng D) | không gộp; xoá dữ liệu con rồi `DELETE FROM senses`; thêm key `review_flags.json` để bền qua rebuild. **Chỉ 1 cớ (rule 2026-12-19)**: nghĩa quá cổ/kì lạ/không có trong cả 3 nguồn đối chứng (OALD, Cambridge, EVP) **sau khi fetch được** cả 3. C2 **không xoá** (giữ + flag ẩn). HTTP fail cả 3 ⇒ `MANUAL_CHECK.md/.json`, không xoá |
| **Gloss phải phân biệt được** (2026-12-18) | Sau khi gộp, viết lại gloss tiếng Việt rõ ràng cho từng sense. Viết xong mà **không phân biệt được** với sense khác cùng từ ⇒ chúng là một nghĩa: **gộp luôn** (kể cả khi đã gán `cefr`), rồi **tính lại `cefr`** theo quy tắc trên. **Lặp đến khi hết gộp được**, rồi ghi gloss mới vào báo cáo. Ví dụ: `balance` 2 "Sự thăng bằng, sự cân bằng" vs 10 "Sự cân xứng" = cùng OALD noun #1 ⇒ gộp 952→944; còn 11 "giữ thăng bằng" vs 12 "làm cho cân bằng" = khác nghĩa (*keep steady* vs *equal*) ⇒ giữ riêng |
| **Ghi nghĩa rõ ràng sau khi hoàn tất** (2026-12-19) | Khi mọi gộp/xoá đã chốt: **mỗi sense còn lại phải có gloss ghi rõ một nghĩa duy nhất, không gây nhầm với sense khác của cùng từ**. Gloss ghép nhiều nghĩa bằng `;` (vd "Sự đếm; tổng số.") hoặc mơ hồ/trừu tượng (vd "Cách nói năng; tác phong lúc nói chuyện.") đều phải viết lại cụ thể. Bước này **chỉ sửa `meaning_vi`** — **không** gộp thêm, **không** xoá thêm; nếu phát hiện 2 sense thực ra là một nghĩa thì đưa vào danh sách chờ, không tự ý gộp trong lần sửa gloss |

## 5. Quy trình SQL (B0–B6, 1 transaction)

> ⚠️ **LỊCH SỬ — KHÔNG DÙNG ĐỂ THỰC THI.** Đoạn SQL dưới đây là bản nháp cũ (trước rule 2026-12-19): còn retarget `entry_ref`, còn xoá C2 (`3158`, `14635`, `14641`), đánh lại `sense_order`, thiếu reports2/3. Quy trình áp DB mới: **`chot_plan.md` Pha 4** (copy `vocabulary_backup.sqlite` → `vocabulary1.sqlite`, 1 transaction; `DROP TABLE entry_ref`; giữ C2 + flag ẩn; `stamp` 14641 gộp vào 14635; không renumber toàn cục; `dictionary_version='3'`).

`_merge_map` (**58 dòng** từ `reports.md`; reports2 sẽ bổ sung khi chốt):

```sql
CREATE TEMP TABLE _merge_map (old_sense_id INTEGER PRIMARY KEY, anchor_sense_id INTEGER NOT NULL);
INSERT INTO _merge_map (old_sense_id, anchor_sense_id) VALUES
  -- chip
  (2365,2364),(2366,2364),(2371,2364),(2372,2364),(2373,2364),(2374,2364),
  (2375,2364),(2376,2364),(2379,2364),(2380,2364),(2381,2364),
  (2368,2367),(2377,2367),(2370,2369),(2382,2369),(2383,2369),(2384,2369),(2386,2385),
  -- count
  (3157,3156),(3163,3160),(3164,3161),
  -- deal
  (3557,3556),(3562,3556),(3563,3556),(3564,3556),(3567,3556),
  (3555,3558),(3559,3558),(3560,3558),(3561,3558),(3565,3558),
  -- dress / iron
  (4284,4274),(4286,4276),(4279,4278),(7795,7794),(7796,7794),(7802,7801),(7806,7805),
  -- point / propose
  (10943,10942),(10946,10942),(10951,10950),(10968,10964),
  (11576,11573),(11578,11574),(11579,11577),
  -- stamp / poll / double
  (14630,14629),(14640,14639),(21668,21667),(21670,21669),
  (4122,4110),(4124,4110),(4131,4110),(4132,4110),(4114,4112),(4121,4112),
  (4127,4117),(4126,4123),(4130,4123);
```

`_hard_del` (**48** sense = 47 key ở §3 + `chip|14` đã có):

```sql
CREATE TEMP TABLE _hard_del (sense_id INTEGER PRIMARY KEY);
INSERT INTO _hard_del VALUES
  (2378),(3158),(3159),(3552),(3553),(4273),(4281),(4283),(7799),(7803),(7804),
  (10945),(10947),(10948),(10956),(10958),(10959),(10960),(10962),(10963),(10965),(10967),(10971),
  (14634),(14638),(14635),(14641),
  (21664),(21666),(21671),(21672),(21673),(21674),(21675),(21676),(21677),(21678),(21679),(21680),
  (4113),(4118),(4119),(4120),(4125),(4128),(4129),(4133),(4134);
```

**B0 — xoá hẳn Tầng D**

```sql
DELETE FROM accepted_answers WHERE example_id IN (SELECT id FROM examples WHERE sense_id IN (SELECT sense_id FROM _hard_del));
DELETE FROM examples         WHERE sense_id IN (SELECT sense_id FROM _hard_del);
DELETE FROM sense_aliases    WHERE sense_id IN (SELECT sense_id FROM _hard_del);
DELETE FROM sense_contexts   WHERE sense_id IN (SELECT sense_id FROM _hard_del);
DELETE FROM sense_relations  WHERE sense_id IN (SELECT sense_id FROM _hard_del);
DELETE FROM senses           WHERE id       IN (SELECT sense_id FROM _hard_del);
```

**B1 — repoint dữ liệu con về anchor**

```sql
UPDATE examples  SET sense_id = (SELECT anchor_sense_id FROM _merge_map WHERE old_sense_id = examples.sense_id)
  WHERE sense_id IN (SELECT old_sense_id FROM _merge_map);
UPDATE entry_ref SET sense_id = (SELECT anchor_sense_id FROM _merge_map WHERE old_sense_id = entry_ref.sense_id)
  WHERE sense_id IN (SELECT old_sense_id FROM _merge_map);
```

**B2 — union alias/context/relation rồi mới xoá**

```sql
INSERT OR IGNORE INTO sense_aliases (sense_id, alias, kind, verified)
  SELECT m.anchor_sense_id, a.alias, a.kind, a.verified
  FROM sense_aliases a JOIN _merge_map m ON m.old_sense_id = a.sense_id;
INSERT OR IGNORE INTO sense_contexts (sense_id, context_id)
  SELECT m.anchor_sense_id, sc.context_id
  FROM sense_contexts sc JOIN _merge_map m ON m.old_sense_id = sc.sense_id;
INSERT OR IGNORE INTO sense_relations (sense_id, related_word, relation_type, verified)
  SELECT m.anchor_sense_id, r.related_word, r.relation_type, r.verified
  FROM sense_relations r JOIN _merge_map m ON m.old_sense_id = r.sense_id;
```

**B3 — khử example trùng, còn đúng 1 example/sense**

```sql
DELETE FROM examples
 WHERE sense_id IN (SELECT anchor_sense_id FROM _merge_map)
   AND id NOT IN (SELECT MIN(id) FROM examples GROUP BY sense_id, sentence);
DELETE FROM examples
 WHERE sense_id IN (SELECT anchor_sense_id FROM _merge_map)
   AND id NOT IN (SELECT MIN(id) FROM examples GROUP BY sense_id);
```

**B4 — cập nhật `cefr` per-sense (`reports.md` §2)**

Chỉ 19 sense đổi mức; anchor khác giữ nguyên.

```sql
UPDATE senses SET cefr = 'B2' WHERE id = 10942;  -- point "mũi nhọn": OALD point_1#12 b2 + Cambridge SHARP END b2
UPDATE senses SET cefr = 'C1' WHERE id = 4275;   -- dress "băng bó, đắp thuốc": OALD dress_2#5 c1
UPDATE senses SET cefr = 'B1' WHERE id = 7797;   -- iron "bàn là": OALD iron_1#2 b1 = Cambridge FOR-CLOTHES b1
UPDATE senses SET cefr = 'B1' WHERE id = 10949;  -- point "chấm, dấu chấm": OALD point_1#14 punctuation b1
UPDATE senses SET cefr = 'B1' WHERE id = 10952;  -- point: OALD b1
UPDATE senses SET cefr = 'B2' WHERE id = 10953;  -- point: OALD b1, Cambridge b2 ⇒ cao hơn
UPDATE senses SET cefr = 'B2' WHERE id = 10954;  -- point: OALD b1, Cambridge b2 ⇒ cao hơn
UPDATE senses SET cefr = 'B1' WHERE id = 10955;  -- point: OALD b1
UPDATE senses SET cefr = 'B1' WHERE id = 10964;  -- point "chỉ tay": OALD point_2#1 b1
UPDATE senses SET cefr = 'B1' WHERE id = 10969;  -- point "hướng về": OALD point_2#3 b1
UPDATE senses SET cefr = 'B2' WHERE id = 11574;  -- propose: OALD propose_1#2 b2
UPDATE senses SET cefr = 'B2' WHERE id = 11577;  -- propose: OALD propose_1#3 b2
UPDATE senses SET cefr = 'B2' WHERE id = 14636;  -- stamp "đóng dấu lên": OALD stamp_2#3 b2 = Cambridge MARK b2
UPDATE senses SET cefr = 'A2' WHERE id = 4110;   -- double (adj): OALD double_1 a2
UPDATE senses SET cefr = 'A2' WHERE id = 4111;   -- double (adj) "hai mặt": OALD double_1 a2
UPDATE senses SET cefr = 'A2' WHERE id = 4112;   -- double (adj) "gấp đôi": OALD double_1#1 a2
UPDATE senses SET cefr = 'C1' WHERE id = 4116;   -- double_6#5 c1 = Cambridge b2 ⇒ cao hơn
UPDATE senses SET cefr = 'B2' WHERE id = 4117;   -- double_6#2 b2
UPDATE senses SET cefr = 'B2' WHERE id = 4123;   -- double verb: OALD a2, Cambridge verb b2 ⇒ cao hơn

-- 26 sense không có chứng cứ per-sense ⇒ NULL + flag (reports.md §2.11, key §3-B)
UPDATE senses SET cefr = NULL WHERE id IN
  (4276,4277,4278,4280,4282,4285,          -- dress 5,6,7,9,11,14
   7798,7800,7801,7805,                    -- iron 5,7,8,12
   10944,10957,10961,10966,10970,          -- point 3,16,20,25,29
   11575,                                  -- propose 3
   14629,14631,14632,14633,14637,14639,    -- stamp 2,4,5,6,10,12
   21663,21667,21669,                      -- poll 2,6,8
   4115);                                  -- double 7
```

**B5 — xoá sense dư**

```sql
DELETE FROM senses WHERE id IN (SELECT old_sense_id FROM _merge_map);
```

**B6 — đánh lại `sense_order` 1..n**

```sql
WITH ranked AS (
  SELECT id, ROW_NUMBER() OVER (PARTITION BY word_id ORDER BY sense_order, id) AS rn
  FROM senses
  WHERE word_id IN (SELECT word_id FROM senses WHERE id IN (SELECT anchor_sense_id FROM _merge_map))
)
UPDATE senses SET sense_order = (SELECT rn FROM ranked WHERE ranked.id = senses.id)
 WHERE id IN (SELECT id FROM ranked);
```

**Kiểm tra sau commit**

```sql
SELECT COUNT(*) FROM senses;                                            -- kỳ vọng 23952 (reports.md; reports2 chưa cộng)
SELECT COUNT(*) FROM senses WHERE cefr IS NULL;                         -- kỳ vọng 26
SELECT COUNT(*) FROM senses WHERE id NOT IN (SELECT sense_id FROM examples);  -- kỳ vọng 0
SELECT word_id, COUNT(*) FROM senses GROUP BY word_id, meaning_vi HAVING COUNT(*) > 1;  -- kỳ vọng 0
PRAGMA integrity_check;                                                 -- kỳ vọng ok
```

Backup trước: copy `vocabulary.sqlite` → `vocabulary.sqlite.bak-YYYYMMDD-HHMM`. Bật `PRAGMA foreign_keys = ON` (hiện `0`).

## 6. Log

`db_building/logs/logs.md` (tạo khi chạy thật), mỗi nhóm 1 block:

```md
### [2026-12-17T..] chip — gộp 2 sense
- anchor: 2375 | xoá: 2380
- gloss: "Mổ vỡ (vỏ trứng)(gà con)." + "Mổ vỡ vỏ trứng (gà con)." → "Mổ vỡ vỏ trứng (gà con)."
- cefr: B1 (B1,B1) → B1
- examples: 2 + 2 → 4 (khử trùng: 0)
- alias: 0 → 0 | ctx: 2 → 2 | rel: 6 → 6 | entry_ref: 0
- tầng: A | nguồn: thichhoc-en-vi (chip/v: "làm sứt" ⊂ break off)
```

## 7. Giai đoạn

> Kế hoạch thực thi hiện tại: **`chot_plan.md`** (6 pha, toàn bộ ~4,956 từ = 30 từ mẫu + phần còn lại; duyệt theo từng batch). Bảng P0–P6 dưới là kế hoạch cũ, giữ tham khảo.

| P | Nội dung | Ghi DB |
|---|---|---|
| P0 | Đo đạc, viết task + mẫu | ❌ |
| P1 | User duyệt mẫu, chốt policy | ❌ |
| P2 | Chạy thật mẫu `reports.md` (173 → 68) rồi `reports2.md` | ✅ |
| P3 | Tầng A toàn bộ (12 nhóm) | ✅ |
| P4 | Tầng B (353 nhóm) — duyệt tay, chia lô 50 nhóm/lần | ✅ |
| P5 | Tầng C — thủ công, đối chiếu OALD + Cambridge + thichhoc-en-vi | ✅ |
| P6 | Bump `db_metadata.dictionary_version` 2 → 3, rebuild APK asset | ✅ |

## 8. Rủi ro

| # | Rủi ro | Xử lý |
|---|---|---|
| R1 | `create_vocabulary_db.py` tạo lại DB ⇒ mất merge | Lưu bản đồ merge ra `sense_merges.json`, áp trong `import_to_db.py` (sau P2) — **cần user chốt** |
| R2 | Gộp sai causative | Tầng A tự động; B duyệt tay; C cần đối chiếu OALD + Cambridge + thichhoc-en-vi |
| R3 | Mất `entry_ref` (4,973 dòng) | **Đã chốt 2026-12-19**: DB mới bỏ hẳn `entry_ref` (`DROP TABLE`); bản gốc giữ trong `vocabulary_backup.sqlite` |
| R4 | `dictionary_version` cũ trong APK | P6 bump + rebuild asset |
| R5 | Gloss anchor bị cắt chữ | Gloss đích thủ công, đã liệt kê trong `reports*.md` |
| R6 | Dữ liệu `thichhoc-en-vi` bị cắt phụ âm | Chỉ xác nhận nhóm nghĩa; không chép gloss |
| R7 | CC BY-SA 4.0 | Giữ `LICENSE-DATA`; ghi nguồn ở màn Credits nếu ship data phái sinh |

## 9. Ca KHÔNG gộp

| Word | Cặp | Lý do |
|---|---|---|
| `weigh` | 16795 `Cân.` vs 16799 `Cân, được cân.` | giữ tách: hai nghĩa khác nhau |
| `surface` | 15266 vs 15267 | Ngoại động vs nội động |
| `run` | 12896 vs 12924 | Causative |
| `ride` | 12582 vs 12573/12581 | Causative |
| `tell` | 15530 vs 15540 | `tell` vs `tell about` |

## 10. Nghiệm thu

- Rule 2026-12-19 (scope A sau điều chỉnh): `reports.md` **71 = 45 chốt (10 C2) + 26 `NULL`**; `reports2.md` **82 = 40 + 42**; `reports3.md` **65 = 39 + 26**; tổng **218 sống = 124 chốt + 94 `NULL`**; member gộp **125** (gồm `stamp` 14641→14635); xoá Tầng D **94**; 3 flip CEFR: `fan` 5151 C1→B1, `mark` 8942 B1→A2, `step` 14808 B2→B1; 4 C2 được phục hồi: `count` 3158, `face` 5029, `mark` 8943, `stamp` 14635.
- Mọi sense `NULL`/`C2` vẫn trong DB, **hiện khi tra từ điển**, nhưng app ẩn khỏi phần học bằng 1 checker đơn giản `s.cefr IN ('A1','A2','B1','B2','C1')` (không thêm cột DB).
- DB mới không có bảng `entry_ref`; backup `vocabulary_backup.sqlite` giữ nguyên; `vocabulary1.sqlite` → `vocabulary.sqlite`; `dictionary_version=3`.
- Cả 3 nguồn HTTP fail ⇒ ghi `db_building/evidence_cache/MANUAL_CHECK.md/.json`; không xoá theo vắng mặt.
- `PRAGMA integrity_check = ok`; mỗi nhóm có 1 block trong `logs.md`.
- Không file nào coi `dictionary.db` là nguồn đối chiếu.
