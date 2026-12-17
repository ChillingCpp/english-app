# COMBINES_TASK — Gộp các nghĩa tương đương trong `vocabulary.sqlite`

Cùng cấp với `SuperTask.md`. Đây là **kế hoạch**, chưa thực thi. Mẫu duyệt trước nằm ở `reports.md`.

## 0. Trạng thái

| Hạng mục | Giá trị |
|---|---|
| File DB | `db_building/dataset/vocabulary.sqlite` (23,166,976 bytes) |
| SHA256 trước khi làm | `24D7BB323EC8EBDE3B3CF3C2F357F00C98A81E422F4F1715933EA7EA2129C90D` |
| `mtime` | 2026-12-17 10:40:45 (hash `5E050442…967946` ghi ngày 2026-12-16 đã bị một lần ghi no-op đổi; size và nội dung không đổi) |
| words / senses | 4,966 / 24,057 |
| words có >1 nghĩa | 3,921 |
| senses thiếu example | 0 (mọi sense có ≥1) |
| senses thiếu context | 0 |
| Giai đoạn hiện tại | **P0 — chờ user duyệt mẫu trong `reports.md`** |
| Kết quả 10 nhóm mẫu | `reports.md`: 173 → **69 sense** (gộp 59, xoá hẳn 46) |
| Ngưỡng xoá mới (2026-12-17) | sense cổ/ít dùng mà OALD xếp **C2** ⇒ xoá hẳn, không gộp |
| CEFR theo nghĩa | đặc tả riêng ở `CEFR_prediction.md` (cùng cấp) — 3 nguồn OALD + Cambridge + Oxford Dictionary |

Chưa chạy câu UPDATE/DELETE nào trên DB. Hash trên là bằng chứng.

## 1. Mục tiêu

Với một `word`, nhiều sense có `meaning_vi` **trùng hoặc tương đương** (cùng `pos`) đang tồn tại song song. Gộp chúng thành **một sense duy nhất**, giữ lại toàn bộ dữ liệu con (example, alias, context, relation, entry_ref).

Ví dụ: `(A, B)` → `A`; `(C, D)` → `C`; nhóm ≥3 `(A, B, C)` → `A`; nhiều nhóm độc lập trong cùng một word thì gộp riêng từng nhóm.

## 2. Phạm vi

**Trong phạm vi:** bảng `senses` + dữ liệu con trực thuộc (`examples`, `accepted_answers`, `sense_aliases`, `sense_contexts`, `sense_relations`) + `entry_ref.sense_id`.

**Ngoài phạm vi:** không xoá `words`, không đổi `words.cefr`, không sửa `batch_output/`, không sửa `batch_input/`, không đụng `contexts`, `sources`, `db_metadata.schema_version`.

> **Tác vụ liên quan nhưng tách riêng:** việc **gán CEFR theo từng sense** (`senses.cefr`) và **flag nghĩa không phân loại được** được đặc tả ở **`CEFR_prediction.md`** (cùng cấp). Mục **Tầng D** dưới đây chỉ *tiêu thụ* kết quả CEFR đó để quyết định xoá/giữ, không tự tính CEFR.

## 3. Định nghĩa "tương đương" — tầng A/B/C (gộp) + tầng D (xoá hẳn)

Gộp chỉ khi **cùng `pos`** (khác pos ⇒ khác nghĩa, không gộp kể cả gloss giống hệt).

> **Ngoại lệ trộn N/V đã được user duyệt 2026-12-17 — `chip`**: gộp 23 → 5 sense, mỗi sense gộp **trộn N và V** và nhận `pos = 'N,V'` (chi tiết + cảnh báo hiển thị trong `reports.md` Nhóm 1). **`deal`** cũng dùng cùng ngoại lệ cho 2 nhóm lớn đầu (`pos = 'N,V'`/`'V,N'`) — xem `reports.md` Nhóm 3. Mọi từ khác vẫn theo quy tắc same-pos cho tới khi user nói khác.

### Tầng A — trùng chuẩn hoá (tự động, độ tin 100%)

