# REPORTS 3 — 10 từ mẫu thứ ba (kết quả chốt, chưa ghi DB)

`CEFR_prediction.md` · `combines_task.md` · DB `vocabulary.sqlite` (23,166,976 B) **chưa chạy SQL nào**; 20 từ của `reports.md` + `reports2.md` **chưa** được cộng vào đây.

| Quyết định | Giá trị |
|---|---|
| 10 từ | address, book, court, fan, firm, mark, order, plan, step, watch (khác hoàn toàn `reports.md` + `reports2.md`) |
| Gloss đích | viết lại sạch nhất, gộp các gloss trùng/nghĩa con |
| CEFR | `CEFR_prediction.md` R0–R4: OALD + Cambridge **per-sense**, lệch ⇒ **mức cao hơn**; **đậm** = đổi so với DB |
| Không có chứng cứ CEFR per-sense | `NULL` + flag, **không** kế thừa mức của từ; **tách khỏi danh sách chốt** → §2.11 |
| EVP | không tra được per-sense cho 10 từ này (chỉ chạy trong browser, xem `CEFR_prediction.md` §7.3) ⇒ mức dựa trên OALD + Cambridge |
| Example | **đúng 1 câu / sense** (câu đầu theo `id` nhỏ nhất trong nhóm) |
| Xoá hẳn | sense cổ/ít dùng mà nguồn gán **C2** cho chính sense đó, **hoặc** sense quá cổ/kì lạ mà **OALD + Cambridge không có** (Tầng D) |
| Nguồn đối chứng | OALD + Cambridge (+ EVP); **WordNet đã bị loại** (2026-12-18) — không dùng cho gloss / sự tồn tại / CEFR |

---

# 1. Tổng hợp

| # | Từ | Batch | pos, CEFR | Trước | Sau | Chốt CEFR | Gộp | Xoá |
|---|---|---|---|---|---|---|---|---|
| 1 | `address` | 2 | N,V, A1 | 12 | **7** | **4** | 1 | 4 |
| 2 | `book` | 5 | N,V, A1 | 8 | **3** | **3** | 2 | 3 |
| 3 | `court` | 9 | N,V, B1 | 10 | **8** | **3** | 1 | 1 |
| 4 | `fan` | 14 | N,V, A2 | 12 | **5** | **2** | 3 | 4 |
| 5 | `firm` | 15 | A,D,N,V, B2 | 12 | **8** | **5** | 4 | 0 |
| 6 | `mark` | 22 | N,V, A2 | 14 | **12** | **6** | 0 | 2 |
| 7 | `order` | 25 | N,V, A1 | 9 | **6** | **5** | 2 | 1 |
| 8 | `plan` | 26 | N,V, A1 | 9 | **4** | **4** | 4 | 1 |
| 9 | `step` | 34 | N,V, A2 | 13 | **4** | **3** | 4 | 5 |
| 10 | `watch` | 39 | N,V, A1 | 12 | **7** | **3** | 3 | 2 |
| | **Tổng** | | | **111** | **64** | **38** | **24** | **23** |

**64** sense sống sau gộp/xoá = **38** sense chốt CEFR + **26** sense chưa chốt CEFR (danh sách riêng §2.11).
---

# 2. Chi tiết từng nhóm

## Nhóm 1 — `address` (N,V, A1): 12 → **7 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **312** | 310 | Nói/viết thẳng tới (ai); phát biểu trước (khán giả). | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 305 | 3 | Cách nói năng; tác phong lúc nói chuyện. | Cách nói năng, tác phong lúc nói chuyện — OALD/Cambridge không có nghĩa này ⇒ Tầng D (không đối chứng) | `address|2` |
| 306 | 4 | Sự khéo léo, sự khôn ngoan. | Sự khéo léo, khôn ngoan — OALD/Cambridge không có ⇒ Tầng D (không đối chứng) | `address|3` |
| 307 | 5 | Sự ngỏ ý, sự tỏ tình, sự tán tỉnh. | Sự ngỏ ý, tán tỉnh (số nhiều, cổ) — OALD/Cambridge không có ⇒ Tầng D (không đối chứng) | `address|4` |
| 308 | 6 | Sự gửi đi một chuyến tàu hàng. | Sự gửi đi chuyến tàu hàng — nghĩa lạ, OALD/Cambridge không có ⇒ Tầng D (không đối chứng) | `address|5` |

