# REPORTS 2 — 10 từ mẫu thứ hai (kết quả chốt, chưa ghi DB)

`CEFR_prediction.md` · `combines_task.md` · DB `vocabulary.sqlite` (23,166,976 B) **chưa chạy SQL nào**; 10 từ của `reports.md` **chưa** được cộng vào đây.

| Quyết định | Giá trị |
|---|---|
| 10 từ | balance, face, fish, fit, melt, net, ride, thin, wheel, witness (khác hoàn toàn `reports.md`) |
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
| 1 | `balance` | 3 | N,V, B1 | 17 | **9** | **5** | 3 | 5 |
| 2 | `face` | 14 | N,V, A1 | 17 | **9** | **5** | 4 | 4 |
| 3 | `fish` | 15 | N,V, A1 | 16 | **6** | **3** | 4 | 6 |
| 4 | `fit` | 15 | A,N,V, A2 | 19 | **13** | **9** | 5 | 1 |
| 5 | `melt` | 22 | N,V, B2 | 10 | **4** | **1** | 4 | 2 |
| 6 | `net` | 24 | A,N,V, B1 | 12 | **6** | **2** | 4 | 2 |
| 7 | `ride` | 30 | N,V, A1 | 16 | **6** | **3** | 5 | 5 |
| 8 | `thin` | 36 | A,V, A2 | 15 | **10** | **4** | 5 | 0 |
| 9 | `wheel` | 39 | N,V, A2 | 19 | **10** | **2** | 4 | 5 |
| 10 | `witness` | 40 | N,V, B2 | 11 | **8** | **5** | 3 | 0 |
| | **Tổng** | | | **152** | **81** | **39** | **41** | **30** |

**81** sense sống sau gộp/xoá = **39** sense chốt CEFR + **42** sense chưa chốt CEFR (danh sách riêng §2.11).
---

# 2. Chi tiết từng nhóm

## Nhóm 1 — `balance` (N,V, B1): 17 → **9 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **944** | 952 | Sự thăng bằng, cân bằng (của tư thế, lực, tỷ lệ). | N |
| **954** | 959, 958 | Làm cho cân xứng, cân đối; bù trừ cho cân nhau. | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 946 | 4 | Sự thăng trầm của số mệnh. | Sự thăng trầm của số mệnh: quá cổ/kì lạ, không có trong OALD + Cambridge ⇒ Tầng D (không đối chứng) | `balance|3` |
| 947 | 5 | (thiên văn học) cung thiên bình, toà thiên bình. | cung Thiên Bình (Libra) — chỉ có WordNet chống lưng; đã bỏ nguồn WordNet ⇒ OALD + Cambridge không có sense này ⇒ Tầng D nhánh 2 (CAM 'libra' chỉ nằm trong 'calibrate') | `balance|4` |
| 948 | 6 | Đối trọng. | đối trọng — chỉ có WordNet chống lưng; đã bỏ nguồn WordNet ⇒ OALD + Cambridge không có sense này ⇒ Tầng D nhánh 2 (CAM 'counterweight'=0) | `balance|5` |
| 949 | 7 | Quả lắc (đồng hồ). | quả lắc đồng hồ — chỉ có WordNet chống lưng; đã bỏ nguồn WordNet ⇒ OALD + Cambridge không có sense này ⇒ Tầng D nhánh 2 (CAM 'timepiece'=0, 'balance wheel'=0) | `balance|6` |
| 957 | 15 | Do dự, lưỡng lự. | Do dự, lưỡng lự: quá cổ/kì lạ, không có trong OALD + Cambridge ⇒ Tầng D (không đối chứng) | `balance|14` |

**Kết quả chốt CEFR: 5 sense** (4 sense còn lại chưa chốt, tách sang §2.11)

| order | id | gloss | cefr | example |
|---|---|---|---|---|
| 2 | 944 | Sự thăng bằng, cân bằng (của tư thế, lực, tỷ lệ). | B2 | The inner ear helps maintain physical balance when you spin around. |
| 4 | 950 | Bản quyết toán, bản đối chiếu thu chi. | B2 | The accountant prepared the annual balance showing all company income and expenses. |
| 5 | 951 | Số dư, số còn lại (của tài khoản, món nợ). | B2 | I checked my bank balance at the ATM before paying for the groceries. |
| 6 | 953 | Giữ thăng bằng, làm cho thăng bằng (tư thế, cân đối). | **B1** | The waiter carefully tried to balance four plates of soup on a single tray. |
| 7 | 954 | Làm cho cân xứng, cân đối; bù trừ cho cân nhau. | B2 | The architect added tall windows on the left side to balance the wide wooden porch on the right. |

Order thiếu trong bảng trên = sense chưa chốt CEFR: 1, 3, 8, 9 (xem §2.11).

