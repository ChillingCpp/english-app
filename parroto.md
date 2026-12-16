# Parroto.app — phân tích cách hoạt động

Nguồn: khảo sát trực tiếp bằng browse MCP trên tài khoản thật (Lv.8, C2_015_VQuí Đức _PC), ngày 2026-12-16.
Mục đích: rút ra mô hình chức năng để port sang app Kotlin offline.

---

## 1. Kiến trúc thông tin (IA)

```
/vi/dashboard            Dashboard (điểm, streak, nhiệm vụ)
/vi/vocabulary           Hub học từ vựng
/vi/games                Kho game (11 game)
/vi/my-vocabulary        "Sổ tay vựng" — từ vựng của tôi
/vi/vocabulary/review    "Ôn Tập Tổng Hợp" — phiên ôn tập
```

Hub `/vi/vocabulary` gồm 2 phần:

1. **Nút tắt**: `Sổ tay vựng`, `Đấu Trường Vựng`.
2. **Danh sách bộ từ** (24 bộ), mỗi bộ là 1 link:
   - Oxford: `Từ Vựng Oxford 3000 A1`, `3000 Vựng Oxford A2`, `... B1`, `... B2`, `5000 Vựng Oxford B2`, `5000 Vựng Oxford C1`
   - TOEIC: `600 vựng thiết yếu cho TOEIC`, `Từ vựng ETS TOEIC`, `Thành Ngữ TOEIC Phổ Biến`
   - IELTS: `600 Vựng IELTS Bản`, `Band 4-5`, `Band 6-7`, `Band 8-9`, `Thành ngữ IELTS thông dụng`
   - Khác: `1000 tiếng Anh thông dụng`, `Từ vựng tiếng Anh giao tiếp`, `THPT Quốc gia`, `Thi vào lớp 10`, `SAT Cốt Lõi`, `TOEFL Thiết Yếu`, `Tết Nguyên Đán`

## 2. Trang chi tiết một bộ từ

Ví dụ `Từ Vựng Oxford 3000 A1`:

- Header: nút `Quay lại` + heading tên bộ.
- **5 chế độ học** (thanh tab ngang): `Đoán` · `Flashcard` · `Trắc nghiệm` · `Trắc nghiệm đảo` · `Lặp lại`.
- **`DANH SÁCH CHỦ ĐỀ`**: các nút `Bài 1` … `Bài 35`.
  - Mỗi bài **21–22 thẻ** (không phải số tròn) — tức chia theo lô cố định ~22.
  - Bài đã xong có dấu `✓` + `22/22 thẻ`.
- Khi mở 1 bài (đã học xong): màn tổng kết
  - `🎉 Tuyệt vời! / Bạn học xong các từ mới trong nhóm này`
  - 3 số: `Đã học 22/22 từ` · `Đang học` · `Đang ôn` · `Thành mạo`(thành thạo)
  - 3 nút: `XEM VỰNG` · `HỌC NHÓM TIẾP THEO` · `HỌC LẠI ĐẦU`

→ Mô hình: **Bộ từ → Bài (lesson) → Thẻ (card)**. Bài là đơn vị học; học lại được.

## 3. Màn ôn tập `/vi/vocabulary/review`

`Ôn Tập Tổng Hợp`, cùng 5 chế độ. Khung phiên:

- `TIẾN TẬP` + `0 / 100 THẺ` + `1 lần` (số lần đã gặp thẻ)
- Thẻ hiển thị: từ (`smartphone`), nghĩa tiếng Việt, **IPA US** `/ˈsmɑːrtfoʊn/` và **IPA UK** `/ˈsmɑːtfəʊn/`
- Gợi ý `Nhấn lật thẻ`
- Footer 3 số: `Còn lại` / `Hoàn thành` / `Tổng cộng` (100)

→ Phiên ôn **giới hạn 100 thẻ**, có bộ đếm tiến độ và số lần gặp.

## 4. Năm chế độ học

