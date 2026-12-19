# Tính năng Ngữ pháp tiếng Anh — Kế hoạch chi tiết (Feature Plan)

Trạng thái: **BẢN KẾ HOẠCH** (chưa code)
Ngày: 2026-12-19
Nguồn tham chiếu UX + cấu trúc nội dung: **`https://parroto.app/vi/grammar`** (được khảo sát bằng **browse MCP** cùng ngày; **rea MCP** dùng ở giai đoạn capture dữ liệu — xem Mục 9).

> ⚠️ **Bản quyền / IP** — `parroto.app` là sản phẩm thương mại. Toàn bộ văn bản, câu ví dụ, bài tập của họ **không được trích nguyên bản vào app này về mặt pháp lý**. Tài liệu này dùng parroto **làm SPEC cấu trúc** (điểm ngữ pháp nào, mỗi điểm gồm phần gì, thứ tự theo CEFR ra sao, có bao nhiêu loại bài tập, luồng học thế nào). **Toàn bộ nội dung tiếng Anh/Việt sẽ được viết mới (gốc)** theo đúng cấu trúc đó. Trước khi bắt tay sinh nội dung: kiểm tra `parroto.app/robots.txt` + ToS, và chọn nguồn từ điển/pháp lý cho phép (đã có tiền lệ project này: từ chối WordNet làm bằng chứng).

---

## 1. Mục tiêu

Thêm một trụ cột **Ngữ pháp (A1–C2)** vào app, độc lập với khoá từ vựng hiện có, nhưng:
- **Tái sử dụng toàn bộ engine SRS** (SM-2 mặc định + FSRS-6 non-default) — mỗi điểm ngữ pháp là một "thẻ" được theo dõi như một sense.
- **Tái sử dụng**: Compose UI shell, `AppContainer` composition root, `learning.db` (Room), mô hình lesson + progress.
- Ứng dụng **hoàn toàn offline** như cách vocabulary đang chạy.
- Không copy nội dung parroto; chỉ copy THIẾT KẾ tính năng.

---

## 2. Những gì khảo sát được trên parroto.app/vi/grammar (2026-12-19, browse MCP)

### 2.1 Trang danh sách (`/vi/grammar`)
- Tiêu đề: "Ngữ pháp tiếng Anh — Toàn bộ điểm ngữ pháp từ A1 đến C2, sắp theo đúng thứ tự cần học: giải thích ngắn gọn, ví dụ thực tế có audio, bài tập nhắc lại đúng lúc bạn sắp quên."
- **Bộ lọc CEFR**: A1 / A2 / B1 / B2 / C1 / C2 / Tất cả.
- **Bộ lọc trạng thái học**: Chưa học / Đang học / Đang ôn / Đã thuộc.
- **Ô tìm kiếm**: "Tìm điểm ngữ pháp..."
- **List điểm ngữ pháp đánh số**: mỗi mục = tên **EN** (vd "Subject pronouns: I, you, he, she, it, we, they") + tên **VI** ("Đại từ nhân xưng làm chủ ngữ…") + **badge CEFR** (A1) + 1 dòng giải thích ngắn + ví dụ có audio.
- Mỗi điểm có **slug riêng**: `/vi/grammar/<slug>` (chữ thường, gạch nối; vd `subject-pronouns`, `be-am-is-are`, `object-pronouns`, `possessive-adjectives`).
- Mẫu khảo sát: tab **A1 = 34 điểm** (mục 2.4).

### 2.2 Trang chi tiết một điểm (`/vi/grammar/subject-pronouns`)
Cấu trúc trang (đầy đủ):
1. **Ví dụ** (Examples) — 1 câu ví dụ nổi bật, có nút **Phát audio**.
2. **Giải thích** (Explanation) — danh sách các điểm giải thích (+ con số).
3. **Cấu trúc** (Structure) — các dòng công thức/cấu trúc, **mỗi dòng có nút Phát audio** (vd 6 nút audio).
4. **Lưu ý & lỗi thường gặp**:
   - *Lưu ý khi dùng* (usage notes)
   - *Lỗi thường gặp* (common mistakes)
   - *Lỗi hay gặp của người Việt* (Vietnam-specific errors — điểm khác biệt quan trọng cho app tiếng Việt)
   - *Ngữ pháp liên quan* (related grammar — link nối tới điểm khác)