**Kết quả chốt CEFR: 4 sense** (3 sense còn lại chưa chốt, tách sang §2.11)

| order | id | gloss | cefr | example |
|---|---|---|---|---|
| 1 | 303 | Địa chỉ (nhà ở, email, trang web). | A1 | Please write your home address on the form. |
| 3 | 309 | Viết địa chỉ lên (phong bì, bưu kiện). | **C2** | Remember to address the envelope clearly before mailing it. |
| 5 | 312 | Nói/viết thẳng tới (ai); phát biểu trước (khán giả). | **C2** | The mayor will address the local community about the new park. |
| 6 | 313 | Quyết tâm giải quyết, bắt tay vào (vấn đề). | **C1** | We must address ourselves to solving the urgent budget problem. |

Order thiếu trong bảng trên = sense chưa chốt CEFR: 2, 4, 7 (xem §2.11).

---

## Nhóm 2 — `book` (N,V, A1): 8 → **3 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **1855** | 1853, 1856 | Đặt trước, mua vé/giữ chỗ trước (phòng, vé, nghệ sĩ biểu diễn). | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 1851 | 3 | Kinh thánh. | Kinh thánh (the Book) — OALD/Cambridge không liệt kê nghĩa này ⇒ Tầng D (không đối chứng) | `book|2` |
| 1852 | 4 | Viết vào vở; ghi vào vở. | Viết vào vở, ghi vào vở — OALD/Cambridge không có nghĩa 'ghi vào sổ' ⇒ Tầng D (không đối chứng) | `book|3` |
| 1854 | 6 | Ghi địa chỉ (để chuyển hàng). | Ghi địa chỉ (để chuyển hàng) — nghĩa lạ, OALD/Cambridge không có ⇒ Tầng D (không đối chứng) | `book|5` |

**Kết quả chốt CEFR: 3 sense**

| order | id | gloss | cefr | example |
|---|---|---|---|---|
| 1 | 1849 | Sách (tác phẩm in/điện tử); vở, sổ tay để ghi chép. | A1 | Please open your history book to page forty and read the first paragraph. |
| 2 | 1850 | Sổ sách kế toán (the books: sổ thu chi của công ty). | **C1** | Our small shop hires an accountant every spring to check the financial books. |
| 3 | 1855 | Đặt trước, mua vé/giữ chỗ trước (phòng, vé, nghệ sĩ biểu diễn). | A2 | We should book a hotel room early because prices rise during the summer holiday. |

---

## Nhóm 3 — `court` (N,V, B1): 10 → **8 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **3208** | 3210 | Tìm cách giành lấy, câu kéo (ủng hộ, khách hàng, tình cảm). | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 3207 | 6 | Sự ve vãn, sẹ tán tỉnh. | Sự ve vãn (danh từ, cổ) — OALD/Cambridge chỉ có nghĩa động từ ⇒ Tầng D (không đối chứng) | `court|5` |

**Kết quả chốt CEFR: 3 sense** (5 sense còn lại chưa chốt, tách sang §2.11)

| order | id | gloss | cefr | example |
|---|---|---|---|---|
| 2 | 3203 | Toà án (nơi xét xử); quan toà, hội đồng xét xử. | B2 | Both witnesses appeared in court to testify about the traffic accident. |
| 4 | 3205 | Sân thi đấu (quần vợt, bóng rổ). | **B1** | The players stepped onto the clay tennis court for the final match. |
| 7 | 3209 | Tán tỉnh, ve vãn (để kết hôn). | **C2** | In his grandparents' day, a man would court a woman for months before proposing marriage. |

Order thiếu trong bảng trên = sense chưa chốt CEFR: 1, 3, 5, 6, 8 (xem §2.11).

---

