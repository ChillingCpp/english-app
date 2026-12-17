# REPORTS — 10 từ mẫu (kết quả chốt, chưa ghi DB)

`combines_task.md` · DB `vocabulary.sqlite` SHA256 `24D7BB323EC8EBDE3B3CF3C2F357F00C98A81E422F4F1715933EA7EA2129C90D` (23,166,976 B). **Chưa chạy SQL nào trên DB.**

| Quyết định | Giá trị |
|---|---|
| Gloss đích | viết lại sạch nhất, bỏ ngoặc/lỗi cắt chữ |
| CEFR | giữ đúng mức `build_sense_cefr.py` gán cho anchor; không bịa mức mới |
| Alias trùng sau gộp | dedupe giữ 1 (chỉ `iron`: `press` ×2 → 1) |
| Example | **đúng 1 câu / sense** (câu đầu theo `id` của anchor) |
| Lọc sense Nhóm 2–10 | chỉ giữ sense có trong OALD/LDOCE; không có trong cả hai → xoá |
| `weigh` #16795/#16799 | không gộp |
| R1 (`sense_merges.json`) | chưa duyệt, chưa làm |

---

# 1. Tổng hợp

| Nhóm | Từ | Batch | pos, CEFR | Trước | Sau | Gộp | Xoá |
|---|---|---|---|---|---|---|---|
| 1 | `chip` | 6 | N,V, A2 | 23 | **5** | 18 | 1 |
| 2 | `count` | 9 | V, A2 | 10 | **7** | 2 | 1 |
| 3 | `deal` | 9 | V, A2 | 16 | **9** | 7 | 0 |
| 4 | `dress` | 11 | V, A1 | 15 | **9** | 3 | 3 |
| 5 | `iron` | 19 | V, B1 | 13 | **6** | 4 | 3 |
| 6 | `point` | 27 | N, A1 | 30 | **14** | 4 | 12 |
| 7 | `propose` | 28 | V, B2 | 7 | **4** | 3 | 0 |
| 8 | `stamp` | 34 | V, A2 | 14 | **9** | 3 | 2 |
| 9 | `poll` | 58 | V, C1 | 19 | **5** | 2 | 12 |
| 10 | `double` | 11 | V, A2 | 26 | **8** | 9 | 9 |
| | **Tổng** | | | **173** | **76** | **55** | **43** |

---

# 2. Chi tiết từng nhóm

## Nhóm 1 — `chip` (N,V, A2): 23 → **5 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **2364** | 2365, 2366, 2371, 2372, 2373, 2374, 2375, 2376, 2379, 2380, 2381 | Mảnh vỡ, chỗ sứt mẻ; vỏ bào, mạt giũa; đẽo, đục khắc; đập vỡ, mổ vỡ (vỏ trứng); tróc từng mảng (sơn); nan (để đan). | N,V |
| **2367** | 2368, 2377 | Khoanh mỏng, lát mỏng (quả, khoai tây...); khoai tây rán; xắt, thái thành lát mỏng. | N,V |
| **2369** | 2370, 2382, 2383, 2384 | Tiền; phỉnh/thẻ đánh bạc; (chip in) góp tiền, góp vốn; nói xen vào. | N,V |
| **2385** | 2386 | Miếng khoèo, miếng ngáng chân (đấu vật); khoèo, ngáng chân. | N,V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 2378 | 15 | Chế giễu, chế nhạo. | `chip` = chế giễu: không từ điển Anh nào có, lỗi `dictionary.db`. | `chip|14` |

Flag **đã có sẵn** trong `review_flags.json`: `chip|14`.

**Kết quả: 5 sense**