5. **Luyện tập · N** (Practice · số lượng bài).

### 2.3 Luồng bài tập ("Luyện tập · 11")
Điểm `subject-pronouns` có **11 bài tập**, mỗi bài có nút **"Báo lỗi bài tập"** (report issue) và nút **"Kiểm tra"** (chấm điểm) — nút Kiểm tra **disabled** đến khi người dùng nhập/chọn đáp án; sau khi chấm: khoá đáp án + hiện nút **"Làm lại"**; đúng/sai thể hiện bằng màu (không phải text).

**Các loại bài tập quan sát được:**
| # | Loại | Mô tả | Ví dụ quan sát |
|---|---|---|---|
| 1 | **MCQ chọn 1** | chọn 1 đáp án đúng | "She / He / It" |
| 2 | **MCQ chọn 1** | như trên | "It / He / They" |
| 3 | **Điền vào chỗ trống (gõ)** | textbox gõ phần thiếu | "Gõ phần còn thiếu..." |
| 4 | **Điền gõ** | textbox | "Gõ phần còn thiếu..." |
| 5 | **Sửa câu sai / chọn đúng** | chọn câu đúng trong các lựa chọn có chứa lỗi | "My brother is tall. Is 15." vs "He is 15." vs "My brother he is tall…" |
| 6 | **Nối 2 vế** | ghép A–D với A–D | "Tom and Kate _ my neighbours _ She _ very kind" |
| 7 | **Gõ câu trả lời** | textbox tự do | "Gõ câu trả lời..." |
| 8 | **Sắp xếp từ thành câu** | bấm từ để thành câu | "they / cousins / are / my …" |
| 9+ | **Combobox ghép vế** | dropdown chọn vế sau | combobox "Chọn vế sau..." (5 options) |

*(Mỗi điểm có số bài khác nhau; subject-pronouns = 11.)*

### 2.4 Quy mô
- A1 = 34 điểm (đã đếm). Trang "Tất cả" chỉ render default khi khảo sát; **tổng số điểm A1–C2 cần đếm từng tab ở giai đoạn capture** (ước lượng hàng trăm điểm, ~150–400).
- Thứ tự đánh số = thứ tự nên học theo CEFR.

---

## 3. Kiến trúc hiện tại tái sử dụng (kết nối vào đâu)

| Thành phần | Vai trò | Tái dùng cho ngữ pháp |
|---|---|---|
| `domain/srs/SrsScheduler.kt` | interface `newFor` + `nextState` | **Giữ nguyên** — mỗi điểm ngữ pháp là 1 thẻ SRS |
| `Sm2Scheduler` (default) + `FsrsScheduler` (FSRS-6, non-default) | 2 bộ lịch | Dùng nguyên, không sửa |
| `domain/service/ReviewService.kt` + `DefaultReviewService` | buildQueue / submit / evaluate | Tái dùng `submit` để ghi `learning_state` + `review_history` |
| `data/db/learning/*` (Room `learning.db`) | `learning_state`, `review_history`, `lesson_progress` | Tái dùng nguyên |
| `di/AppContainer.kt` | composition root | Thêm grammar repo + grammar schedulers |
| `ui/AppNav.kt` + Compose screens | navigation / UI | Thêm route grammar |
| `domain/model/Dictionary.kt` | `CEFR_LEVELS` (A1..C2) | Dùng lại CEFR_LEVELS |
| `evaluation/DefaultAnswerEvaluator` | chấm đáp án | Dùng lại (cho bài tập gõ / điền) |

**Nguyên tắc**: Grammar là 1 **domain độc lập** (low coupling). Không nhét vào khoá từ vựng; chỉ nối với phần chung (SRS, Room, CEFR, UI shell).