## Nhóm 4 — `fan` (N,V, A2): 12 → **5 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **5158** | 5161 | Xoè ra, trải ra hình quạt (fan out). | V |
| **5159** | 5156, 5160 | Quạt cho mát; quạt lửa, quạt thóc (thổi gió vào). | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 5152 | 3 | Cái quạt lúa. | Cái quạt lúa (quạt sàng) — OALD/Cambridge không có ⇒ Tầng D (không đối chứng) | `fan|2` |
| 5153 | 4 | Đuổi chim, cánh chim (xoè ra như cái quạt). | Đuổi chim, cánh chim xoè như quạt — OALD/Cambridge không có ⇒ Tầng D (không đối chứng) | `fan|3` |
| 5154 | 5 | Cánh chân vịt; chân vịt. | Cánh chân vịt — OALD/Cambridge không có ⇒ Tầng D (không đối chứng) | `fan|4` |
| 5155 | 6 | Bản hướng gió (ở cối xay gió). | Bản hướng gió (ở cối xay gió) — OALD/Cambridge không có ⇒ Tầng D (không đối chứng) | `fan|5` |

**Kết quả chốt CEFR: 2 sense** (3 sense còn lại chưa chốt, tách sang §2.11)

| order | id | gloss | cefr | example |
|---|---|---|---|---|
| 1 | 5150 | Người hâm mộ cuồng nhiệt (đội bóng, ca sĩ). | A2 | She is a huge fan of classical music and goes to every concert. |
| 2 | 5151 | Cái quạt (quạt điện, quạt giấy). | **C1** | Please turn on the ceiling fan because the living room is very warm. |

Order thiếu trong bảng trên = sense chưa chốt CEFR: 3, 4, 5 (xem §2.11).

---

## Nhóm 5 — `firm` (A,D,N,V, B2): 12 → **8 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **5580** | 5582, 5583 | Không thay đổi, kiên định (lời từ chối, niềm tin, tình bạn). | A |
| **5585** | 5586, 5587 | Làm cho chắc, vững (đất nền, gốc cây). | V |

**Kết quả chốt CEFR: 5 sense** (3 sense còn lại chưa chốt, tách sang §2.11)

| order | id | gloss | cefr | example |
|---|---|---|---|---|
| 1 | 5577 | Công ty, hãng (cung cấp dịch vụ chuyên môn). | **B1** | She joined an international law firm right after graduating from university. |
| 2 | 5578 | Chắc, rắn (không mềm, cứng chắc). | B2 | Press the tomatoes gently to make sure they are fresh and firm. |
| 3 | 5579 | Vững chãi, chắc chắn (đất, nền móng, chỗ đứng). | **B2** | Builders need firm ground before pouring concrete for a tall building. |
| 4 | 5580 | Không thay đổi, kiên định (lời từ chối, niềm tin, tình bạn). | **B2** | Despite their repeated requests, she gave a firm refusal and would not change her mind. |
| 5 | 5581 | Mạnh mẽ, dứt khoát (giọng nói, cái bắt tay). | **B2** | A firm handshake at the start of an interview leaves a confident impression. |

Order thiếu trong bảng trên = sense chưa chốt CEFR: 6, 7, 8 (xem §2.11).

---

## Nhóm 6 — `mark` (N,V, A2): 14 → **12 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| — | không gộp | | |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 8940 | 7 | Danh vọng, danh tiếng. | Danh vọng, danh tiếng — chỉ là thành ngữ 'make one's mark', không phải sense riêng ⇒ Tầng D (không đối chứng) | `mark|6` |
| 8943 | 10 | Đồng Mác (tiền Đức). | Đồng Mác (tiền Đức cũ) — OALD gán c2 cho chính sense này ⇒ Tầng D nhánh 1 | `mark|9` |

**Kết quả chốt CEFR: 6 sense** (6 sense còn lại chưa chốt, tách sang §2.11)

| order | id | gloss | cefr | example |
|---|---|---|---|---|
| 1 | 8934 | Dấu, nhãn hiệu (dấu chứng nhận chất lượng, nhãn hàng). | **C1** | Consumers often trust products that carry a well-known quality mark. |
| 2 | 8935 | Vết, dấu bẩn hoặc trầy xước trên bề mặt. | **B2** | The hot coffee cup left a dark ring mark on the wooden table. |
| 6 | 8939 | Dấu hiệu, biểu hiện (của phẩm chất, tình cảm). | **C2** | A clear signature on the document serves as a mark of legal agreement. |
| 8 | 8942 | Điểm số (bài thi, bài kiểm tra). | B1 | He got the highest mark in the class on yesterday's math exam. |
| 9 | 8944 | Ghi dấu, đánh dấu (lịch, đoạn văn, vị trí). | **B2** | Please mark your calendar so you do not forget next Friday's appointment. |
| 10 | 8945 | Chấm điểm (bài thi, bài luận). | **B2** | The teacher stayed up late to mark thirty history essays. |