| order | gloss | cefr | example |
|---|---|---|---|
| 1 | Vi mạch, mạch tích hợp (trong máy tính, điện thoại). | A2 | The new phone has a faster chip that handles games without slowing down. |
| 2 | Mảnh vỡ, chỗ sứt mẻ; vỏ bào, mạt giũa; đẽo, đục khắc; đập vỡ, mổ vỡ (vỏ trứng); tróc từng mảng (sơn); nan (để đan). | A2 | Sweep up every wooden chip and pile of sawdust on the workshop floor after using the lathe. |
| 3 | Khoanh mỏng, lát mỏng (quả, khoai tây...); khoai tây rán; xắt, thái thành lát mỏng. | B1 | Each dried banana chip is baked without extra sugar for a light afternoon snack. |
| 4 | Tiền; phỉnh/thẻ đánh bạc; (chip in) góp tiền, góp vốn; nói xen vào. | B1 | After selling his small business, he was finally in the chips and could afford a new house. |
| 5 | Miếng khoèo, miếng ngáng chân (đấu vật); khoèo, ngáng chân. | B1 | The wrestler won the match in seconds using a sudden leg chip that sent his opponent onto the mat. |

chip là quyết định riêng đã chốt trước đó: 23 → 5 sense, trộn N/V, thêm sense `vi mạch` ở order 1.

---

## Nhóm 2 — `count` (V, A2): 10 → **6 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **3156** | 3157 | Sự đếm; tổng số. | N |
| **3160** | 3163, ?, ?| Đếm, tính. | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 3159 | 5 | Sự hoãn họp (khi chỉ có dưới 40 nghị viên có mặt) (nghị viện Anh) ((cũng) count-out). | Nghi thức hoãn họp của Hạ viện Anh (dưới 40 nghị viên); không có trong OALD/LDOCE. | `count|4` |

Bền qua rebuild: thêm **1** key trên vào `review_flags.json`.

**Kết quả: 5 sense**

| order | gloss | cefr | example |
|---|---|---|---|
| 1 | Bá tước (không phải ở Anh) ((xem) earl). | A2 | The French count lived in a large stone castle overlooking the valley. |
| 2 | Sự đếm; tính toán, tỉnh vào, tổng số. | B1 | The teacher did a quick count of the students before the bus departed. |
| 3 | Điểm trong lời buộc tội. | B1 | The suspect was found guilty on the first count of theft. |
| 4 | Kể cả, gồm cả, tính đến, kể đến. | B1 | There are twelve people coming to dinner if you count the children. |
| 5 | Coi là, coi như, chom là. | B1 | I count myself lucky to have such supportive friends during hard times. |

---

## Nhóm 3 — `deal` (V, A2): 16 → **9 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **3552** | 3553 | Gỗ tùng, gỗ thông; tấm ván gỗ từ loại gỗ này. | N |
| **3555** | 3559, 3565 | Sự chia bài, lượt chia bài; chia bài. | N,V |
| **3557** | 3567 | Cách đối xử; đối xử, đối đãi. | N,V |
| **3560** | 3561 | Ban cho; giáng cho (một đòn). | V |
| **3562** | 3563, 3564 | Giao du, giao dịch, buôn bán (với). | V |

**Xoá hẳn:** : không


**Kết quả: 9 sense**

| order | gloss | cefr | example |
|---|---|---|---|
| 1 | Gỗ tùng, gỗ thông; tấm ván gỗ từ loại gỗ này. | A2 | The carpenter used cheap deal to build the simple bookshelves. |
| 2 | Số lượng. | B1 | Learning a new language takes a great deal of patience and practice. |
| 3 | Sự chia bài, lượt chia bài; chia bài. | B1 | Whose turn is it for the next deal in this card game? |
| 4 | Sự giao dịch, sự thoả thuận mua bán; sự thông đồng ám muội; việc làm bất lương. | B1 | Both companies signed a deal to share the new software. |
| 8 | Giao du, giao dịch, buôn bán (với). | B1 | I prefer not to deal with people who never keep their promises. |
| 5 | Cách đối xử; đối xử, đối đãi. | B1 | Workers are asking for a fair deal and safer working hours. |
| 6 | phân phát, phân phối. | A2 | The manager will deal out the new tasks to each team member this morning. |
| 7 | Ban cho; giáng cho (một đòn). | B1 | Life can deal us unexpected challenges, so we have to stay strong. |
| 9 | Giải quyết; đối phó. | B1 | We need to deal with this customer complaint before the end of the day. |

