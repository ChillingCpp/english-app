# `chip` — 23 nghĩa → 10 sense (pos-pure) + 1 sense mới "vi mạch"

Đo trên `db_building/dataset/vocabulary.sqlite` (`word_id=445`, 23 sense id 2364–2386, 43 example).
Hash DB hiện tại: `24D7BB323EC8EBDE3B3CF3C2F357F00C98A81E422F4F1715933EA7EA2129C90D` (23,166,976 B, mtime 2026-12-17 10:40:45 — hash đã đổi so với `5E05…967946` trong `reports.md` do một lần ghi no-op; nội dung không đổi: 24,057 senses).

**Chưa ghi gì vào DB.** Bản này thay bản "23 → 4" cũ (2026-12-17 sáng), vì bản cũ **vi phạm policy**.

---

## 0. Vì sao "23 → 4" không chạy được

`combines_task.md` §3 quy định: **chỉ gộp trong cùng một `pos`**, và `senses.pos` là một giá trị đơn.
Bản cũ nhóm 1 trộn N (2364, 2365, 2366, 2371) với V (2372, 2373, 2374, 2375, 2376, 2379, 2380, 2381). Nhóm 3, 4 cũng trộn N với V.

Nếu vẫn gộp, sense còn lại phải mang `pos` = N *hoặc* V, trong khi example của nửa kia là động từ/danh từ → sai từ loại ngay trong một sense. Không chấp nhận được.

→ Bản này gộp **theo nghĩa gốc × pos**. Ý định "4 nhóm nghĩa gốc" của bạn vẫn giữ, chỉ là mỗi nghĩa gốc có tối đa 2 sense (N và V).

---

## 1. Bảng gộp cuối: 23 → 9 sense (pos-pure)

### N1 — Mảnh nhỏ tách ra (N) — anchor **2364**
| id | gloss hiện tại | ex |
|---|---|---|
| **2364** | Vỏ bào, vỏ tiện, mạt giũa. | 2 |
| 2365 | Chỗ sứt, chỗ mẻ. | 2 |
| 2366 | Mảnh vỡ. | 2 |
| 2371 | Nan (để đan rổ, đan mũ). | 2 |

→ **8 examples**, cefr **A2**, ctx 3 (`daily life, hobby, industry`), entry_ref 1 (giữ ở 2364).
Gloss đích: `Mảnh vỡ, chỗ sứt mẻ; vỏ bào, mạt giũa; nan (để đan).`

### V1 — Làm sứt / đập vỡ / tróc (V) — anchor **2372**
| id | gloss hiện tại | ex |
|---|---|---|
| **2372** | Đẽo, bào. | 2 |
| 2373 | Làm sứt, làm mẻ. | 2 |
| 2374 | Đập vỡ ra từng mảnh, đập vỡ toang. | 2 |
| 2375 | Mổ vỡ (vỏ trứng) (gà con). | 2 |
| 2376 | Đục, khắc (tên vào đâu). | 2 |
| 2379 | Sứt, mẻ. | 2 |
| 2380 | Mổ vỡ vỏ trứng (gà con). | 2 |
| 2381 | Chip + off tróc, tróc từng mảng (sơn). | 2 |

→ **16 examples**, cefr **B1**, ctx 8, rel 6.
Gloss đích: `Đẽo, bào; làm sứt mẻ; đập vỡ; khắc; tróc từng mảng (sơn).`
Trùng nội bộ: 2375 ≡ 2380 (tầng A) → 16 − 1 = **15 câu**, câu trùng bị dedupe theo (sense, sentence) là **đúng ý** (2 câu giống nhau trong cùng một sense là lỗi).

### N2 — Khoanh/lát mỏng, khoai tây rán (N) — anchor **2367**
| id | gloss hiện tại | ex |
|---|---|---|
| **2367** | Khoanh mỏng, lát mỏng (quả, khoai tây...). | 2 |
| 2368 | (thông tục) khoai tây rán. | 2 |

→ **4 examples**, cefr **B1**, ctx 3 (`cooking, food, restaurant`).
Gloss đích: `Khoanh mỏng, lát mỏng (quả, khoai tây...); (thông tục) khoai tây rán.`

### V2 — Xắt, thái lát (V) — **2377** (đứng một mình)
`Xắt, thái thành lát mỏng.` — 2 ex, B1. Không gộp vào V1: V1 là *làm vỡ*, đây là *cắt mỏng*.