Order thiếu trong bảng trên = sense chưa chốt CEFR: 3, 4, 5, 7, 11, 12 (xem §2.11).

---

## Nhóm 7 — `order` (N,V, A1): 9 → **6 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **10049** | 10050 | Đẳng cấp, hạng; đoàn thể (dòng tu, hội huân chương). | N |
| **10053** | 10054 | Ra lệnh, chỉ thị (ai làm gì); kê toa (thuốc). | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 10056 | 8 | Định đoạt (số mệnh... ). | Định đoạt (số mệnh) — OALD/Cambridge không có nghĩa này ⇒ Tầng D (không đối chứng) | `order|7` |

**Kết quả chốt CEFR: 5 sense** (1 sense còn lại chưa chốt, tách sang §2.11)

| order | id | gloss | cefr | example |
|---|---|---|---|---|
| 1 | 10049 | Đẳng cấp, hạng; đoàn thể (dòng tu, hội huân chương). | **C2** | In medieval society, knights belonged to a noble order of warriors. |
| 2 | 10051 | Thứ tự, trật tự sắp xếp (của vật, sự việc). | **B1** | Please write the vocabulary words in alphabetical order on your worksheet. |
| 3 | 10052 | Trật tự, kỷ cương công cộng (luật lệ được tôn trọng). | **C2** | Police arrived quickly to restore public order after the protest. |
| 4 | 10053 | Ra lệnh, chỉ thị (ai làm gì); kê toa (thuốc). | **B2** | The captain had to order his soldiers to retreat before dark. |
| 5 | 10055 | Gọi món; đặt hàng (đặt mua, đặt làm). | A2 | Are you ready to order your lunch, or do you need more time? |

Order thiếu trong bảng trên = sense chưa chốt CEFR: 6 (xem §2.11).

---

## Nhóm 8 — `plan` (N,V, A1): 9 → **4 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **10803** | 10804 | Bản vẽ, sơ đồ (nhà cửa, đô thị). | N |
| **10807** | 10806, 10808 | Kế hoạch, cách tiến hành; dàn ý (bài viết). | N |
| **10809** | 10810 | Vẽ sơ đồ, làm dàn ý (phác thảo thiết kế). | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 10805 | 3 | Mặt phẳng (luật xa gần). | Mặt phẳng (luật xa gần) — nghĩa lỗi, OALD/Cambridge không có ⇒ Tầng D (không đối chứng) | `plan|2` |

**Kết quả chốt CEFR: 4 sense**

| order | id | gloss | cefr | example |
|---|---|---|---|---|
| 1 | 10803 | Bản vẽ, sơ đồ (nhà cửa, đô thị). | **B2** | The architect showed us the floor plan of our new house before building began. |
| 2 | 10807 | Kế hoạch, cách tiến hành; dàn ý (bài viết). | A2 | Our company has a five-year plan to open three more stores. |
| 3 | 10809 | Vẽ sơ đồ, làm dàn ý (phác thảo thiết kế). | **A1** | Engineers worked for months to plan the layout of the new subway station. |
| 4 | 10811 | Dự định, lập kế hoạch (tính toán trước). | **B1** | The managers plan to launch the new product early next spring. |

---

## Nhóm 9 — `step` (N,V, A2): 13 → **4 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **14810** | 14809 | Bước tiến; giai đoạn, biện pháp (trong quá trình). | N |
| **14813** | 14814, 14815, 14816 | Bước, đặt chân (vào đâu); giẫm (lên). | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 14811 | 5 | Bệ cột buồm. | Bệ cột buồm — thuật ngữ hàng hải, OALD/Cambridge không có ⇒ Tầng D (không đối chứng) | `step|4` |
| 14812 | 6 | Gối trục. | Gối trục (máy móc) — thuật ngữ kỹ thuật, OALD/Cambridge không có ⇒ Tầng D (không đối chứng) | `step|5` |
| 14817 | 11 | đo bằng bước chân. | Đo bằng bước chân — OALD/Cambridge không có nghĩa này ⇒ Tầng D (không đối chứng) | `step|10` |
| 14818 | 12 | Làm bậc, làm bậc thang cho. | Làm bậc thang (cho đồi dốc) — OALD/Cambridge không có ⇒ Tầng D (không đối chứng) | `step|11` |
| 14819 | 13 | Dựng (buồm) lên bệ. | Dựng (buồm) lên bệ — OALD/Cambridge không có ⇒ Tầng D (không đối chứng) | `step|12` |