| Chế độ | Cơ chế |
|---|---|
| `Đoán` | Nhìn từ → tự nghĩ nghĩa → tự đánh giá đúng/sai |
| `Flashcard` | Lật thẻ 2 mặt (từ ↔ nghĩa + IPA) |
| `Trắc nghiệm` | Anh → Việt, chọn 1 trong N đáp án |
| `Trắc nghiệm đảo` | Việt → Anh, chọn 1 trong N đáp án |
| `Lặp lại` | Ôn lại các thẻ đã sai trong phiên |

## 5. Sổ tay vựng `/vi/my-vocabulary`

- 3 tab: `DANH SÁCH` · `THẺ GHI NHỚ` · `VIẾT`
- Giới hạn lưu: **free 100 từ**, Premium 5000 từ.
- Thêm từ bằng icon bookmark khi xem bài học.
- Trạng thái rỗng: "Chưa có từ vựng nào".

## 6. Game `/vi/games` — 11 game

`Đấu Trường Vựng` (1v1 online), `Luyện Gõ` (gõ từ rơi), `Mưa Vựng` (nghĩa rơi → gõ từ), `Ong Chính Tả` (nghe → viết), `Ném Hoa Quả`, `Vẹt Bay Trên Mây`, `Xây Cầu`, `Nối Từ` (match), `Thiên Thạch Trắc Nghiệm`, `Đoán Từ` (Wordle 6 lượt), `Bắn Bong Bóng`.
Có `Hoạt động gần đây` (feed điểm số + level người chơi).

## 7. Gamification

- `Streak` theo ngày, `Nhiệm vụ` (quest), `Đổi quà` (redeem), `Bảng xếp hạng`.
- Level người chơi hiển thị cạnh avatar (`Lv.8`).
- Paywall: `Mở khóa PRO`, banner sale.

## 8. Dữ liệu từ vựng (suy ra từ UI)

Mỗi thẻ cần tối thiểu:
- `word`, `meaning_vi`, `ipa_us`, `ipa_uk`, `pos`, `cefr`
- `level` (A1..C2) + `topic/context` để chia bài
- Trạng thái học: `new` / `learning` / `reviewing` / `mastered` + `lần` (số lần gặp)

---

## 9. Đối chiếu với app hiện tại + kế hoạch port

| Parroto | App hiện tại | Việc cần làm |
|---|---|---|
| Bộ từ → Bài (~22 thẻ) | Chưa có | Thêm tầng `lesson` (context + CEFR, tối đa 30 thẻ) |
| 5 chế độ | Chỉ `EN_VI`, `VI_EN` (đoán) | Thêm `Flashcard`; `Trắc nghiệm`/`đảo` = biến thể của 2 mode đã có |
| Học lại + đảo thứ tự | Chưa có | Shuffle mỗi lần vào lesson |
| Học xong → vào list ôn | Có `review_history` + SM-2 | Nối lesson completion → tạo `learning_state` |
| Ôn batch ≤ 100 | `QueueConfig` có `limit` | Đặt 50 (theo yêu cầu user) |
| IPA US/UK | `words.pronunciation` (1 chuỗi) | Tách `pronunciation_us` / `pronunciation_uk` (nếu có nguồn) |
| Sổ tay vựng | Chưa có | Có thể bỏ qua (không nằm trong yêu cầu) |
| Game | Chưa có | Ngoài phạm vi |

### Quyết định đã chốt với user
- Hierarchy: **2 nút `Việt–Anh` + `Flashcard`** → **context** → **A1..C2** → **lesson (≤30 thẻ)** → học.
- Mỗi lần học lại: **shuffle** thứ tự thẻ trong lesson.
- Học xong 1 lesson qua bất kỳ mode nào → thẻ vào list ôn tập.
- **4 mức đánh giá do người học tự chọn**, SM-2 tính lịch ôn từ đó.
- List ôn tập **không unique**: học 1 từ nhiều lần thì xuất hiện nhiều lần.
- Batch ôn **tối đa 50 từ**.