Chuẩn hoá gloss: NFC → lowercase → bỏ dấu câu → gộp khoảng trắng → bỏ ngoặc đơn.
Đo được: **12 nhóm / 12 sense dư**.
Ngoặc đơn thường là gợi ý ngữ cảnh, không phải nghĩa khác: `Giậm (chân).` ≡ `Giậm chân.`

### Tầng B — gần trùng (tự động + review nhanh, Jaccard token ≥ 0.6)

Token hoá tiếng Việt, bỏ stopword (`sự, cái, làm, của, được, ...`), Jaccard trên tập token.
Đo được: **353 nhóm / 365 sense dư** (chưa tính A). Cần duyệt tay vì tầng này bắt cả **causative sai** (`Chạy.` vs `Cho chạy.`).

### Tầng C — tương đương ngữ nghĩa (thủ công, cần đối chiếu)

Hai gloss khác chữ nhưng cùng một nghĩa. Đối chiếu các nguồn:

1. `db_building/dataset/wordnet_dictionary/` (WordNet 3.0 + `index.sense`), map `pos` → `n/v/a/r`.
2. `db_building/dataset/ref/thichhoc-en-vi/*.jsonl` — từ điển Anh–Việt **độc lập** (155,139 mục, CC BY-SA 4.0). Tra **trước khi** sửa gloss/sense. Cách tra ở mục 3.1.
3. **Cambridge Dictionary** — `dictionary.cambridge.org/dictionary/english/{word}`: tra **nghĩa tiếng Anh** (theo từng sense) để xác nhận hai gloss Việt cùng trỏ về một nghĩa.
4. **Oxford Dictionary (OALD)** — `oxfordlearnersdictionaries.com/definition/english/{word}_{n}`: tra nghĩa tiếng Anh theo sense + signpost; đối chiếu chéo với Cambridge.

Tra ở nguồn 3–4 **chỉ để xác nhận sense** (giống tầng C), **không** dùng để gán CEFR — gán CEFR theo nghĩa thuộc `CEFR_prediction.md`. Nếu Cambridge và Oxford **tách nghĩa khác nhau** (2 sense riêng) ⇒ **không gộp**, giống quy tắc 1 synset ↔ 1 sense dưới đây.

> **KHÔNG dùng `dictionary.db`.** Đó chính là nguồn `minhqnd/dictionary` đã sinh ra `vocabulary.sqlite`; đối chiếu bằng nó là vòng tròn, không kiểm chứng được gì.

Quy tắc: **1 synset WordNet ↔ 1 sense**. Nếu hai gloss rơi vào hai synset khác nhau ⇒ **không gộp** (xem mục 9, ca `weigh`).

### 3.1. Cách tra nguồn Anh–Việt đối chiếu

Nguồn: `https://github.com/thichhoc-org/thichhoc-dict` — data **CC BY-SA 4.0**, code MIT. Provenance: Hồ Ngọc Đức (Free Vietnamese Dictionary Project), WordNet 3.1 (Princeton), Wiktionary EN (kaikki.org), CMUdict. **Không** phải minhqnd. Giữ nguyên `LICENSE-DATA` cạnh data (bắt buộc theo BY-SA khi phát hành lại).

Tải về (một lần, ~55 MB, 94 file):

```powershell
curl.exe -L --fail -o "$env:TEMP\thichhoc.tar.gz" 'https://codeload.github.com/thichhoc-org/thichhoc-dict/tar.gz/refs/heads/main'
tar -xzf "$env:TEMP\thichhoc.tar.gz" -C "$env:TEMP"
New-Item -ItemType Directory -Force -Path db_building\dataset\ref\thichhoc-en-vi | Out-Null
Copy-Item "$env:TEMP\thichhoc-dict-main\dict-en-vi\data\entries\*.jsonl" db_building\dataset\ref\thichhoc-en-vi\ -Force
Copy-Item "$env:TEMP\thichhoc-dict-main\dict-en-vi\LICENSE-DATA" db_building\dataset\ref\thichhoc-en-vi\ -Force
```