**Kết quả chốt CEFR: 3 sense** (1 sense còn lại chưa chốt, tách sang §2.11)

| order | id | gloss | cefr | example |
|---|---|---|---|---|
| 1 | 14807 | Bước chân; bước nhảy (nhịp điệu khiêu vũ). | **B1** | She took a slow step forward to look inside the dark room. |
| 2 | 14808 | Bậc thang, nấc thang; bệ, bục (bàn thờ). | **B2** | Be careful not to trip on the bottom step by the front door. |
| 3 | 14810 | Bước tiến; giai đoạn, biện pháp (trong quá trình). | **B2** | Hiring extra staff was the first step to solving the delivery delay. |

Order thiếu trong bảng trên = sense chưa chốt CEFR: 4 (xem §2.11).

---

## Nhóm 10 — `watch` (N,V, A1): 12 → **7 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **16704** | 16705, 16706 | Người canh gác; kíp trực (trên tàu). | N |
| **16708** | 16710 | Canh gác, trông nom, giữ (ai/cái gì). | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 16707 | 6 | Sự thức đêm; buổi thức đêm. | Sự thức đêm (vigil) — OALD/Cambridge không có nghĩa này ⇒ Tầng D (không đối chứng) | `watch|5` |
| 16709 | 8 | Thức, thức đêm. | Thức đêm (chờ đợi) — OALD/Cambridge không có nghĩa này ⇒ Tầng D (không đối chứng) | `watch|7` |

**Kết quả chốt CEFR: 3 sense** (4 sense còn lại chưa chốt, tách sang §2.11)

| order | id | gloss | cefr | example |
|---|---|---|---|---|
| 1 | 16702 | Đồng hồ đeo tay, đồng hồ quả quít. | A1 | I check my watch to see if I am late for the bus. |
| 4 | 16708 | Canh gác, trông nom, giữ (ai/cái gì). | A1 | Two soldiers had to watch the camp while the others slept. |
| 6 | 16712 | Xem, quan sát (phim, trận đấu). | **A1** | We usually watch a movie together on Friday evenings. |

Order thiếu trong bảng trên = sense chưa chốt CEFR: 2, 3, 5, 7 (xem §2.11).

---

## 2.11 — Sense chưa chốt CEFR (`cefr = NULL`): 26 sense

Sense dưới đây **vẫn được giữ** nhưng **không nguồn nào gán CEFR cho chính sense đó** (OALD có sense nhưng không nhãn, Cambridge không phủ) ⇒ `cefr = NULL` + flag — không kế thừa mức của từ. Vì vậy chúng **không nằm trong danh sách chốt** ở trên.