### N3 — Tiền / phỉnh đánh bạc (N) — anchor **2369**
| id | gloss hiện tại | ex |
|---|---|---|
| **2369** | Tiền. | 1 |
| 2370 | Thẻ (để đánh bạc). | 2 |

→ **3 examples**, cefr **B1**, ctx 2 (`leisure, money`).
Gloss đích: `Tiền; phỉnh/thẻ đánh bạc.`

### V3 — `chip in`: góp tiền / góp vốn / nói xen vào (V) — anchor **2382**
| id | gloss hiện tại | ex |
|---|---|---|
| **2382** | Chip + in nói xen vào. | 2 |
| 2383 | (+ in) góp tiền đánh bạc) | 2 |
| 2384 | góp vốn. | 2 |

→ **6 examples**, cefr **B1**, ctx 4 (`business, informal, leisure, money`).
Gloss đích: `(chip in) góp tiền, góp vốn; nói xen vào.`
Lý do gộp: cùng một cụm `chip in`, chỉ khác ngữ cảnh. Nếu bạn muốn tách "nói xen vào" ra thì V3 còn 2 sense — xem câu hỏi 3.

### 5 sense đứng một mình (không gộp, không xoá)
| id | pos | gloss | ex | ghi chú |
|---|---|---|---|---|
| 2377 | V | Xắt, thái thành lát mỏng. | 2 | V2 ở trên |
| 2378 | V | Chế giễu, chế nhạo. | 2 | **nghĩa đáng ngờ** — không từ điển EN nào có "chip = mock"; nhiều khả năng lỗi của `dictionary.db` |
| 2385 | N | Miếng khoèo, miếng ngáng chân (đấu vật). | 1 | |
| 2386 | V | Khoèo, ngáng chân. | 1 | |

**Tổng: N1 + V1 + N2 + V2 + N3 + V3 + 2378 + 2385 + 2386 = 9 sense.** Xoá 14 dòng, không mất example nào.

---

## 2. Sense mới: vi mạch (điện/CNTT)

### Bằng chứng (3 nguồn độc lập, đều khớp)
| Nguồn | Nội dung |
|---|---|
| vi.wikipedia "Vi mạch" | "Vi mạch (tiếng Anh: *microchip*) hay vi mạch tích hợp, hoặc mạch tích hợp (*integrated circuit*, gọi tắt **IC**, còn gọi là **chip**)" |
| en.wiktionary `chip` n. #8 | "(electronics) A circuit fabricated in one piece on a small, thin substrate; a microchip." |
| `ref/thichhoc-en-vi/general-c-03.jsonl` `en:chip:n` | `senses_vi` = `["phỉnh", "vi mạch; mạch tích hợp; vi mạch tích hợp", "bim bim"]` |

DB hiện tại: 0 dòng khớp `%mạch%` hoặc `%bán dẫn%` → **thiếu thật**, phải thêm mới.

### Payload đề xuất
```json
{
  "meaning_vi": "Vi mạch, mạch tích hợp (trong máy tính, điện thoại).",
  "pos": "N",
  "source": "ref:thichhoc-en-vi",
  "context_labels": ["technology", "daily life"]
}
```
- `context_labels`: cả 2 đã có trong 158 context → không phình taxonomy.
- `source`: tạo dòng thứ 6 trong bảng `sources`. Không dùng `dictionary.db` (nguồn bị cấm).
- CEFR: `build_sense_cefr.py` tự gán **B1** (không phải sense canonical của `entry_ref`, `sense_order > 1`). Muốn A2 thì phải đổi `entry_ref` — ngoài phạm vi.

### 3 example (đã đối chiếu `prompts/EXAMPLE_RULES.md` + `batch_validation.py`)
| sentence | blank_sentence | answer |
|---|---|---|
| The new phone has a faster chip that handles games without slowing down. | The new phone has a faster ____ that handles games without slowing down. | chip |
| Engineers designed a tiny chip to control the robot's movements. | Engineers designed a tiny ____ to control the robot's movements. | chip |
| My laptop stopped working after the chip inside it burned out due to heat. | My laptop stopped working after the ____ inside it burned out due to heat. | chip |