Tra một từ:

```powershell
py -X utf8 -c "
import glob,json
for f in sorted(glob.glob(r'db_building/dataset/ref/thichhoc-en-vi/*.jsonl')):
    for line in open(f,encoding='utf-8'):
        o=json.loads(line)
        if o['headword'].lower()=='count' and o['pos']=='v':
            print(o['senses_vi'], o['senses_en'], o['gloss_en'], o['source'])
"
```

Mỗi dòng JSONL: `headword`, `pos`, `senses_vi[]`, `senses_en[]`, `gloss_en[]`, `source` (`wordnet+cmudict+wiktionary` hoặc `+llm`).

**Cách dùng:** chấp nhận gộp nếu sense_vi của **cả hai** gloss cùng trỏ về **một** `senses_en`; nếu entry tách thành 2 sense riêng ⇒ không gộp.

**Giới hạn chất lượng:** dữ liệu này có lỗi (bị cắt phụ âm đầu: `bào, tiện` → `tiện`, `thăm kiến`; nhiều sense chỉ còn 1 từ). **Không chép gloss từ nó vào DB** — chỉ dùng để xác nhận hai gloss cùng nhóm nghĩa. Ca mơ hồ ⇒ hỏi user, không tự quyết.

### Tầng D — xoá hẳn theo độ phổ biến (2026-12-17)

Luật xoá **hẳn** (không gộp) một sense khi đồng thời:

1. Nghĩa **cổ/ít dùng** trong tiếng Anh hiện đại, **và**
2. OALD xếp sense đó tới **C2** (bậc cao nhất, dưới chuẩn người học).

Căn cứ (3 từ điển chuẩn, được công nhận rộng rãi — chi tiết ở mục 3.2 và `CEFR_prediction.md`):

1. **Oxford (OALD)** — `oxfordlearnersdictionaries.com`, thuộc tính `cefr` **theo từng sense** (`.../definition/english/{word}_{n}`) + `ox3000`. Nguồn chính.
2. **Cambridge Dictionary** — `dictionary.cambridge.org`, nhãn CEFR (A1–C2) theo nghĩa. Đối chiếu chéo.
3. **Oxford Dictionary** (`oxforddictionaries.com`) — tra nghĩa + mức phổ thông để xác nhận.
4. Phụ trợ: danh sách sense của LDOCE.

Sense không có trong các nguồn trên ⇒ xoá (Tầng D) **nếu** đồng thời cổ/ít dùng; sense cổ nhưng **không đạt C2** ⇒ gộp nếu tương đương, không xoá. nếu nghĩa của từ ( sense ) không thể phân loại theo `cefr`  thì flag lại, danh sách riêng