| Từ | order (mới) | id | gloss | example | flag | nguồn đã tra |
|---|---|---|---|---|---|---|
| `address` | 2 | 304 | Bài diễn văn, bài phát biểu chính thức. | The president delivered a televised address to the nation. | `address|1` | OALD `address_1` #3 (formal speech) không nhãn; Cambridge heading SPEECH không nhãn |
| `address` | 4 | 311 | Xưng hô, gọi (ai) bằng danh xưng nào đó. | Students usually address their teachers as Mr. or Ms. at this school. | `address|8` | OALD `address_2` #5 (use a title) không nhãn; Cambridge không tách riêng |
| `address` | 7 | 314 | Đứng vào thế chuẩn bị đánh (quả golf). | The golfer took a deep breath before he stepped up to address the ball. | `address|11` | Cambridge heading SPORT có sense nhưng không nhãn; OALD không có |
| `court` | 1 | 3202 | Sân trong (ngôi nhà, lâu đài). | Children played happily in the quiet stone court behind the old house. | `court|0` | OALD `court_1` #6 (courtyard) không nhãn; Cambridge OPEN AREA không nhãn |
| `court` | 3 | 3204 | Cung điện nhà vua; triều đình (vua và triều thần). | Musicians and poets often gathered at the royal court to entertain the king. | `court|2` | OALD `court_1` #4–5 (palace, royal family) không nhãn; Cambridge ROYALTY không nhãn |
| `court` | 5 | 3206 | Ngõ cụt, khu nhà có tên 'Court' (dùng trong địa chỉ). | Their quiet apartment sits at the end of a narrow brick court off Main Street. | `court|4` | OALD `court_1` #7 (tên phố/nhà) không nhãn; Cambridge không có |
| `court` | 6 | 3208 | Tìm cách giành lấy, câu kéo (ủng hộ, khách hàng, tình cảm). | The startup is traveling to Singapore to court new international investors. | `court|6` | OALD `court_2` #2 (try to obtain) không nhãn; Cambridge TRY TO GET không nhãn |
| `court` | 8 | 3211 | Chuốc lấy, mời gọi (rủi ro, tai hoạ). | Driving too fast on icy mountain roads is a sure way to court disaster. | `court|9` | OALD `court_2` #3 (risk/invite sth unpleasant) không nhãn; Cambridge RISK không nhãn |
| `fan` | 3 | 5157 | Thổi bùng, bồi thêm (xung đột, căm giận). | His angry remarks only helped to fan the conflict between the two groups. | `fan|7` | OALD `fan_2` #3–4 không nhãn; Cambridge MAKE WORSE không nhãn |
| `fan` | 4 | 5158 | Xoè ra, trải ra hình quạt (fan out). | The illustrator used a wide brush to fan the bright paint across the poster. | `fan|8` | Cambridge heading SPREAD OUT (fan out) có nhưng không nhãn; OALD không tách riêng |
| `fan` | 5 | 5159 | Quạt cho mát; quạt lửa, quạt thóc (thổi gió vào). | He used a folded newspaper to fan himself on the crowded train. | `fan|9` | OALD `fan_2` #1 (blow air) không nhãn; Cambridge AIR không nhãn |
| `firm` | 6 | 5584 | Vững vàng (stand firm, hold firm: giữ vững lập trường). | You must stand firm and refuse to sign any contract you do not understand. | `firm|7` | OALD `firm_3` (adv) không nhãn; Cambridge không nhãn |
| `firm` | 7 | 5585 | Làm cho chắc, vững (đất nền, gốc cây). | Workers added heavy stones to firm the soft bank beside the bridge. | `firm|8` | OALD `firm_4` #1 không nhãn; Cambridge MAKE HARD không nhãn |
| `firm` | 8 | 5588 | Trở nên chắc/rắn lại (giá cả, pudding). | Oil prices began to firm after several producing countries cut supply. | `firm|11` | OALD `firm_4` #2 không nhãn; Cambridge STOP CHANGING không nhãn |
| `mark` | 3 | 8936 | Đốm, vằn trên da (người, con vật). | The white horse has a distinctive brown mark on its forehead. | `mark|2` | OALD `mark_2` #5 (spot on body) không nhãn; Cambridge không tách riêng |
| `mark` | 4 | 8937 | Dấu chữ thập thay chữ ký. | Unable to write his name, the elderly witness made his mark at the bottom of the contract. | `mark|3` | OALD `mark_2` #10 (cross as signature) không nhãn; Cambridge không có |
| `mark` | 5 | 8938 | Đích, mục tiêu (cần nhắm tới). | His guess was wide of the mark and missed the real reason for the delay. | `mark|4` | OALD `mark_2` #11 (target) không nhãn; Cambridge không có |
| `mark` | 7 | 8941 | Mức, ngưỡng (mốc điểm, mốc giá cần đạt). | Unfortunately, the new product did not quite come up to the mark in safety tests. | `mark|7` | OALD `mark_2` #7 (level reached) không nhãn; Cambridge LEVEL không nhãn |
| `mark` | 11 | 8946 | Thể hiện, biểu lộ (phẩm chất, thái độ); đặc trưng cho (cái gì). | A loud bell rings to mark the end of each school period. | `mark|12` | OALD `mark_1` #7 (show a quality) không nhãn; Cambridge REPRESENT không nhãn |
| `mark` | 12 | 8947 | Hãy để ý, nhớ cho (mark my words). | Mark my words, this new policy will cause problems later. | `mark|13` | OALD có sense (để ý/chú ý) nhưng không nhãn; Cambridge không nhãn |
| `order` | 6 | 10057 | Sắp xếp cho gọn gàng, có trật tự (đồ đạc, suy nghĩ). | Take ten minutes every evening to order your books and papers on the desk. | `order|8` | OALD `order_2` #4 (arrange/organize) không nhãn; Cambridge ARRANGE không nhãn |
| `step` | 4 | 14813 | Bước, đặt chân (vào đâu); giẫm (lên). | Please step inside the office and have a seat. | `step|6` | OALD `step_2` #1 (lift foot) không nhãn; Cambridge MOVE FOOT không nhãn |
| `watch` | 2 | 16703 | Sự canh gác, sự cảnh giác (trông chừng). | The guard kept a close watch over the museum gates all night. | `watch|1` | OALD `watch_2` #2 (act of watching) không nhãn; Cambridge LOOKING không nhãn |
| `watch` | 3 | 16704 | Người canh gác; kíp trực (trên tàu). | The night watch patrolled the castle walls until sunrise. | `watch|2` | OALD `watch_2` #3 (guard period/people) không nhãn; Cambridge không có |
| `watch` | 5 | 16711 | Rình, theo dõi (ai/cái gì). | Detectives began to watch the suspect's apartment for clues. | `watch|9` | OALD `watch_1` #5 (observe secretly) không nhãn; Cambridge không có |
| `watch` | 7 | 16713 | Chờ đợi, trông chờ (watch for: chờ đón ai/việc gì). | Sit by the window and watch for the school bus to arrive. | `watch|11` | OALD idiom `watch for` không nhãn; Cambridge không có |