expected: 
**xóa hẳn** : 
| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| ? | ? | Gỗ tùng, gỗ thông; tấm ván gỗ | Từ gốc cổ (dæl - phần gỗ được xẻ ra thành tấm ván), nay chủ yếu dùng trong ngành mộc/xây dựng ở Anh. | ? |
id, order, flag do tôi khong nhớ nên để trống.

| Nhóm nghĩa lớn |	Các nghĩa thành phần (theo thứ tự gốc) |	Giải thích sự liên kết |	Ví dụ tiêu biểu |
|---|---|---|---|
|1. Thoả thuận, giao dịch & Đối xử (Trọng tâm trong kinh doanh, xã hội) |	4. Sự giao dịch, thoả thuận mua bán (hoặc thông đồng). 5. Cách đối xử, đối đãi. 8. Giao du, giao dịch, buôn bán (với ai).	| Bắt nguồn từ hành động qua lại giữa các bên: thiết lập thoả thuận (4), duy trì mối quan hệ làm ăn (8) và cách hai bên đối xử với nhau trong thoả thuận đó (5).	| Both companies signed a deal to share the new software. (4) Workers are asking for a fair deal. (5)|
| 2. Chia, phân phát & Ban cho (Hành động chuyển giao từ một nguồn) | 	3. Sự chia bài, lượt chia bài; chia bài. 6. Phân phát, phân phối. 7. Ban cho; giáng cho (một đòn/thử thách). |	Đều mang nét nghĩa gốc là "chia phần": chia bài trên bàn (3), phân phát công việc/tài nguyên (6), hoặc mở rộng ẩn dụ thành cuộc đời "chia/ban" cho ta may mắn hay thử thách (7). |	The manager will deal out the new tasks. (6)  Life can deal us unexpected challenges. (7)|
| 3. Giải quyết, xử lý vấn đề |	9. Giải quyết; đối phó (thường đi với with). |	Phát triển từ việc "xử lý các giao dịch/công việc" sang nghĩa xử lý, giải quyết một tình huống, rắc rối hoặc khiếu nại cụ thể. |	We need to deal with this customer complaint. (9) |
| 4. Số lượng |	2. Số lượng (thường dùng a great/good deal of). |• Số lượng (2): Bắt nguồn từ "một phần được chia ra" \(\rightarrow \) một lượng lớn.| 	It takes a great deal of patience. (2)|



---

## Nhóm 4 — `dress` (V, A1): 15 → **9 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **4274** | 4284 | Mặc quần áo, ăn mặc. | V |
| **4276** | 4286 | Sửa lại hàng ngũ cho thẳng hàng; bày biện (mặt hàng). | V |
| **4278** | 4279 | Đẽo gọt (gỗ, đá), mài giũa; hồ (vải), thuộc (da). | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 4273 | 2 | Vỏ ngoài, cái bọc ngoài, vẻ ngoài. | Không phải nghĩa của `dress` trong OALD/LDOCE (noun: áo đầm / quần áo một loại). | `dress|1` |
| 4281 | 10 | Sửa (vườn) tỉa, xén (cây). | `dress` = tỉa, xén cây; không có trong OALD/LDOCE. | `dress|9` |
| 4283 | 12 | Xới, làm (đất); bón phân (ruộng). | `dress` = xới đất, bón phân; không có trong OALD/LDOCE. | `dress|11` |

Bền qua rebuild: thêm **3** key trên vào `review_flags.json`.

**Kết quả: 9 sense**