`accepted_answers: []`. Đã chạy `batch_validation.validate_example(ex, 'chip')` → `[]` và `validate_example_quality(ex)` → `[]` cho cả 3 câu; không trùng câu nào trong 43 câu sẵn có của `chip`.

### Đường ghi hợp lệ (batch → DB, không nhét thẳng vào DB)
1. Thêm **cùng một** object sense vào cuối mảng `senses` của `chip` trong **cả** `batch_input/batch_06.json` và `batch_output/batch_06.json` (output thêm `"examples"`). Nếu chỉ sửa một file, `validate_batches.py` báo `sense_count`.
2. Định dạng file đã kiểm: `batch_input` = `json.dump(indent=1, ensure_ascii=False)`, `batch_output` = `indent=2`, cả hai **CRLF, không có newline cuối**. Ghi lại đúng như vậy thì diff chỉ đúng phần thêm.
3. `py validate_batches.py --batches 6` → phải `errors=0`.
4. `py import_to_db.py` (idempotent, **không** xoá DB) → thêm đúng 1 sense + 3 example.
5. `py build_sense_cefr.py` → gán B1 cho sense mới.

### Thứ tự hiển thị
Mặc định: sense mới nằm cuối (order 24), sau bước renumber của merge sẽ thành order 10. Nghĩa phổ biến nhất nên đứng đầu — có thể `UPDATE senses SET sense_order=1` cho sense mới sau khi merge (không ảnh hưởng CEFR A2 của 2364, vì A2 đến từ `entry_ref`, không từ order).

---

## 3. Tác động

| Chỉ số | Trước | Sau |
|---|---|---|
| senses của `chip` | 23 | **10** |
| senses toàn DB | 24,057 | **24,044** (−14 +1) |
| examples của `chip` | 43 | **45** (44 nếu dedupe 2375≡2380) |
| sense_contexts của `chip` | 34 | **28** (union, bỏ trùng) |
| examples toàn DB | 42,818 | 42,820 |
| sense có 0 example | 0 | **0** |

## 4. Tuỳ chọn: giữ gloss hẹp làm alias
Nếu muốn vẫn tra được "mạt giũa", "nan", "miếng khoèo"… sau khi gộp:
```sql
INSERT OR IGNORE INTO sense_aliases (sense_id, alias, kind, verified)
SELECT 2364, meaning_vi, 'narrow-sense', 0
FROM senses WHERE id IN (2365,2366,2371);
```
(áp dụng tương tự cho anchor 2372 ← 2373,2374,2375,2376,2379,2380,2381; 2367 ← 2368; 2369 ← 2370; 2382 ← 2383,2384)

## 5. Câu hỏi cần chốt
1. **Gộp 23 → 9 (pos-pure) như §1?** Hay chấp nhận trộn N/V (23 → 4) dù gloss và example lệch từ loại? (23 -> 4), và có thêm sense vi mạch thành 5 vào reports.md
2. **Thêm sense "vi mạch"** với payload + 3 example ở §2? (đây là thay đổi `batch_input`/`batch_output` — ngoài phạm vi `combines_task.md` §2, phải ghi thành task riêng) tạm chưa thêm, ghi vào reports.md
3. **`chip in`**: gộp cả 3 (góp tiền + góp vốn + nói xen vào) thành V3, hay tách "nói xen vào" riêng? gộp vào
4. **2378 "Chế giễu, chế nhạo"**: giữ, hay đánh dấu `review_flags` và loại khỏi DB như các gloss sai khác? bỏ
5. **Giữ gloss hẹp làm alias** (§4) hay xoá hẳn?, 23 -> (4 hay 5) thì chỉ giữ (4 hay 5), xóa hết 23 gloss cũ
6. **Sense "vi mạch" đứng đầu** (order 1) hay giữ cuối? sense vi mạch đứng đầu ( order 1 )
7. **Nhân rộng quy trình** cho `point` (30 sense), `double` (26), `run`, `take`…? Nếu có, tôi viết script sinh bảng phân nhóm pos-pure từ WordNet + `ref/thichhoc-en-vi` để bạn duyệt từng từ. chưa cần, mọi thứ làm trong reports.md trước sau khi tôi cảm thấy
những phần này chỉ cần làm trong reports.md, khi nào tôi ưng ý mới trực tiếp thay đổi trên vocabulary.sqlite, chip groups merge với reports.md