---

## Nhóm 2 — `face` (N,V, A1): 17 → **9 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **5034** | 5036, 5037 | Đối diện, quay mặt về (phía nào đó). | V |
| **5039** | 5043 | Ra lệnh quay; quay (hàng quân). | V |
| **5040** | 5041 | Viền, phủ, tráng một lớp vật liệu lên bề mặt (cổ áo, mặt đường). | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 5029 | 3 | Thể diện, sĩ diện. | CAM face noun (RESPECT) C2 ⇒ Tầng D xoá hẳn | `face|2` |
| 5035 | 9 | Lật (quân bài). | lật quân bài ngửa lên — chỉ có WordNet chống lưng; đã bỏ nguồn WordNet ⇒ OALD + Cambridge không có sense này ⇒ Tầng D nhánh 2 (CAM 'playing card'=0, 'turn the face'=0) | `face|8` |
| 5039 | 13 | Ra lệnh quay. | quay (hàng quân) — chỉ có WordNet chống lưng; đã bỏ nguồn WordNet ⇒ OALD + Cambridge không có sense này ⇒ Tầng D nhánh 2 | `face|12` |
| 5042 | 16 | Hồ (chè). | quá cổ, không có trong OALD/Cambridge ⇒ Tầng D (không đối chứng) | `face|15` |

**Kết quả chốt CEFR: 5 sense** (4 sense còn lại chưa chốt, tách sang §2.11)

| order | id | gloss | cefr | example |
|---|---|---|---|---|
| 1 | 5027 | Mặt (bộ phận cơ thể người). | A1 | Remember to wash your face with warm water before going to bed. |
| 2 | 5028 | Vẻ mặt, nét mặt (thể hiện cảm xúc). | **A1** | A look of surprise appeared on her face when she opened the gift. |
| 4 | 5031 | Bề mặt (mặt phẳng của vật, đất, nước). | **B2** | The climbers carefully made their way up the steep rock face of the cliff. |
| 6 | 5033 | Đương đầu, đối mặt với (khó khăn, thực tế). | **B2** | Firefighters often have to face dangerous situations to rescue trapped people. |
| 7 | 5034 | Đối diện, quay mặt về (phía nào đó). | **B1** | The witness had to face the judge and answer every question honestly. |

Order thiếu trong bảng trên = sense chưa chốt CEFR: 3, 5, 8, 9 (xem §2.11).

---

## Nhóm 3 — `fish` (N,V, A1): 16 → **6 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **5605** | 5608, 5610 | Câu cá, đánh cá (ở một vùng nước). | V |
| **5611** | 5612 | Miếng nẹp, thanh nối (ở cột buồm, đường ray). | N |
| **5613** | 5614 | Nẹp, nối (bằng thanh nẹp). | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 5602 | 3 | Chòm sao Cá. | chòm sao Cá (Pisces) — chỉ có WordNet chống lưng; đã bỏ nguồn WordNet ⇒ OALD + Cambridge không có sense này ⇒ Tầng D nhánh 2 (CAM 'Pisces'=0, 'zodiac'=0) | `fish|2` |
| 5603 | 4 | Người cắn câu, người bị mồi chài. | Người bị mồi chài: quá cổ/kì lạ, không có trong OALD + Cambridge ⇒ Tầng D (không đối chứng) | `fish|3` |
| 5609 | 10 | Rút, lấy, kéo, moi. | Rút, lấy, kéo, moi ra: quá cổ/kì lạ, không có trong OALD + Cambridge ⇒ Tầng D (không đối chứng) | `fish|9` |
| 5611 | 12 | Miếng gỗ nẹp, miếng sắt nẹp (ở cột buồm, ở chỗ nối). | Miếng nẹp, thanh nối (cột buồm, đường ray): quá cổ/kì lạ, không có trong OALD + Cambridge ⇒ Tầng D (không đối chứng) | `fish|11` |
| 5613 | 14 | Nẹp (bằng gỗ hay sắt). | Nẹp, nối (bằng thanh nẹp): quá cổ/kì lạ, không có trong OALD + Cambridge ⇒ Tầng D (không đối chứng) | `fish|13` |
| 5615 | 16 | Thẻ (bằng ngà... dùng thay tiền để đánh bài). | Thẻ (thay tiền đánh bài): quá cổ/kì lạ, không có trong OALD + Cambridge ⇒ Tầng D (không đối chứng) | `fish|15` |

**Kết quả chốt CEFR: 3 sense** (3 sense còn lại chưa chốt, tách sang §2.11)