| order | gloss | cefr | example |
|---|---|---|---|
| 1 | Quần áo. | A1 | The invitation asks guests to wear formal dress to the evening ceremony. |
| 2 | Mặc quần áo, ăn mặc. | A2 | Every morning, I help my little brother dress before we walk to school. |
| 3 | Băng bó, đắp thuốc (người bị thương, vết thương). | A2 | The nurse came into the room to clean and dress the patient's burn. |
| 4 | Sửa lại hàng ngũ cho thẳng hàng; bày biện (mặt hàng). | A2 | The sergeant ordered the soldiers to dress their ranks before the general arrived. |
| 5 | Sắm quần áo (cho một vở kịch). | A2 | The theater hired a famous designer to dress the actors for the historical play. |
| 6 | Đẽo gọt (gỗ, đá), mài giũa; hồ (vải), thuộc (da). | A2 | Skilled masons use heavy chisels to dress rough blocks of stone for the bridge. |
| 7 | Chải, vấn (tóc, đầu); chải (lông ngựa). | A2 | A stylist will wash, cut, and dress your hair before the wedding photos begin. |
| 8 | Sửa soạn, nêm đồ gia vị, nấu (thức ăn). | A2 | I usually dress a green salad with olive oil and fresh lemon juice right before serving. |
| 9 | Mặc lễ phục (dự dạ hội... ). | A2 | Guests are expected to dress for dinner in the main dining hall of the cruise ship. |

---

## Nhóm 5 — `iron` (V, B1): 13 → **6 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **7794** | 7795, 7796 | Sắt; chất sắt (trong máu, thức ăn, thuốc bổ); đồ sắt. | N |
| **7801** | 7802 | Cứng cỏi, sắt đá; nhẫn tâm. | A |
| **7805** | 7806 | Là (quần áo). | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 7799 | 6 | Súng lục. | Lóng `iron` = súng lục; không có trong OALD/LDOCE. | `iron|5` |
| 7803 | 10 | Tra sắt vào; bọc sắt. | `iron` (động từ) = tra/bọc sắt; OALD verb chỉ có 'là quần áo'. | `iron|9` |
| 7804 | 11 | Xiềng xích. | `iron` (động từ) = xiềng xích; không có trong OALD. | `iron|10` |

Bền qua rebuild: thêm **3** key trên vào `review_flags.json`.

**Kết quả: 6 sense**

| order | gloss | cefr | example |
|---|---|---|---|
| 1 | Sắt; chất sắt (trong máu, thức ăn, thuốc bổ); đồ sắt. | B1 | Rich deposits of iron ore were discovered beneath the northern hills. |
| 2 | Bàn là. | B2 | Be careful not to touch the hot iron while it is plugged into the wall. |
| 3 | Xiềng, bàn đạp (ngựa); cái giá (để nắn chân vẹo...). | B2 | In the old prison museum, visitors can see heavy leg irons displayed in glass cases. |
| 4 | Bằng sắt. | B2 | An ornate iron gate stands at the entrance to the botanical garden. |
| 5 | Cứng cỏi, sắt đá; nhẫn tâm. | B2 | She showed an iron will by finishing the marathon despite a painful ankle injury. |
| 6 | Là (quần áo). | B2 | I need to iron my white dress shirt before the job interview tomorrow morning. |

---