Tổng: **26** sense (address 3, court 5, fan 3, firm 3, mark 6, order 1, step 1, watch 4).

---

# 3. review_flags.json cần thêm

Hiện tại **591** flag. Thêm **49** key → **640**: **23** key xoá hẳn + **26** key CEFR `NULL`.

**A. Xoá hẳn (23 key)**

```
`address|2`, `address|3`, `address|4`, `address|5`, `book|2`, `book|3`, `book|5`, `court|5`
`fan|2`, `fan|3`, `fan|4`, `fan|5`, `mark|6`, `mark|9`, `order|7`, `plan|2`
`step|4`, `step|5`, `step|10`, `step|11`, `step|12`, `watch|5`, `watch|7`
```

**B. CEFR `NULL` (26 key — sense ở §2.11)**

```
`address|1`, `address|8`, `address|11`, `court|0`, `court|2`, `court|4`, `court|6`, `court|9`
`fan|7`, `fan|8`, `fan|9`, `firm|7`, `firm|8`, `firm|11`, `mark|2`, `mark|3`
`mark|4`, `mark|7`, `mark|12`, `mark|13`, `order|8`, `step|6`, `watch|1`, `watch|2`
`watch|9`, `watch|11`
```

Key = index 0-based trong `batch_output` = `sense_order − 1`. Importer bỏ qua sense bị flag; sense đã gộp phải gộp bằng SQL (`combines_task.md` §5).

# 4. Ảnh hưởng sau khi làm (chỉ 10 từ này, **chưa** cộng `reports.md`)

| Mục | Trước | Sau | Δ |
|---|---|---|---|
| senses (toàn DB) | 24,057 | **24,010** | -47 |
| examples (toàn DB) | 42,818 | **42,677** | -141 |
| sense_contexts | 37,963 | **37,953** | -10 |
| sense_relations | 78,266 | **78,150** | -116 |
| sense_aliases | 1,917 | **1,916** | -1 |
| sense có cefr NULL | 0 | **26** | +26 |
| sense thiếu example | 0 | **0** | 0 |

CEFR per-sense: **27** ô đổi so với DB (đậm ở §2), **26** sense không có chứng cứ per-sense ⇒ `NULL` + flag (§2.11), **23** sense xoá hẳn (Tầng D).

# 5. Trạng thái

- `vocabulary.sqlite`: **chưa đụng**.
- `batch_input/`, `batch_output/`: chưa sửa.
- `review_flags.json`: vẫn 591 flag; 49 key ở §3 **chưa ghi**.
- Chờ `chốt` trước khi chạy SQL/import.