| order | id | gloss | cefr | example |
|---|---|---|---|---|
| 1 | 5600 | Cá (con vật sống dưới nước). | A1 | Colorful tropical fish swim around the coral reef. |
| 2 | 5601 | Thịt cá dùng làm thức ăn. | **A1** | She grilled fresh fish with lemon and herbs for dinner. |
| 4 | 5605 | Câu cá, đánh cá (ở một vùng nước). | **B1** | My grandfather likes to fish by the quiet lake every Sunday morning. |

Order thiếu trong bảng trên = sense chưa chốt CEFR: 3, 5, 6 (xem §2.11).

---

## Nhóm 4 — `fit` (A,N,V, A2): 19 → **13 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **5621** | 5620 | Cơn đau, cơn ngất (bất chợt, dữ dội). | N |
| **5625** | 5626 | Độ vừa vặn (của quần áo); kiểu cắt may ôm vừa người. | N |
| **5627** | 5628 | Thích hợp, dùng được (cho mục đích); xứng đáng với. | A |
| **5633** | 5634, 5636 | Vừa, hợp (kích cỡ, hình dáng); làm cho vừa vặn. | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 5619 | 1 | Đoạn thơ ((cũng) fytte). | Đoạn thơ (fytte): quá cổ/kì lạ, không có trong OALD + Cambridge ⇒ Tầng D (không đối chứng) | `fit|0` |

**Kết quả chốt CEFR: 9 sense** (4 sense còn lại chưa chốt, tách sang §2.11)

| order | id | gloss | cefr | example |
|---|---|---|---|---|
| 1 | 5621 | Cơn đau, cơn ngất (bất chợt, dữ dội). | **C1** | Due to the extreme heat, the soldier collapsed in a sudden fainting fit. |
| 2 | 5622 | Cơn ho, cơn cười (bất chợt, không kìm được). | **C1** | In a sudden fit of energy, he cleaned the entire garage in two hours. |
| 3 | 5623 | Cơn xúc động mạnh (giận, vui); cơn hứng. | **C1** | He threw his phone across the room in a fit of anger. |
| 5 | 5625 | Độ vừa vặn (của quần áo); kiểu cắt may ôm vừa người. | **B2** | I prefer shirts with a slim fit rather than a baggy style. |
| 6 | 5627 | Thích hợp, dùng được (cho mục đích); xứng đáng với. | **C1** | Make sure the equipment is safe and fit for use before starting the job. |
| 8 | 5630 | Khoẻ mạnh, sung sức (nhờ luyện tập). | **A2** | She runs five kilometers every morning to stay fit and energetic. |
| 11 | 5633 | Vừa, hợp (kích cỡ, hình dáng); làm cho vừa vặn. | **A2** | These leather boots fit me perfectly without pinching my toes. |
| 12 | 5635 | Lắp đặt (thiết bị) vào đúng chỗ. | **B2** | Mechanics will fit new brakes onto the truck before the inspection. |
| 13 | 5637 | Phù hợp, ăn khớp với nhau (hai phần, hai người). | **B2** | Her experience in finance seems to fit the requirements of the job. |

Order thiếu trong bảng trên = sense chưa chốt CEFR: 4, 7, 9, 10 (xem §2.11).

---

## Nhóm 5 — `melt` (N,V, B2): 10 → **4 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **9131** | 9135 | Tan chảy, hoá lỏng; làm cho tan chảy. | V |
| **9133** | 9134, 9136, 9137 | Mềm lòng, nhụt đi; làm cho mềm lòng, làm nhụt đi (cảm xúc, cảnh giác). | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 9129 | 2 | Kim loại nấu chảy. | Kim loại nấu chảy: quá cổ/kì lạ, không có trong OALD + Cambridge ⇒ Tầng D (không đối chứng) | `melt|1` |
| 9130 | 3 | Mẻ nấu kim loại. | Mẻ nấu (kim loại): quá cổ/kì lạ, không có trong OALD + Cambridge ⇒ Tầng D (không đối chứng) | `melt|2` |

**Kết quả chốt CEFR: 1 sense** (3 sense còn lại chưa chốt, tách sang §2.11)

| order | id | gloss | cefr | example |
|---|---|---|---|---|
| 2 | 9131 | Tan chảy, hoá lỏng; làm cho tan chảy. | B2 | The snowman began to melt quickly under the bright afternoon sun. |

Order thiếu trong bảng trên = sense chưa chốt CEFR: 1, 3, 4 (xem §2.11).

---