---

## 4. Thiết kế dữ liệu

### 4.1 Nội dung tĩnh — asset read-only `grammar.sqlite`
Tách asset riêng (giống `VocabularyDatabase`), **không** nhét vào `vocabulary.sqlite` (tránh phình asset + giữ low coupling). Copy vào `filesDir` khi launch, key theo `versionCode` — lặp lại đúng pattern `data/db/VocabularyDatabase.kt`.

```sql
CREATE TABLE grammar_points (
  id            INTEGER PRIMARY KEY,          -- id (dùng làm sense_id cho SRS)
  slug          TEXT UNIQUE NOT NULL,         -- 'subject-pronouns'
  title_en      TEXT NOT NULL,
  title_vi      TEXT NOT NULL,
  cefr          TEXT NOT NULL,                -- A1..C2
  sort_order    INTEGER NOT NULL,             -- thứ tự học trong level
  intro         TEXT,                         -- 1 dòng giải thích ngắn (list + đầu trang)
  example_sentence TEXT,                      -- câu ví dụ nổi bật (mục Ví dụ)
  example_vi    TEXT
);

CREATE TABLE grammar_items (                  -- các phần con của 1 điểm
  id            INTEGER PRIMARY KEY,
  point_id      INTEGER NOT NULL REFERENCES grammar_points(id),
  kind          TEXT NOT NULL,                -- 'explanation' | 'structure' | 'note'
                                               -- | 'mistake' | 'vi_mistake' | 'related'
  position      INTEGER NOT NULL,
  text_en       TEXT,                         -- nội dung chính (câu/quy tắc)
  text_vi       TEXT,
  related_slug  TEXT                          -- chỉ với kind='related'
);

CREATE TABLE grammar_exercises (
  id            INTEGER PRIMARY KEY,
  point_id      INTEGER NOT NULL REFERENCES grammar_points(id),
  exercise_type TEXT NOT NULL,                -- 'mcq' | 'fill_blank' | 'spot_error'
                                               -- | 'match' | 'type_answer' | 'order' | 'gap_select'
  position      INTEGER NOT NULL,
  prompt        TEXT,                         -- câu hỏi / câu có `____`
  prompt_vi     TEXT,
  options_json  TEXT,                         -- '[{"label":"She","correct":true}, ...]'
                                               -- hoặc các vế để nối/sắp xếp
  answer        TEXT                          -- cho type_answer / fill_blank (dùng DefaultAnswerEvaluator)
);
```

- **Index:** `grammar_points(cefr, sort_order)`, `grammar_items(point_id)`, `grammar_exercises(point_id)`.
- **Id** của `grammar_points` **không cần đẩy offset**: `learning_state` được key bằng cặp `(sense_id, review_type)` — vì review_type của grammar khác với từ vựng nên **không bao giờ đụng nhau**.
- Version asset: `dictionary_version` tương đương — thêm `PRAGMA user_version` hoặc cột version để app biết có cần re-copy.

### 4.2 Dữ liệu học — `learning.db` (Room, **không** đổi schema)
Không cần migration mới nếu tái dùng bảng sẵn có:
- Mỗi điểm ngữ pháp → 1 dòng `learning_state(sense_id = grammar_point.id, review_type = GRAMMAR)` (tạo lazy qua `state() == null`).
- Mỗi phiên luyện theo điểm → ghi `review_history`.
- **Đã chốt (Q1=A):** thêm `ReviewType.GRAMMAR` vào `enum ReviewType` (`wire = "grammar"`). Các chỗ đụng `when(reviewType)` chỉ gồm: `modeLabel()` (`ui/ReviewScreen.kt`), `card()`/`buildQueue()`/`submit()` (`DefaultReviewService.kt`). `fromWire()` tự động nhận vì dựa trên `entries`.

---

## 5. Ánh xạ trạng thái học parroto → SRS hiện có