## Nhóm 6 — `point` (N, A1): 30 → **14 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **10942** | 10943, 10946 | Mũi nhọn (giùi, kim, ngòi bút...); đầu nhọn, mỏm nhọn; nhánh gạc (hươu nai). | N |
| **10950** | 10951 | Điểm (trong thi đấu, bài kiểm tra). | N |
| **10964** | 10968 | Chỉ, trỏ, nhắm, chĩa (vào). | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 10945 | 4 | Đội mũi nhọn. | `point` = đội mũi nhọn; không có trong OALD/LDOCE. | `point|3` |
| 10947 | 6 | Đăng ten ren bằng kim ((cũng) point lace). | `point lace` (đăng ten ren kim); thuật ngữ chuyên ngành, không có trong OALD/LDOCE. | `point|5` |
| 10948 | 7 | Chân ngựa. | `point` = chân ngựa; không có trong OALD/LDOCE. | `point|6` |
| 10956 | 15 | Sự sâu sắc, sự chua cay, sự cay độc, sự châm chọc. | `point` = sự sâu sắc, chua cay, châm chọc; không có trong OALD/LDOCE. | `point|14` |
| 10958 | 17 | Quăng dây buộc mép buồm. | Thuật ngữ hàng hải: quăng dây buộc mép buồm; không có trong OALD/LDOCE. | `point|16` |
| 10959 | 18 | Ghi. | `point` = ghi; không có trong OALD/LDOCE. | `point|17` |
| 10960 | 19 | Sự đứng sững vểnh mõm làm hiệu chỉ thú săn (chó săn). | Thuật ngữ săn bắn: chó săn đứng sững vểnh mõm; không có trong OALD/LDOCE. | `point|18` |
| 10962 | 21 | Gắn đầu nhọn vào. | `point` = gắn đầu nhọn vào; không có trong OALD/LDOCE. | `point|20` |
| 10963 | 22 | Làm cho sâu sắc, làm cho chua cay, làm cho cay độc. | `point` (động từ) = làm cho sâu sắc, chua cay; không có trong OALD/LDOCE. | `point|21` |
| 10965 | 24 | Chấm (câu... ); đánh dấu chấm (bài thánh ca cho dễ hát). | `point` = chấm câu / đánh dấu chấm; không có trong OALD/LDOCE. | `point|23` |
| 10967 | 26 | Đứng sững vểnh mõm chỉ (thú săn) (chó săn). | Trùng nghĩa săn bắn với 10960; không có trong OALD/LDOCE. | `point|25` |
| 10971 | 30 | Đứng sững vểnh mõm chỉ chú săn (chó săn). | Trùng nghĩa săn bắn với 10960; không có trong OALD/LDOCE. | `point|29` |

Bền qua rebuild: thêm **12** key trên vào `review_flags.json`.

**Kết quả: 14 sense**

| order | gloss | cefr | example |
|---|---|---|---|
| 1 | Mũi nhọn (giùi, kim, ngòi bút...); đầu nhọn, mỏm nhọn; nhánh gạc (hươu nai). | A1 | Be careful with the sharp point of that sewing needle. |
| 2 | Mũi đất. | A2 | The old lighthouse stands on a rocky point overlooking the sea. |
| 3 | Chấm, dấu chấm, điểm. | A2 | Remember to place a decimal point between the whole number and the fraction. |
| 4 | Điểm (trong thi đấu, bài kiểm tra). | A2 | She lost one point on the spelling test for forgetting a capital letter. |
| 5 | Điểm, vấn đề, mặt. | A2 | You made a very good point about saving water during the meeting. |
| 6 | Điểm, địa điểm, chỗ, hướng, phương. | A2 | The old train station serves as the starting point for most city tours. |
| 7 | Lúc. | A2 | At this point in the movie, the hero finally discovers the truth. |
| 8 | Nét nổi bật, điểm trọng tâm, điểm cốt yếu, điểm lý thú (câu chuyện, câu nói đùa... ). | A2 | I did not laugh because I completely missed the point of the joke. |
| 9 | Poang (đơn vị đo cỡ chữ bằng 0, 0138 insơ). | A2 | Please set the body text to twelve point so the brochure is easy to read. |
| 10 | Vót nhọn (bút chì... ). | A2 | Artists often point their charcoal pencils with a small knife for fine sketching. |
| 11 | Chỉ, trỏ, nhắm, chĩa (vào). | A2 | It is considered rude to point your finger directly at strangers. |
| 12 | Trét vữa (kẽ gạch, đá xây). | A2 | The mason will point the gaps between the old bricks with fresh mortar. |
| 13 | Hướng về. | A2 | The wooden signpost arrows point straight toward the mountain trail. |
| 14 | Hướng sự chú ý vào, lưu ý vào; chỉ ra, chỉ cho thấy, vạch ra. | A2 | Let me point out one small mistake in the travel schedule. |

---

## Nhóm 7 — `propose` (V, B2): 7 → **4 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **11573** | 11576 | Đề nghị, đề xuất, đưa ra; tiến cử, đề cử. | V |
| **11574** | 11578 | Có ý định, dự định, lấy làm mục đích. | V |
| **11577** | 11579 | Cầu hôn. | V |