## Nhóm 6 — `net` (A,N,V, B1): 12 → **6 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **9620** | 9622 | Lưới (bắt cá, chắn bóng, tóc); vải lưới, vải màn. | N |
| **9624** | 9625, 9628 | Bắt bằng lưới; giăng lưới, bủa vây (cả nghĩa bóng). | V |
| **9627** | 9629 | Đan lưới, đan võng. | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 9621 | 2 | Cạm, bẫy. | cạm bẫy (bóng) — chỉ có WordNet chống lưng; đã bỏ nguồn WordNet ⇒ OALD + Cambridge không có sense này ⇒ Tầng D nhánh 2 (CAM 'trap' chỉ là link topic) | `net|1` |
| 9627 | 8 | Đan (lưới, võng... ). | đan lưới/võng — chỉ có WordNet chống lưng; đã bỏ nguồn WordNet ⇒ OALD + Cambridge không có sense này ⇒ Tầng D nhánh 2 (CAM net verb chỉ có CATCH + 'net sth for sb') | `net|7` |

**Kết quả chốt CEFR: 2 sense** (4 sense còn lại chưa chốt, tách sang §2.11)

| order | id | gloss | cefr | example |
|---|---|---|---|---|
| 1 | 9620 | Lưới (bắt cá, chắn bóng, tóc); vải lưới, vải màn. | B1 | The kitchen staff must wear a hair net while preparing meals. |
| 6 | 9631 | Thuần, thực (lợi nhuận sau khi trừ thuế, chi phí). | C1 | Her net salary is much lower than her gross pay after taxes are deducted. |

Order thiếu trong bảng trên = sense chưa chốt CEFR: 2, 3, 4, 5 (xem §2.11).

---

## Nhóm 7 — `ride` (N,V, A1): 16 → **6 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **12572** | 12573, 12580, 12581 | Cưỡi ngựa, đi ngựa (qua một vùng nào đó). | V |
| **12575** | 12576, 12584 | Trôi, lướt bập bềnh trên (sóng, gió); (tàu) thả neo nằm im. | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 12570 | 2 | Đường xe ngựa đi qua rừng. | Đường đi ngựa qua rừng: quá cổ/kì lạ, không có trong OALD + Cambridge ⇒ Tầng D (không đối chứng) | `ride|1` |
| 12571 | 3 | Lớp kỵ binh mới tuyển. | Lớp kỵ binh mới tuyển: quá cổ/kì lạ, không có trong OALD + Cambridge ⇒ Tầng D (không đối chứng) | `ride|2` |
| 12577 | 9 | Gối lên nhau. | Gối lên nhau: quá cổ/kì lạ, không có trong OALD + Cambridge ⇒ Tầng D (không đối chứng) | `ride|8` |
| 12578 | 10 | Mặc cả quần áo đi ngựa mà cân (người đi ngựa). | Mặc cả quần áo đi ngựa mà cân: quá cổ/kì lạ, không có trong OALD + Cambridge ⇒ Tầng D (không đối chứng) | `ride|9` |
| 12579 | 11 | Thuộc vào loại (tốt, xấu, êm, xóc...) cho ngựa chạy (khoảng đất). | xe chạy êm/xóc — chỉ có WordNet chống lưng; đã bỏ nguồn WordNet ⇒ OALD + Cambridge không có sense này ⇒ Tầng D nhánh 2 | `ride|10` |

**Kết quả chốt CEFR: 3 sense** (3 sense còn lại chưa chốt, tách sang §2.11)

| order | id | gloss | cefr | example |
|---|---|---|---|---|
| 1 | 12569 | Chuyến đi chơi bằng ngựa hoặc xe (xe đạp, ô tô...). | **A2** | The train ride from the airport to the city center takes about thirty minutes. |
| 2 | 12572 | Cưỡi ngựa, đi ngựa (qua một vùng nào đó). | A1 | She learned to ride at her grandfather's farm when she was only eight years old. |
| 3 | 12574 | Đi xe như hành khách (buýt, tàu, xe điện, xe đạp). | A2 | I usually ride my bicycle to school when the weather is sunny. |

Order thiếu trong bảng trên = sense chưa chốt CEFR: 4, 5, 6 (xem §2.11).

---

## Nhóm 8 — `thin` (A,V, A2): 15 → **10 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **15655** | 15656 | Yếu ớt, mỏng (giọng nói); nghèo nàn, thiếu sức thuyết phục (lý lẽ). | A |
| **15658** | 15662 | Làm cho mỏng đi; mỏng dần ra (bề mặt, lớp). | V |
| **15659** | 15663 | Làm gầy đi; gầy đi (người). | V |
| **15660** | 15664 | Pha loãng, làm loãng; loãng ra (chất lỏng). | V |
| **15661** | 15665 | Tỉa bớt, làm thưa đi (cây, tóc); thưa bớt đi. | V |

**Kết quả chốt CEFR: 4 sense** (6 sense còn lại chưa chốt, tách sang §2.11)