| Parroto (filter) | `LearningStatus` | Ý nghĩa |
|---|---|---|
| Chưa học | `NEW` | chưa từng ôn (`state == null`) |
| Đang học | `LEARNING` | đang trong bước học (learning steps) |
| Đang ôn | `REVIEW` | đã ra cấp ôn (bình thường) |
| Đã thuộc | `REVIEW` (hiển thị) | `status == REVIEW && intervalDays >= 21.0` (`MASTERED_INTERVAL_DAYS`) — bộ lọc ảo, không lưu cột mới, không migration |

Bài tập luyện đóng vai trò như "thẻ" — người học chấm 4 mức `AGAIN/HARD/GOOD/EASY` sau khi xem đáp án (tái dùng nguyên flow rating 4 mức vừa làm). Đây là nơi **FSRS-6** thể hiện ưu điểm (thời gian nhớ ước lượng từ đáp án) mà không cần thay đổi gì thêm.

---

## 6. Thiết kế UI (Compose)

### 6.1 `GrammarListScreen` (thư mục /vi/grammar)
- Top bar: tiêu đề + bộ lọc **CEFR** (chips A1..C2/Tất cả) + bộ lọc **trạng thái** (chips) + ô **search**.
- `LazyColumn` danh sách điểm: tên EN (headline) + badge CEFR + tên VI + intro + nút audio (câu ví dụ).
- Mỗi dòng hiện progress ôn (số từ mức `lesson_progress` tái dùng hoặc simple status chip).

### 6.2 `GrammarDetailScreen` (/vi/grammar/{slug})
- `Ví dụ` (câu nổi bật + audio).
- `Giải thích` → danh sách mục.
- `Cấu trúc` → từng dòng + button audio.
- `Lưu ý & lỗi thường gặp`: 3 nhóm (lưu ý / lỗi chung / lỗi người Việt).
- `Ngữ pháp liên quan` → link điều hướng tới điểm khác.
- Nút bắt đầu **"Luyện tập · N"**.

### 6.3 `GrammarPracticeScreen` (flow — nhánh mới trong `AppNav` hoặc tái dùng `ReviewScreen`)
- Duyệt qua `grammar_exercises` theo thứ tự.
- Mỗi exercise render theo type (Mục 7) → nút **"Kiểm tra"** (disabled tới khi nhập).
- Sau chấm: đúng/sai bằng màu, hiện **đáp án đúng** + nút **"Làm lại"** (làm lại bài đó) và **"Tiếp"**.
- Cuối chuỗi: chấm **4 mức nhớ** (tái dùng `RatingButtons` + `ReviewViewModel` flow) → ghi `review_history`/`learning_state` → lên lịch SRS → về list, cập nhật status chip.
- Có nút **"Báo lỗi bài tập"** (placeholder — thu về logging cục bộ, không cần backend).

---

## 7. Rendering các loại bài tập (bản đồ → Compose)

| `exercise_type` | Composable | Ghi chú |
|---|---|---|
| `mcq` | nút chọn 1 trong `options_json` | “Kiểm tra” khi đã chọn |
| `fill_blank` | `OutlinedTextField` | chấm bằng `DefaultAnswerEvaluator` |
| `spot_error` | nút chọn câu đúng/sai | |
| `match` | 2 cột A..D + chọn ghép | |
| `type_answer` | `OutlinedTextField` tự do | chấm lại evaluator, cho phép nhiều đáp án chấp nhận được |
| `order` | chíp từ → tap để xếp thành câu | |
| `gap_select` | combobox/dropdown cho từng chỗ trống | |

Tất cả tái dùng `DefaultAnswerEvaluator.normalize/evaluate` khi nhập tự do — **không viết chấm điểm kiểu mới**.

---

## 8. Audio

- Trang web có audio mỗi ví dụ/cấu trúc. App **offline**, không bundle file .mp3.
- **Khuyến nghị: Android `TextToSpeech` runtime** (`android.speech.tts.TextToSpeech`) — đọc EN từ `text_en`/`example_sentence` ngay tại chỗ, không cần asset mới, giẫm 0 dữ liệu người dùng.
- Giới hạn ghi nhận: chất lượng giọng tuỳ engine trên máy; không đồng bộ 100% với bản ghi studio. (Ghi vào phần "đã biết/hạn chế".)
- **Thay thế dự phòng (nếu cần chất lượng cao):** pre-generate TTS lúc build → bundle .mp3; tốn dung lượng, chỉ làm sau khi MVP chứng minh cần.