**Xoá hẳn:** không.

**Kết quả: 4 sense**

| order | gloss | cefr | example |
|---|---|---|---|
| 1 | Đề nghị, đề xuất, đưa ra; tiến cử, đề cử. | B2 | The committee plans to propose several changes to the safety rules next week. |
| 2 | Có ý định, dự định, lấy làm mục đích. | C1 | In his essay, the thinker seeks to propose truth as the highest goal of inquiry. |
| 3 | Đề nghị nâng cốc chúc, đề nghị uống mừng. | C1 | The best man stood up to propose a toast to the bride and groom. |
| 4 | Cầu hôn. | C1 | He bought a diamond ring because he wanted to propose marriage to his girlfriend. |

---

## Nhóm 8 — `stamp` (V, A2): 14 → **9 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **14629** | 14630 | Con dấu; dấu. | N |
| **14635** | 14641 | Giậm chân. | V |
| **14639** | 14640 | Chứng tỏ, tỏ rõ; in sâu (vào trí nhớ). | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 14634 | 7 | Chày nghiền quặng. | `stamp` = chày nghiền quặng; không có trong OALD/LDOCE. | `stamp|6` |
| 14638 | 11 | Nghiền (quặng). | `stamp` (động từ) = nghiền quặng; không có trong OALD/LDOCE. | `stamp|10` |

Bền qua rebuild: thêm **2** key trên vào `review_flags.json`.

**Kết quả: 9 sense**

| order | gloss | cefr | example |
|---|---|---|---|
| 1 | Tem. | A2 | Don't forget to stick a postage stamp on the envelope before mailing the letter. |
| 2 | Con dấu; dấu. | B1 | The clerk pressed an official rubber stamp onto the approved invoice. |
| 3 | Dấu hiệu đặc trưng, dấu hiệu. | B1 | Her paintings bear the unmistakable stamp of her lively personality. |
| 4 | Hạng, loại. | B1 | Leaders of that honest stamp are rare in modern politics. |
| 5 | Sự giậm chân. | B1 | With an angry stamp of her foot, the little girl refused to leave the toy store. |
| 6 | Giậm chân. | B1 | He started to stamp his foot in frustration when the train was delayed again. |
| 7 | Đóng dấu lên, in dấu lên (kim loại, giấy... ). | B1 | Please stamp the date of arrival on every box in the warehouse. |
| 8 | Dán tem vào. | B1 | Make sure you address and stamp the parcel before dropping it at the post office. |
| 9 | Chứng tỏ, tỏ rõ; in sâu (vào trí nhớ). | B1 | His calm response during the crisis helped stamp him as a true leader. |

---

## Nhóm 9 — `poll` (V, C1): 19 → **5 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **21667** | 21668 | Thu được, thu phiếu bầu (của). | V |
| **21669** | 21670 | Bỏ phiếu. | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 21664 | 3 | Sự kiếm số cử tri. | `poll` = sự kiếm số cử tri; không có trong OALD/LDOCE (OALD: opinion poll, bầu cử, số phiếu). | `poll|2` |
| 21666 | 5 | ; (đùa cợt) cái đầu. | `poll` = cái đầu (đùa cợt); không có trong OALD/LDOCE. | `poll|4` |
| 21671 | 10 | Con vẹt. | `poll` = con vẹt; nghĩa cổ, không có trong OALD/LDOCE. | `poll|9` |
| 21672 | 11 | (từ lóng) những học sinh đỗ thường (ở đại học Căm-brít). | Lóng Cambridge: học sinh đỗ thường; không có trong OALD/LDOCE. | `poll|10` |
| 21673 | 12 | Đỗ thường. | `poll` = đỗ thường (Cambridge); không có trong OALD/LDOCE. | `poll|11` |
| 21674 | 13 | Thú không sừng, bò không sừng. | `poll` = thú không sừng; nghĩa nông nghiệp cổ, không có trong OALD/LDOCE. | `poll|12` |
| 21675 | 14 | Cắt ngọn, xén ngọn (cây). | `poll` (động từ) = cắt/xén ngọn cây; nghĩa cổ, không có trong OALD/LDOCE. | `poll|13` |
| 21676 | 15 | Động tính từ quá khứ) cưa sừng (trâu bò... ). | `poll` (động từ) = cưa sừng trâu bò; nghĩa cổ, không có trong OALD/LDOCE. | `poll|14` |
| 21677 | 16 | Xén (giấy). | `poll` (động từ) = xén giấy; nghĩa cổ, không có trong OALD/LDOCE. | `poll|15` |
| 21678 | 17 | Hớt tóc của (ai); cắt lông của (con vật). | `poll` (động từ) = hớt tóc, cắt lông; nghĩa cổ, không có trong OALD/LDOCE. | `poll|16` |
| 21679 | 18 | Bị cắt ngọn, bị xén ngọn. | Tính từ `polled` = bị cắt ngọn; nghĩa cổ, không có trong OALD/LDOCE. | `poll|17` |
| 21680 | 19 | Bị cưa sừng, không sừng. | Tính từ `polled` = bị cưa sừng; nghĩa cổ, không có trong OALD/LDOCE. | `poll|18` |