| order | id | gloss | cefr | example |
|---|---|---|---|---|
| 1 | 15651 | Mỏng, mảnh (bề mặt vật thể mỏng). | A2 | Be careful walking on the lake because the ice is very thin. |
| 2 | 15652 | Gầy, mảnh khảnh (người). | **A2** | He looked very thin and pale after being sick for two weeks. |
| 3 | 15653 | Loãng, lỏng (chất lỏng pha thêm nước). | B1 | Add a little flour if the soup is too thin and watery. |
| 4 | 15654 | Thưa thớt, lơ thơ (cây, tóc, dân cư). | B1 | Traffic is usually thin on Sunday mornings before eight o'clock. |

Order thiếu trong bảng trên = sense chưa chốt CEFR: 5, 6, 7, 8, 9, 10 (xem §2.11).

---

## Nhóm 9 — `wheel` (N,V, A2): 19 → **10 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **16889** | 16895 | Bộ máy, hệ thống bánh xe (cơ cấu vận hành của máy móc). | N |
| **16897** | 16898 | Lăn, đẩy cho lăn (vật tròn); dắt (xe đạp) đi. | V |
| **16899** | 16903, 16905 | Quay, xoay tròn; làm cho quay, xoay tròn. | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 16890 | 3 | Xe hình (để buộc tội nhân vào mà đánh). | xe hình tra tấn — chỉ có WordNet chống lưng; đã bỏ nguồn WordNet ⇒ OALD + Cambridge không có sense này ⇒ Tầng D nhánh 2 (CAM 'torture'=0, 'rack'=0) | `wheel|2` |
| 16893 | 6 | Sự quay tròn, sự xoay; (quân sự) sự quay. | Sự quay tròn, sự xoay; (quân sự) sự quay: quá cổ/kì lạ, không có trong OALD + Cambridge ⇒ Tầng D (không đối chứng) | `wheel|5` |
| 16894 | 7 | Sự thăng trầm. | Sự thăng trầm (vòng xoay vận mệnh): quá cổ/kì lạ, không có trong OALD + Cambridge ⇒ Tầng D (không đối chứng) | `wheel|6` |
| 16901 | 14 | Xử tội xe hình; đánh nhừ tử. | Xử tội xe hình; đánh nhừ tử: quá cổ/kì lạ, không có trong OALD + Cambridge ⇒ Tầng D (không đối chứng) | `wheel|13` |
| 16906 | 19 | Đi xe đạp. | đi xe đạp — chỉ có WordNet chống lưng; đã bỏ nguồn WordNet ⇒ OALD + Cambridge không có sense này ⇒ Tầng D nhánh 2 (CAM chỉ có ví dụ 'wheel of my bicycle', không có sense) | `wheel|18` |

**Kết quả chốt CEFR: 2 sense** (8 sense còn lại chưa chốt, tách sang §2.11)

| order | id | gloss | cefr | example |
|---|---|---|---|---|
| 1 | 16888 | Bánh xe (của xe cộ, máy móc; cả nghĩa bóng). | A2 | One front wheel on my bicycle got a flat tire this morning. |
| 4 | 16892 | Bánh lái, tay lái (của tàu, ô tô). | B1 | Keep both hands on the wheel while driving through heavy rain. |

Order thiếu trong bảng trên = sense chưa chốt CEFR: 2, 3, 5, 6, 7, 8, 9, 10 (xem §2.11).

---

## Nhóm 10 — `witness` (N,V, B2): 11 → **8 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **17107** | 17108 | Bằng chứng, lời khai chứng thực cho một sự việc. | N |
| **17113** | 17114 | Chứng tỏ, cho thấy (sự việc, kết quả cho biết điều gì). | V |
| **17116** | 17117 | Làm chứng, chứng thực (xác nhận sự việc là đúng). | V |

**Kết quả chốt CEFR: 5 sense** (3 sense còn lại chưa chốt, tách sang §2.11)

| order | id | gloss | cefr | example |
|---|---|---|---|---|
| 1 | 17107 | Bằng chứng, lời khai chứng thực cho một sự việc. | B2 | The brave citizen agreed to give witness in court against the thief. |
| 2 | 17109 | Người chứng kiến sự việc (eyewitness). | **B2** | Police are looking for anyone who was a witness to the car crash. |
| 3 | 17110 | Nhân chứng khai trước toà án. | **B2** | The lawyer asked the witness to tell the jury everything she heard. |
| 4 | 17111 | Người ký tên làm chứng trên đơn từ, tờ khai. | **B2** | You need an adult witness to sign your passport application form. |
| 5 | 17112 | Tận mắt chứng kiến (sự việc, sự kiện). | **B2** | Did anyone witness the accident on Main Street this morning? |

Order thiếu trong bảng trên = sense chưa chốt CEFR: 6, 7, 8 (xem §2.11).

---

## 2.11 — Sense chưa chốt CEFR (`cefr = NULL`): 42 sense