---

## 9. Các bước thực hiện (phased) — dùng rea + browse MCP

### Phase 0 — Capture đầy đủ cấu trúc dữ liệu (DONE một phần, cần hoàn tất)
- [x] browse: khảo sát listing + detail + các loại bài tập (Mục 2).
- [ ] **rea** (đề xuất): `analyze_web_bundle` trên bundle JS của parroto để lấy **shape dữ liệu thật** của 1 điểm ngữ pháp (các trường, kiểu exercise, cấu trúc JSON) — làm chuẩn để thiết kế schema Mục 4 sát với thực tế.
- [ ] browse: đếm **tổng điểm theo từng tab CEFR** (A1=34 đã biết) → ước lượng quy mô content + `sort_order` thực.
- [ ] Kết xuất ra `app_dev/docs/grammar-content-spec.md` (cấu trúc + danh sách tiêu đề điểm + mẫu cho từng phần).

### Phase 1 — Data model + DB
- [x] Chốt `ReviewType.GRAMMAR` (Mục 4.2/11).
- [x] Tạo `GrammarDatabase` + asset `grammar.sqlite` (pattern `VocabularyDatabase`), copy-on-install key `versionCode`.
- [x] Python pipeline `db_building/` → `build_grammar_db.py` sinh asset từ JSON nội dung (`grammar_content.json`) theo phong cách pipeline hiện có.

### Phase 2 — Nội dung gốc
- [ ] Viết **nội dung tiếng Việt/Anh mới cho từng điểm** theo spec (KHÔNG copy parroto chữ): giải thích, cấu trúc, lưu ý, lỗi người Việt, bài tập. Sinh theo CEFR (bắt đầu A1/A2).
- [ ] Mỗi điểm: intro + example + tối thiểu 3–6 bài tập đủ loại chủ đạo (mcq, fill_blank, spot_error).

### Phase 3 — Repository + SRS
- [ ] `domain/repository/GrammarRepository.kt` + `SqliteGrammarRepository.kt` (đọc asset: list theo filter, getBySlug, exercises-by-point, relations).
- [ ] `domain/model/Grammar.kt` (GrammaPoint, GrammarItem, GrammarExercise, exercise types enum).
- [ ] Wire `ReviewType.GRAMMAR` qua engine SRS (SM-2/FSRS) — dùng nguyên `ReviewService.submit`.
- [ ] `di/AppContainer.kt`: thêm `grammar` repo + nối practice với review engine.

### Phase 4 — UI
- [ ] `GrammarListScreen`, `GrammarDetailScreen`, `GrammarPracticeScreen` + routes trong `AppNav.kt`.
- [ ] `// TODO phonetics` — placeholder theo yêu cầu.
- [ ] TTS audio (`TextToSpeech`).
- [ ] Bộ lọc CEFR/status + search (client-side).

### Phase 5 — Kiểm thử
- [ ] Unit test: `SqliteGrammarRepositoryTest`, `GrammarPracticeViewModelTest`, tái dùng fake cho SRS.
- [ ] Chạy `. .\tools\env.ps1; .\gradlew.bat :app:testDebugUnitTest` + `:app:assembleDebug`.
- [ ] `graphify update .` sau khi code.

---

## 10. Rủi ro / hạn chế đã biết

1. **Bản quyền nội dung parroto** — chỉ dùng làm spec cấu trúc; nội dung phải gốc. (Mục lưu ý đầu doc.)
2. **Quy mô content** — hàng trăm điểm × nhiều phần = khối lượng sinh nội dung lớn; nên làm theo CEFR dần (MVP A1–B1 trước).
3. **Audio TTS** — chất lượng giọng phụ thuộc engine máy.
4. **`ReviewType.GRAMMAR`** làm lan toả các chỗ `when(reviewType)` — cần review danh sách đụng chạm.
5. `grammar.sqlite` mới = thêm 1 asset copy lúc install (đã có sẵn ba lát từ vocabulary 14MB nên chi phí thêm nhỏ).