Áp trong mẫu: `count` 3158 (OALD `count_2` #4 crime = C2) ⇒ xoá; `deal` 3552/3553 (gỗ *dæl*, cổ) ⇒ xoá.

Sense bị xoá hẳn **không** nằm trong `_merge_map` (không có anchor): xử lý ở **B0** — xoá con rồi xoá sense; bền qua rebuild bằng key `review_flags.json` (`word|sense_order-1`).

### 3.2. CEFR theo nghĩa — nguồn tham chiếu (xem `CEFR_prediction.md`)

Việc **gán/phân loại CEFR cho từng sense** được đặc tả đầy đủ trong **`CEFR_prediction.md`** (cùng cấp với file này). Tóm tắt để hiểu Tầng D:

- CEFR **không** lấy từ bảng `words`/`cefr_map.json` — đó là word-level, lấy mức **dễ nhất**, là lỗi gốc làm `deal` = A2 trong khi sense "gỗ" thực ra là C2.
- **Ba từ điển chuẩn** dùng đối chiếu chéo (đều được công nhận rộng rãi):

  | Từ điển | Domain / URL | Nhãn CEFR | Vai trò |
  |---|---|---|---|
  | **Oxford (OALD)** | `oxfordlearnersdictionaries.com/definition/english/{word}_{n}` | thuộc tính `cefr` **theo từng sense** (`a1..c2`) + `ox3000` | nguồn chính (R1) |
  | **Cambridge Dictionary** | `dictionary.cambridge.org/dictionary/english/{word}` | nhãn A1–C2 theo nghĩa | đối chiếu chéo với OALD |
  | **Oxford Dictionary** | `oxforddictionaries.com` | — (tra nghĩa + mức phổ thông) | xác nhận |
  | Longman (LDOCE) | `ldoceonline.com` | sense list + tần suất S1/S2/W1 | phụ trợ |

- Lệch mức giữa OALD và Cambridge ⇒ lấy mức **cao hơn** (an toàn cho người học) + ghi `reason` để user duyệt; **không** tự hạ mức.
- Sense cổ/ít dùng mà **OALD xếp C2** (khớp Cambridge) ⇒ **xoá hẳn** (Tầng D ở trên).
- Không nguồn nào phân loại được ⇒ `senses.cefr = NULL` + **flag** trong `review_flags.json`, key `word|sense_order-1`.

## 4. Quy tắc gộp (merge policy)

| Trường | Quy tắc |
|---|---|
| `anchor` | sense có `sense_order` nhỏ nhất trong nhóm; giữ `id` này, xoá các id còn lại |
| `meaning_vi` | Bản sạch nhất trong nhóm (bỏ ngoặc rỗng, sửa lỗi cắt chữ); nếu các bản chỉ khác dấu câu ⇒ lấy anchor. **Không tự thêm nghĩa mới** |
| `pos` | Bắt buộc giống nhau |
| `cefr` | `MIN` của nhóm (mức phổ thông nhất — theo yêu cầu CEFR gán ở sense) |
| `sense_order` | Anchor giữ chỗ; sau khi xoá, đánh lại 1..n liên tục cho từ đó |
| `examples` | Hợp nhất, **khử trùng theo `sentence`**; giữ `blank_sentence`/`answer`/`source_id` nguyên. Quy tắc 2026-12-17: **giữ đúng 1 example / sense** (MIN `id`) |
| `accepted_answers` | Đi theo `example_id`, không đổi |
| `sense_aliases` | Hợp nhất, `INSERT OR IGNORE` (unique `sense_id, alias`); giữ `verified` cao nhất |
| `sense_contexts` | Hợp nhất, `INSERT OR IGNORE` |
| `sense_relations` | Hợp nhất, `INSERT OR IGNORE` |
| `entry_ref.sense_id` | `UPDATE` trỏ về anchor trước khi xoá sense |
| `senses.status` | Anchor giữ nguyên (`ready`) |
| Xoá sense | `DELETE` sau khi đã repoint + union xong, trong **một transaction** |
| Xoá **hẳn** (Tầng D) | không gộp; xoá `examples`/`accepted_answers`/`sense_aliases`/`sense_contexts`/`sense_relations` của sense rồi `DELETE FROM senses`; thêm 1 key `review_flags.json` để bền qua rebuild |

## 5. Quy trình SQL (7 bước B0–B6, chạy trong 1 transaction)

Bảng tạm ánh xạ gộp (**59 dòng** cho 10 nhóm mẫu — sinh trực tiếp từ `reports.md`):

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
  (14630,14629),(14641,14635),(14640,14639),(21668,21667),(21670,21669),
  (4122,4110),(4124,4110),(4131,4110),(4132,4110),(4114,4112),(4121,4112),
  (4127,4117),(4126,4123),(4130,4123);
```

Danh sách **xoá hẳn** Tầng D (**46** sense = 45 key mới ở §3 + `chip|14` đã có):

```sql
CREATE TEMP TABLE _hard_del (sense_id INTEGER PRIMARY KEY);
INSERT INTO _hard_del VALUES
  (2378),(3158),(3159),(3552),(3553),(4273),(4281),(4283),(7799),(7803),(7804),
  (10945),(10947),(10948),(10956),(10958),(10959),(10960),(10962),(10963),(10965),(10967),(10971),
  (14634),(14638),
  (21664),(21666),(21671),(21672),(21673),(21674),(21675),(21676),(21677),(21678),(21679),(21680),
  (4113),(4118),(4119),(4120),(4125),(4128),(4129),(4133),(4134);
```

**B0 — xoá hẳn sense Tầng D (không gộp)**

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
UPDATE examples       SET sense_id = (SELECT anchor_sense_id FROM _merge_map WHERE old_sense_id = examples.sense_id)
  WHERE sense_id IN (SELECT old_sense_id FROM _merge_map);
UPDATE entry_ref      SET sense_id = (SELECT anchor_sense_id FROM _merge_map WHERE old_sense_id = entry_ref.sense_id)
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

**B3 — khử example trùng câu trong cùng anchor**

```sql
DELETE FROM examples
 WHERE sense_id IN (SELECT anchor_sense_id FROM _merge_map)
   AND id NOT IN (SELECT MIN(id) FROM examples GROUP BY sense_id, sentence);
-- quy tắc 2026-12-17: mỗi sense giữ đúng 1 example (MIN id)
DELETE FROM examples
 WHERE sense_id IN (SELECT anchor_sense_id FROM _merge_map)
   AND id NOT IN (SELECT MIN(id) FROM examples GROUP BY sense_id);
```

**B4 — cập nhật gloss/cefr của anchor**

```sql
UPDATE senses SET meaning_vi = 'Giậm chân.' WHERE id = 14635;   -- theo bảng gloss ở reports.md
UPDATE senses SET cefr = 'A2' WHERE id = 3160;                  -- MIN của nhóm
```

**B5 — xoá sense dư (con đã được repoint ở B1)**

```sql
DELETE FROM senses WHERE id IN (SELECT old_sense_id FROM _merge_map);
```

**B6 — đánh lại `sense_order` 1..n cho các word bị ảnh hưởng**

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
SELECT COUNT(*) FROM senses;                                            -- kỳ vọng 23953 (10 nhóm mẫu: 24,057 − 104)
SELECT COUNT(*) FROM senses WHERE id NOT IN (SELECT sense_id FROM examples);  -- kỳ vọng 0
SELECT word_id, COUNT(*) FROM senses GROUP BY word_id, meaning_vi HAVING COUNT(*) > 1;  -- kỳ vọng 0
PRAGMA integrity_check;                                                 -- kỳ vọng ok
```

Backup trước khi chạy: copy `vocabulary.sqlite` → `vocabulary.sqlite.bak-YYYYMMDD-HHMM`. Bật `PRAGMA foreign_keys = ON` trong transaction (hiện đang `0`).

## 6. Log

Ghi `db_building/logs/logs.md` (chưa dùng ở giai đoạn này; thư mục chưa tồn tại, sẽ tạo khi chạy thật). Mỗi nhóm một block:

```md
### [2026-12-17T..] chip — gộp 2 sense
- anchor: 2375  | xoá: 2380
- gloss: "Mổ vỡ (vỏ trứng)(gà con)." + "Mổ vỡ vỏ trứng (gà con)." → "Mổ vỡ vỏ trứng (gà con)."
- cefr: B1 (B1,B1) → B1
- examples: 2 + 2 → 4 (khử trùng: 0)
- alias: 0 → 0 | ctx: 2 → 2 | rel: 6 → 6 | entry_ref: 0
- tầng: A (trùng chuẩn hoá) | nguồn đối chiếu: WordNet oewn-01262255-v + thichhoc-en-vi (chip/v: "làm sứt" ⊂ break off)
```

## 7. Giai đoạn

| P | Nội dung | Ghi DB |
|---|---|---|
| P0 | Đo đạc, viết `combines_task.md` + `reports.md` 10 nhóm mẫu | ❌ |
| P1 | User duyệt mẫu, chốt policy gloss/CEFR | ❌ |
| P2 | Chạy thật 10 nhóm mẫu (173 → 69 sense) + log + verify | ✅ |
| P3 | Tầng A toàn bộ (12 nhóm) | ✅ |
| P4 | Tầng B (353 nhóm) — duyệt tay từng nhóm trước khi chạy, chia lô 50 nhóm/lần | ✅ |
| P5 | Tầng C — thủ công, đối chiếu WordNet + `ref/thichhoc-en-vi` | ✅ |
| P6 | Chốt: bump `db_metadata.dictionary_version` 2 → 3, rebuild APK asset | ✅ |

## 8. Rủi ro

| # | Rủi ro | Xử lý |
|---|---|---|
| R1 | **`create_vocabulary_db.py` xoá & tạo lại DB** ⇒ mọi merge bị mất khi rebuild | Lưu bản đồ merge ra `db_building/sense_merges.json`, áp trong `import_to_db.py` (sau P2). **Cần user chốt** |
| R2 | Gộp sai ca causative (`Chạy.` vs `Cho chạy.`) | Chỉ gộp tầng A tự động; tầng B bắt buộc duyệt tay; tầng C cần WordNet + từ điển đối chiếu |
| R3 | Mất `entry_ref` (4,973 dòng đang trỏ sense) | B1 repoint trước B5; verify `entry_ref` count không đổi |
| R4 | 6056 sense chỉ có 1 example, gộp xong vẫn ít | Merge làm tăng example/sense trung bình — đây là lợi ích, không phải rủi ro |
| R5 | `dictionary_version` cũ trong APK asset | P6 bump version + rebuild `copyVocabularyDb` |
| R6 | Gloss anchor bị cắt chữ sẵn (`Mặc (quần áo... )ăn mặc.`, `Bãi, đình (công).`) | Ghi gloss đích thủ công ở B4, đã liệt kê sẵn trong `reports.md` |
| R7 | Dữ liệu `ref/thichhoc-en-vi` bị cắt phụ âm, không đủ tin để chép gloss | Chỉ dùng để **xác nhận nhóm nghĩa**; không chép gloss; ca mơ hồ hỏi user |
| R8 | Vi phạm CC BY-SA 4.0 khi phát hành | Giữ `LICENSE-DATA`; nếu ship data phái sinh phải ghi nguồn trong màn hình Credits của app |

## 9. Ca KHÔNG gộp (đã kiểm, để đối chứng)

| Word | Cặp | Lý do |
|---|---|---|
| `weigh` | 16795 `Cân.` vs 16799 `Cân, được cân.` | WordNet tách `oewn-02710477-v` (determine weight) vs `oewn-02710678-v` (have a certain weight) |
| `surface` | 15266 `Cho nổi lên mặt nước` vs 15267 `Nổi lên mặt nước` | Ngoại động vs nội động |
| `run` | 12896 `Chạy.` vs 12924 `Cho chạy.` | Causative |
| `ride` | 12582 `Cho cưỡi lên.` vs 12573/12581 | Causative, tách khỏi nhóm gộp `Cưỡi lên.` ≡ `Cưỡi.` |
| `tell` | 15530 `Nói, nói với...` vs 15540 `Nói về.` | `tell` vs `tell about` |

## 10. Nghiệm thu

- `senses`: 24,057 → **23,953** sau 10 nhóm mẫu (gộp 59 + xoá hẳn 46 − 1 sense `vi mạch` mới = −104).
- 0 sense thiếu example, 0 sense thiếu context.
- 0 nhóm còn `(word_id, pos, gloss chuẩn hoá)` trùng nhau.
- `examples` không mất dòng nào ngoài trùng `sentence` trong cùng sense.
- `entry_ref` giữ 4,973 dòng `sense_id NOT NULL`.
- `review_flags.json`: +45 key mới (591 → 636) cho 46 sense xoá hẳn (`chip|14` đã có sẵn).
- `PRAGMA integrity_check` = `ok`.
- Mỗi nhóm gộp có 1 block trong `db_building/logs/logs.md`.
- Không file nào trong repo tham chiếu `dictionary.db` như nguồn đối chiếu.