Sense dưới đây **vẫn được giữ** nhưng **không nguồn nào gán CEFR cho chính sense đó** (OALD có sense nhưng không nhãn, Cambridge không phủ) ⇒ `cefr = NULL` + flag — không kế thừa mức của từ. Vì vậy chúng **không nằm trong danh sách chốt** ở trên.

| Từ | order (mới) | id | gloss | example | flag | nguồn đã tra |
|---|---|---|---|---|---|---|
| `balance` | 1 | 943 | Cái cân, cán cân (dụng cụ để cân). | She placed the flour on the kitchen balance to measure two hundred grams. | `balance|0` | OALD balance_1 #6 'instrument for weighing' không nhãn; CAM (WEIGHING MACHINE) không nhãn |
| `balance` | 3 | 945 | Sự cân nhắc kỹ lưỡng (mọi mặt của vấn đề). | After a careful balance of the pros and cons, the manager chose the safer plan. | `balance|2` | OALD chỉ có idiom 'in the balance' không nhãn; CAM (CONSIDER EQUALLY) không nhãn |
| `balance` | 8 | 955 | Cân nhắc, so sánh (hai việc, hai phương án). | Managers must carefully balance short-term profits against long-term staff welfare. | `balance|12` | OALD balance_2 #4 'compare' không nhãn |
| `balance` | 9 | 956 | Quyết toán, cân đối sổ sách. | Every Friday evening, the shopkeeper stays late to balance the cash register and daily accounts. | `balance|13` | OALD balance_2 #5/#6 money không nhãn |
| `face` | 3 | 5030 | Bộ mặt, diện mạo (bề ngoài của người, vùng đất). | Although she was nervous inside, she put on a brave face during the interview. | `face|3` | OALD #7/#8 character/aspect không nhãn; CAM (FRONT) không nhãn |
| `face` | 5 | 5032 | Mặt tiền, phía trước (của toà nhà). | Workers are cleaning the stone face of the historic town hall. | `face|5` | OALD #6 front of clock không nhãn; CAM (FRONT) không nhãn |
| `face` | 8 | 5038 | Đặt hai đội đối mặt để bắt đầu trận (khúc côn cầu trên băng). | The referee dropped the puck to face the two hockey players at center ice. | `face|11` | OALD không có sense thể thao này |
| `face` | 9 | 5040 | Viền, phủ, tráng một lớp vật liệu lên bề mặt (cổ áo, mặt đường). | The tailor decided to face the collar of the wool jacket with black velvet. | `face|13` | OALD face_2 #6 cover surface không nhãn; CAM không nhãn (DB C2 là mức cũ, không có nguồn) |
| `fish` | 3 | 5604 | Gã, kiểu người (có cá tính đặc biệt, thường kèm tính từ). | Nobody knows him well because he is a bit of a cold fish. | `fish|4` | OALD idiom không nhãn |
| `fish` | 5 | 5606 | Mò, sờ tìm (cái gì) dưới nước. | He used a long stick to fish his keys out of the pool. | `fish|6` | OALD fish_2 #4 không nhãn; CAM (SEARCH) không nhãn |
| `fish` | 6 | 5607 | Câu, moi (thông tin, bí mật) một cách khéo léo. | The journalist tried to fish for information about the secret merger. | `fish|7` | OALD không có sense; CAM (SEARCH) không nhãn |
| `fit` | 4 | 5624 | Sự lắp vừa, sự điều chỉnh cho vừa vặn. | The tailor scheduled a second fit to adjust the sleeves of the jacket. | `fit|5` | OALD không có sense này |
| `fit` | 7 | 5629 | Sẵn sàng, đến lúc phải (làm gì). | After a good night's sleep, the hikers were fit to continue the climb. | `fit|10` | OALD fit_2 #3 không nhãn |
| `fit` | 9 | 5631 | Bực, hoang mang đến nỗi có thể làm bậy (fit to be tied). | After walking twenty miles in the heat, the travelers were fit to drop. | `fit|12` | idiom, không nhãn |
| `fit` | 10 | 5632 | (Như phó từ) đến nỗi (fit to drop: mệt đến nỗi sắp lăn ra). | The comedian was so funny that the audience laughed fit to burst. | `fit|13` | idiom, không nhãn |
| `melt` | 1 | 9128 | Sự tan chảy (bơ, tuyết, kim loại khi nấu). | Warm spring weather caused a rapid melt of the mountain snow. | `melt|0` | OALD chỉ có trang verb; không có chứng cứ per-sense cho danh từ |
| `melt` | 3 | 9132 | Vã mồ hôi, vã mỡ ra (khi nóng bức). | Walking in the humid summer heat made everyone melt with sweat. | `melt|4` | OALD melt_1 #3 'extremely hot' không nhãn |
| `melt` | 4 | 9133 | Mềm lòng, nhụt đi; làm cho mềm lòng, làm nhụt đi (cảm xúc, cảnh giác). | Her cold heart began to melt when she saw the puppy shivering outside. | `melt|5` | OALD melt_1 #2 'feeling becomes gentler/less strong' không nhãn; CAM (FEEL LOVE) không nhãn |
| `net` | 2 | 9623 | Mạng lưới (đường giao thông, người, máy tính). | You can search for almost any recipe on the net nowadays. | `net|3` | OALD #6 'network' không nhãn; CAM không có sense network |
| `net` | 3 | 9624 | Bắt bằng lưới; giăng lưới, bủa vây (cả nghĩa bóng). | Local fishermen net fresh shrimp along the coast every morning. | `net|4` | OALD net_4 #2/#3 không nhãn; CAM (CATCH) không nhãn |
| `net` | 4 | 9626 | Che, phủ (cái gì) bằng lưới. | Gardeners net their berry bushes in summer to protect the fruit from birds. | `net|6` | OALD net_4 #5 không nhãn |
| `net` | 5 | 9630 | Thu được lãi thực (sau khi trừ hết chi phí). | The charity concert managed to net over ten thousand dollars after expenses. | `net|10` | OALD net_4 #1 không nhãn |
| `ride` | 4 | 12575 | Trôi, lướt bập bềnh trên (sóng, gió); (tàu) thả neo nằm im. | White clouds ride slowly across the bright blue afternoon sky. | `ride|6` | OALD ride_1 #5 không nhãn |
| `ride` | 5 | 12582 | Cho cưỡi lên (đưa ai cưỡi lên ngựa, xe). | The father likes to ride his young son on his back around the yard. | `ride|13` | không nguồn nào gán |
| `ride` | 6 | 12583 | Đè nặng, giày vò, day dứt (nỗi lo, mặc cảm áp chế tâm trí). | Deep guilt and regret continue to ride his mind long after the mistake. | `ride|14` | OALD ride_1 #7 không nhãn |
| `thin` | 5 | 15655 | Yếu ớt, mỏng (giọng nói); nghèo nàn, thiếu sức thuyết phục (lý lẽ). | The sick patient spoke in a thin, weak voice from his hospital bed. | `thin|4` | OALD #10 'poor quality' không nhãn; CAM (WEAK) không nhãn |
| `thin` | 6 | 15657 | Khó chịu, buồn chán (không khí, câu chuyện nhạt nhẽo). | He has been having a rather thin time since he lost his job last month. | `thin|6` | OALD #7/#8 (sound, smile) không nhãn |
| `thin` | 7 | 15658 | Làm cho mỏng đi; mỏng dần ra (bề mặt, lớp). | Workers use heavy rollers to thin the metal sheets before cutting them. | `thin|7` | OALD thin_3 #3 không nhãn; CAM (LESS THICK) không nhãn |
| `thin` | 8 | 15659 | Làm gầy đi; gầy đi (người). | The long illness seemed to thin his face and weaken his body. | `thin|8` | OALD thin_3 #3 không nhãn |
| `thin` | 9 | 15660 | Pha loãng, làm loãng; loãng ra (chất lỏng). | You can thin the sauce with a splash of warm chicken broth. | `thin|9` | OALD thin_3 #1 không nhãn |
| `thin` | 10 | 15661 | Tỉa bớt, làm thưa đi (cây, tóc); thưa bớt đi. | In spring, gardeners thin the young seedlings so each plant has room to grow. | `thin|10` | OALD thin_3 #2/#3 không nhãn |
| `wheel` | 2 | 16889 | Bộ máy, hệ thống bánh xe (cơ cấu vận hành của máy móc). | The technician oiled the large toothed wheel inside the factory press. | `wheel|1` | OALD wheel_1 #4/#5 không nhãn; CAM không nhãn |
| `wheel` | 3 | 16891 | Bánh xoay, bàn quay (của thợ gốm). | The potter shaped the wet clay into a tall vase on the spinning wheel. | `wheel|3` | OALD không có sense bàn quay gốm |
| `wheel` | 5 | 16896 | (Thông tục) Xe đạp. | He hopped on his trusty old wheel and rode down the quiet country lane. | `wheel|8` | OALD #3 'a car' không nhãn; CAM (CHEESE/ROUND OBJECT) không nhãn ⇒ không có chứng cứ C2, KHÔNG xoá |
| `wheel` | 6 | 16897 | Lăn, đẩy cho lăn (vật tròn); dắt (xe đạp) đi. | She helped her elderly neighbor wheel the heavy grocery cart up the ramp. | `wheel|9` | OALD wheel_2 #1 không nhãn; CAM verb (MOVE ON WHEELS) không nhãn |
| `wheel` | 7 | 16899 | Quay, xoay tròn; làm cho quay, xoay tròn. | Workers use large levers to wheel the heavy turntable into position. | `wheel|11` | OALD wheel_2 #3/#4 không nhãn |
| `wheel` | 8 | 16900 | Chở, đưa (ai) đi bằng xe lăn. | A nurse came to wheel the recovering patient into the sunny garden. | `wheel|12` | OALD không có |
| `wheel` | 9 | 16902 | Cho (hàng quân) quay, xoay lại (theo lệnh). | The sergeant ordered the platoon to wheel right and face the parade ground. | `wheel|14` | OALD không có |
| `wheel` | 10 | 16904 | Lượn vòng, bay vòng tròn (chim, máy bay). | A flock of white seagulls wheeled slowly above the fishing boat. | `wheel|16` | OALD wheel_2 #3 không nhãn |
| `witness` | 6 | 17113 | Chứng tỏ, cho thấy (sự việc, kết quả cho biết điều gì). | Fossil records witness the gradual evolution of marine mammals over millions of years. | `witness|6` | OALD witness_2 #4/#5 không nhãn; CAM (SHOW) không nhãn |
| `witness` | 7 | 17115 | Ký tên làm chứng trên giấy tờ. | Two independent people must witness the signing of a will. | `witness|8` | OALD witness_2 #3 không nhãn; CAM không nhãn |
| `witness` | 8 | 17116 | Làm chứng, chứng thực (xác nhận sự việc là đúng). | He refused to witness against his own brother in court. | `witness|9` | OALD witness_2 #6 không nhãn |