---

## 10bis. Ghi chú thực tế về việc dùng rea + browse MCP (2026-12-19)

- **browse MCP** đã được dùng thật cho phần capture cấu trúc ở Mục 2 (list + detail + các loại bài tập) — kết quả nằm trong doc.
- **rea MCP** đã được chạy **phân tích thật** qua đường **offline HAR**: `inspect_web_network_capture` trên HAR đã tự tạo từ `GET https://api.parroto.app/api/grammar/syllabus/A1?locale=vi` → trả evidence (provider `har-schema/lossless-json`). (Các tool CDP của rea như `list_browser_targets`/`inspect_web_page`/`analyze_web_bundle` không attach được: browser Brave trong những thử nghiệm trước dùng chrome-extension transport không lộ cổng CDP loopback — nhưng đường phân tích HAR không cần CDP nên vẫn chạy được.)
- **Phát hiện chính từ rea:** body syllabus bị **mã hoá ở client** — `{"encrypted":true,"data":"<base64 dài>"}`. ⇒ **không lấy được data-shape từ network payload**; nguồn mô tả cấu trúc nội dung đáng tin cậy duy nhất là **DOM hiển thị** (đã capture bằng browse ở Mục 2). Schema `grammar_points/items/exercises` ở Mục 4 = dựa trên DOM nên **vẫn hợp lệ**.
- **Số liệu per-CEFR A2–C2 còn thiếu** (A1=34 đã đếm được bằng browse). Hoàn thành bằng cách browse đếm từng tab trong **Phase 0**.
- Không coi rea analysis là "đã thành công" — đây là ràng buộc môi trường, không phải kết quả phân tích.

---

## 11. Quyết định đã chốt (2026-12-19)

| # | Câu hỏi | Quyết định |
|---|---|---|
| 1 | `GRAMMAR` trong `ReviewType`? | **Chọn A** — thêm `ReviewType.GRAMMAR` (`wire = "grammar"`). |
| 2 | Asset riêng hay nhét vào `vocabulary.sqlite`? | **Asset riêng `grammar.sqlite`** (theo đề xuất), copy-on-install key `versionCode`. |
| 3 | Audio: TTS runtime hay bundle file? | **TTS runtime** (`android.speech.tts.TextToSpeech`), không bundle mp3. |
| 4 | Phạm vi MVP? | **A1–B2** trước, C1–C2 mở rộng sau. |
| 5 | Ngưỡng "Đã thuộc"? | `status == REVIEW && intervalDays >= 21.0`, hằng số `MASTERED_INTERVAL_DAYS = 21.0`; bộ lọc ảo, không thêm cột/migration. |
| 6 | `lesson_progress` hay chỉ `learning_state`? | **Chỉ `learning_state`** per điểm (`sense_id = grammar_point.id`, `review_type = GRAMMAR`); không đụng `lesson_progress`. |

**Nguyên tắc thiết kế:** làm bản đơn giản nhất chạy được trước; chỉ mở rộng khi thật sự cần (vd chưa làm `lesson_progress`, chưa làm lưu tiến độ bài tập con, chưa làm filter nâng cao khi chưa có UI).

---

## 12. Trạng thái triển khai

- **Phase 1 (xong):** `ReviewType.GRAMMAR`, `domain/model/Grammar.kt`, `data/db/GrammarDatabase.kt`, `domain/repository/GrammarRepository.kt`, `data/grammar/SqliteGrammarRepository.kt`, pipeline `db_building/build_grammar_db.py` (nguồn `db_building/grammar_content.json` → `dataset/grammar.sqlite`), `AppContainer.grammar`, copy asset trong `app/build.gradle.kts`.
- Phase 2–5: xem Mục 9 (chưa làm).