Bền qua rebuild: thêm **12** key trên vào `review_flags.json`.

**Kết quả: 5 sense**

| order | gloss | cefr | example |
|---|---|---|---|
| 1 | Sự bầu cử; nơi bầu cử. | C1 | The poll opens at seven in the morning. |
| 2 | Số phiếu bầu, số người bỏ phiếu. | C1 | The poll was small because of the rain. |
| 3 | Cuộc thăm dò ý kiến (của nhân dân về vấn đề gì). | C1 | A recent poll showed the party far ahead. |
| 4 | Thu được, thu phiếu bầu (của). | C1 | Officers polled the whole district by noon. |
| 5 | Bỏ phiếu. | C1 | Every member polled a vote at the meeting. |

---

## Nhóm 10 — `double` (V, A2): 26 → **8 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **4110** | 4122, 4124, 4131, 4132 | Gập đôi, gập lại; bị gập đôi. | A,V |
| **4112** | 4114, 4121 | Gấp đôi, gấp hai (về lượng). | A,D,N |
| **4117** | 4127 | Người đóng thay thế; đóng thay thế (cảnh nguy hiểm). | N,V |
| **4123** | 4126, 4130 | Làm gấp đôi, tăng gấp đôi, nhân gấp đôi. | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 4113 | 5 | Kép (hoa). | `double` = kép (hoa); thuật ngữ làm vườn, không có trong OALD/LDOCE. | `double|4` |
| 4118 | 10 | Bóng ma, hồn (người chết hiện hình). | `double` = bóng ma, hồn; không có trong OALD/LDOCE. | `double|9` |
| 4119 | 11 | Sự chạy ngoặt thình lình (thú bị săn đuổi); khúc ngoặt đột ngột (của dòng sông). | `double` = sự chạy ngoặt thình lình (thú săn); không có trong OALD/LDOCE. | `double|10` |
| 4120 | 12 | (thể dục, thể thao) bước chạy đều. | `double` = bước chạy đều; không có trong OALD/LDOCE. | `double|11` |
| 4125 | 17 | Xếp (một hành khách... ) vào cùng phòng với một người khác. | `double up` = xếp chung phòng; OALD không tách sense này. | `double|16` |
| 4128 | 20 | Nắm chặt (nắm tay). | `double` = nắm chặt nắm tay; không có trong OALD/LDOCE. | `double|19` |
| 4129 | 21 | Đi quanh (mũi biển). | `double` = đi quanh mũi biển (hàng hải); không có trong OALD/LDOCE. | `double|20` |
| 4133 | 25 | Rẽ ngoặt thình lình, chạy ngoằn ngoèo (trong khi chạy trốn... ). | `double` = rẽ ngoặt, chạy ngoằn ngoèo (săn); không có trong OALD/LDOCE. | `double|24` |
| 4134 | 26 | ; (thể dục, thể thao) đi bước rào, chạy bước chạy đều. | `double` = đi bước rào (thể thao); không có trong OALD/LDOCE. | `double|25` |