Tổng: **42** sense (balance 4, face 4, fish 3, fit 4, melt 3, net 4, ride 3, thin 6, wheel 8, witness 3).

---

# 3. review_flags.json cần thêm

Hiện tại **591** flag. Thêm **72** key → **663**: **30** key xoá hẳn + **42** key CEFR `NULL`.

**A. Xoá hẳn (30 key)**

```
`balance|3`, `balance|4`, `balance|5`, `balance|6`, `balance|14`, `face|2`, `face|8`, `face|12`
`face|15`, `fish|2`, `fish|3`, `fish|9`, `fish|11`, `fish|13`, `fish|15`, `fit|0`
`melt|1`, `melt|2`, `net|1`, `net|7`, `ride|1`, `ride|2`, `ride|8`, `ride|9`
`ride|10`, `wheel|2`, `wheel|5`, `wheel|6`, `wheel|13`, `wheel|18`
```

**B. CEFR `NULL` (42 key — sense ở §2.11)**

```
`balance|0`, `balance|2`, `balance|12`, `balance|13`, `face|3`, `face|5`, `face|11`, `face|13`
`fish|4`, `fish|6`, `fish|7`, `fit|5`, `fit|10`, `fit|12`, `fit|13`, `melt|0`
`melt|4`, `melt|5`, `net|3`, `net|4`, `net|6`, `net|10`, `ride|6`, `ride|13`
`ride|14`, `thin|4`, `thin|6`, `thin|7`, `thin|8`, `thin|9`, `thin|10`, `wheel|1`
`wheel|3`, `wheel|8`, `wheel|9`, `wheel|11`, `wheel|12`, `wheel|14`, `wheel|16`, `witness|6`
`witness|8`, `witness|9`
```

Key = index 0-based trong `batch_output` = `sense_order − 1`. Importer bỏ qua sense bị flag; sense đã gộp phải gộp bằng SQL (`combines_task.md` §5).

# 4. Ảnh hưởng sau khi làm (chỉ 10 từ này, **chưa** cộng `reports.md`)

| Mục | Trước | Sau | Δ |
|---|---|---|---|
| senses (toàn DB) | 24,057 | **23,986** | -71 |
| examples (toàn DB) | 42,818 | **42,621** | -197 |
| sense_contexts | 37,963 | **37,990** | +27 |
| sense_relations | 78,266 | **78,240** | -26 |
| sense_aliases | 1,917 | **1,918** | +1 |
| sense có cefr NULL | 0 | **42** | +42 |
| sense thiếu example | 0 | **0** | 0 |

CEFR per-sense: **22** ô đổi so với DB (đậm ở §2), **42** sense không có chứng cứ per-sense ⇒ `NULL` + flag (§2.11), **30** sense xoá hẳn (Tầng D).

# 5. Trạng thái

- `vocabulary.sqlite`: **chưa đụng**.
- `batch_input/`, `batch_output/`: chưa sửa.
- `review_flags.json`: vẫn 591 flag; 72 key ở §3 **chưa ghi**.
- Chờ `chốt` trước khi chạy SQL/import.