Bền qua rebuild: thêm **9** key trên vào `review_flags.json`.

**Kết quả: 8 sense**

| order | gloss | cefr | example |
|---|---|---|---|
| 1 | Đôi, hai, kép. | A2 | We booked a double room at the hotel for two nights. |
| 2 | Gập đôi, gập lại; bị gập đôi. | B1 | Use a double sheet of foil so the fish does not tear through. |
| 3 | Nước đôi, hai mặt, hai nghĩa; giả dối, không thành thật, lá mặt, lá trái. | B1 | His compliment had a double meaning that made everyone uncomfortable. |
| 4 | Gấp đôi, gấp hai (về lượng). | B1 | Workers receive double pay when they work on public holidays. |
| 5 | bản giống hệt, bản sao lục, cái giống hệt (cái khác); người giống hệt (người khác). | B1 | Everyone says that my cousin is the exact double of my grandfather. |
| 6 | Trận đánh đôi (bóng bàn, quần vợt). | B1 | She prefers playing doubles rather than singles in table tennis. |
| 7 | Người đóng thay thế; đóng thay thế (cảnh nguy hiểm). | B1 | A trained stunt double jumped off the bridge instead of the lead actor. |
| 8 | Làm gấp đôi, tăng gấp đôi, nhân gấp đôi. | B1 | We plan to double our production output by adding a second shift. |

---

# 3. review_flags.json cần thêm

Hiện tại **591** flag. `chip|14` đã có sẵn; thêm **42** key dưới đây → **633**:

```
`count|4`, `dress|1`, `dress|9`, `dress|11`, `iron|5`, `iron|9`, `iron|10`, `point|3`
`point|5`, `point|6`, `point|14`, `point|16`, `point|17`, `point|18`, `point|20`, `point|21`
`point|23`, `point|25`, `point|29`, `stamp|6`, `stamp|10`, `poll|2`, `poll|4`, `poll|9`
`poll|10`, `poll|11`, `poll|12`, `poll|13`, `poll|14`, `poll|15`, `poll|16`, `poll|17`
`poll|18`, `double|4`, `double|9`, `double|10`, `double|11`, `double|16`, `double|19`, `double|20`
`double|24`, `double|25`
```

Key = index 0-based trong `batch_output` = `sense_order − 1`; B6 đánh lại order không đổi key. Importer bỏ qua sense bị flag; sense đã gộp thì phải gộp bằng SQL (`combines_task.md` §5) vì flag không xoá được sense đã có example.

# 4. Ảnh hưởng sau khi làm

| Mục | Trước | Sau | Δ |
|---|---|---|---|
| words | 4,966 | **4,966** | 0 |
| senses | 24,057 | **23,960** | -97 |
| examples | 42,818 | **42,581** | -237 |
| sense có ≥2 example | 18,001 | **17,932** | -69 |
| sense có đúng 1 example | 6,056 | **6,126** | +70 |
| sense_contexts | 37,963 | **37,843** | -120 |
| sense_relations | 78,266 | **77,953** | -313 |
| entry_ref có sense_id | 4,973 | **4,973** | 0 |
| sense_aliases | 1,917 | **1,912** | -5 |
| sense thiếu example | 0 | **0** | 0 |

Quy tắc 1 example/sense mới áp cho 10 từ này (76 sense). Áp cho cả 24k sense là thay đổi tầm rebuild — chưa làm.

# 5. Trạng thái

- `vocabulary.sqlite`: **chưa đụng** (hash như trên).
- `batch_input/`, `batch_output/`: chưa sửa (sense `vi mạch` của chip sẽ thêm khi thực thi).
- `review_flags.json`: vẫn 591 flag; 42 key ở §3 **chưa ghi**.
- Chờ bạn `chốt` trước khi chạy SQL/import.
