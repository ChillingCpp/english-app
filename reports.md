# REPORTS — 10 từ mẫu (kết quả chốt, chưa ghi DB)

`combines_task.md` · DB `vocabulary.sqlite` SHA256 `24D7BB323EC8EBDE3B3CF3C2F357F00C98A81E422F4F1715933EA7EA2129C90D` (23,166,976 B). **Chưa chạy SQL nào trên DB.**

| Quyết định | Giá trị |
|---|---|
| Gloss đích | viết lại sạch nhất, bỏ ngoặc/lỗi cắt chữ |
| CEFR | tính lại theo `CEFR_prediction.md`: OALD/Cambridge **per-sense**, lệch ⇒ mức cao hơn; **đậm** = đổi so với DB |
| Không có chứng cứ CEFR per-sense | `NULL` + flag, **không** kế thừa mức của từ; **tách khỏi danh sách chốt** → §2.11 |
| Alias trùng sau gộp | dedupe giữ 1 (chỉ `iron`: `press` ×2 → 1) |
| Example | **đúng 1 câu / sense** (câu đầu theo `id` của anchor) |
| Nguồn đối chứng | OALD + Cambridge (+ EVP); **WordNet đã bị loại** (2026-12-18) — không dùng cho gloss / sự tồn tại / CEFR |
| Xoá hẳn (Tầng D) | nhánh 1: sense cổ/ít dùng mà nguồn gán **C2** cho chính sense đó; nhánh 2: sense quá cổ/kì lạ mà **OALD + Cambridge không có** → xoá, không gộp |
| R1 (`sense_merges.json`) | chưa duyệt, chưa làm |

---

# 1. Tổng hợp

| Nhóm | Từ | Batch | pos, CEFR | Trước | Sau | Chốt CEFR | Gộp | Xoá |
|---|---|---|---|---|---|---|---|---|
| 1 | `chip` | 6 | N,V, A2 | 23 | **5** | **5** | 18 | 1 |
| 2 | `count` | 9 | V, A2 | 10 | **5** | **5** | 3 | 2 |
| 3 | `deal` | 9 | V, A2 | 16 | **5** | **4** | 11 | 0 |
| 4 | `dress` | 11 | V, A1 | 15 | **9** | **3** | 3 | 3 |
| 5 | `iron` | 19 | V, B1 | 13 | **6** | **2** | 4 | 3 |
| 6 | `point` | 27 | N, A1 | 30 | **14** | **10** | 4 | 12 |
| 7 | `propose` | 28 | V, B2 | 7 | **4** | **3** | 3 | 0 |
| 8 | `stamp` | 34 | V, A2 | 14 | **8** | **2** | 2 | 4 |
| 9 | `poll` | 58 | V, C1 | 19 | **5** | **2** | 2 | 12 |
| 10 | `double` | 11 | V, A2 | 26 | **8** | **7** | 9 | 9 |
| | **Tổng** | | | **173** | **69** | **43** | **59** | **46** |

**69** sense sống sau gộp/xoá = **43** sense chốt CEFR + **26** sense chưa chốt CEFR (danh sách riêng §2.11).
---

# 2. Chi tiết từng nhóm

## Nhóm 1 — `chip` (N,V, A2): 23 → **5 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **2364** | 2365, 2366, 2371, 2372, 2373, 2374, 2375, 2376, 2379, 2380, 2381 | Mảnh vỡ, vết sứt mẻ; vỏ bào, mạt giũa; nan đan rổ; (động từ) làm sứt mẻ, đẽo đục, đập vỡ ra từng mảnh; tróc từng mảng (sơn). | N,V |
| **2367** | 2368, 2377 | Lát mỏng, khoanh mỏng (trái cây, khoai tây); (thông tục Anh) khoai tây chiên; xắt lát mỏng. | N,V |
| **2369** | 2370, 2382, 2383, 2384 | Tiền xu, tiền lẻ; đĩa/thẻ đánh bạc; (chip in) góp tiền, góp vốn, chen vào nói. | N,V |
| **2385** | 2386 | Miếng khoèo, ngáng chân (trong đấu vật); khoèo, ngáng chân (đối thủ). | N,V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 2378 | 15 | Chế giễu, chế nhạo. | `chip` = chế giễu — **OALD + Cambridge không có** (CAM: FRIED FOOD, PIECE, COMPUTER PART, PLASTIC COIN, SPORT, BREAK, KICK/HIT) ⇒ Tầng D nhánh 2. | `chip|14` |

Flag **đã có sẵn** trong `review_flags.json`: `chip|14`.

**Kết quả chốt CEFR: 5 sense**

| order | gloss | cefr | example |
|---|---|---|---|
| 1 | Vi mạch, mạch tích hợp (trong máy tính, điện thoại). | A2 | The new phone has a faster chip that handles games without slowing down. |
| 2 | Mảnh vỡ, vết sứt mẻ; vỏ bào, mạt giũa; nan đan rổ; (động từ) làm sứt mẻ, đẽo đục, đập vỡ ra từng mảnh; tróc từng mảng (sơn). | A2 | Sweep up every wooden chip and pile of sawdust on the workshop floor after using the lathe. |
| 3 | Lát mỏng, khoanh mỏng (trái cây, khoai tây); (thông tục Anh) khoai tây chiên; xắt lát mỏng. | B1 | Each dried banana chip is baked without extra sugar for a light afternoon snack. |
| 4 | Tiền xu, tiền lẻ; đĩa/thẻ đánh bạc; (chip in) góp tiền, góp vốn, chen vào nói. | B1 | After selling his small business, he was finally in the chips and could afford a new house. |
| 5 | Miếng khoèo, ngáng chân (trong đấu vật); khoèo, ngáng chân (đối thủ). | B1 | The wrestler won the match in seconds using a sudden leg chip that sent his opponent onto the mat. |

chip là quyết định riêng đã chốt trước đó: 23 → 5 sense, trộn N/V, thêm sense `vi mạch` ở order 1.

---

## Nhóm 2 — `count` (V, A2): 10 → **5 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **3156** | 3157 | Sự đếm; tổng số đếm được. | N |
| **3160** | 3163 | Đếm, tính (bắt đầu từ, lên tới số nào). | V |
| **3161** | 3164 | Kể cả, tính đến (ai/cái gì); có giá trị, được coi trọng. | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 3158 | 4 | Điểm trong lời buộc tội. | OALD `count_2` #4 (crime) = **C2** ⇒ Tầng D nhánh 1 (Cambridge `count noun (CRIME)` attest nhưng không nhãn). | `count|3` |
| 3159 | 5 | Sự hoãn họp (khi chỉ có dưới 40 nghị viên có mặt) (nghị viện Anh) ((cũng) count-out). | Nghi thức hoãn họp của Hạ viện Anh (dưới 40 nghị viên); **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `count|4` |

Bền qua rebuild: thêm **2** key trên vào `review_flags.json`.

**Kết quả chốt CEFR: 5 sense**

| order | gloss | cefr | example |
|---|---|---|---|
| 1 | Bá tước (tước vị quý tộc châu Âu; tiếng Anh: earl). | A2 | The French count lived in a large stone castle overlooking the valley. |
| 2 | Sự đếm; tổng số đếm được. | B1 | The teacher did a quick count of the students before the bus departed. |
| 3 | Đếm, tính (bắt đầu từ, lên tới số nào). | A2 | Our little son can already count from one to twenty in English. |
| 4 | Kể cả, tính đến (ai/cái gì); có giá trị, được coi trọng. | B1 | There are twelve people coming to dinner if you count the children. |
| 5 | Coi là, coi như (ai/cái gì là...). | B1 | I count myself lucky to have such supportive friends during hard times. |

---

## Nhóm 3 — `deal` (V, A2): 16 → **5 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **3556** | 3557, 3562, 3563, 3564, 3567 | Giao dịch, quan hệ làm ăn với ai; cách đối xử, ăn ở với ai. | N,V |
| **3558** | 3555, 3559, 3560, 3561, 3565 | Chia, phân phát (bài, phần); giáng cho (một cú đòn); (danh) lượt chia bài. | V,N |
| **3566** | — | Giải quyết, đối phó (deal with: xử lý vấn đề, quan hệ với ai). | V |
| **3554** | — | Số lượng lớn (a great/good deal of). | N |
| **3552** | 3553 | Gỗ tùng, gỗ thông (fir/pine); tấm ván gỗ tùng/thông. | N |

**Xoá hẳn:** không.

**Kết quả chốt CEFR: 4 sense** (1 sense còn lại chưa chốt, tách sang §2.11)

| order | gloss | cefr | example |
|---|---|---|---|
| 2 | Số lượng lớn (a great/good deal of). | B1 | Learning a new language takes a great deal of patience and practice. |
| 3 | Giao dịch, quan hệ làm ăn với ai; cách đối xử, ăn ở với ai. | B1 | Both companies signed a deal to share the new software. |
| 4 | Chia, phân phát (bài, phần); giáng cho (một cú đòn); (danh) lượt chia bài. | A2 | The manager will deal out the new tasks to each team member this morning. |
| 5 | Giải quyết, đối phó (deal with: xử lý vấn đề, quan hệ với ai). | B1 | We need to deal with this customer complaint before the end of the day. |

Order thiếu trong bảng trên = sense chưa chốt CEFR: 1 (xem §2.11).

deal gộp trộn N/V cho 2 nhóm lớn đầu (ngoại lệ kiểu `chip`): hành động chia/ban và quan hệ giao dịch dùng chung N và V.

---

## Nhóm 4 — `dress` (V, A1): 15 → **9 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **4274** | 4284 | Mặc (quần áo), ăn mặc. | V |
| **4276** | 4286 | Sửa hàng ngũ cho thẳng hàng; bày biện, trưng bày (mặt hàng). | V |
| **4278** | 4279 | Đẽo gọt, mài nhẵn (gỗ, đá); hồ (vải), thuộc (da). | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 4273 | 2 | Vỏ ngoài, cái bọc ngoài, vẻ ngoài. | vỏ ngoài, vẻ ngoài — **OALD + Cambridge không có** (CAM dress: PUT ON CLOTHES A2, PREPARE FOOD, TREAT INJURY, SHOP WINDOW) ⇒ Tầng D nhánh 2. | `dress|1` |
| 4281 | 10 | Sửa (vườn) tỉa, xén (cây). | tỉa, xén cây — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `dress|9` |
| 4283 | 12 | Xới, làm (đất); bón phân (ruộng). | xới đất, bón phân — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `dress|11` |

Bền qua rebuild: thêm **3** key trên vào `review_flags.json`.

**Kết quả chốt CEFR: 3 sense** (6 sense còn lại chưa chốt, tách sang §2.11)

| order | gloss | cefr | example |
|---|---|---|---|
| 1 | Quần áo, trang phục (dành cho dịp, phong cách nào đó). | A1 | The invitation asks guests to wear formal dress to the evening ceremony. |
| 2 | Mặc (quần áo), ăn mặc. | A2 | Every morning, I help my little brother dress before we walk to school. |
| 3 | Băng bó, đắp thuốc (vết thương). | **C1** | The nurse came into the room to clean and dress the patient's burn. |

Order thiếu trong bảng trên = sense chưa chốt CEFR: 4, 5, 6, 7, 8, 9 (xem §2.11).

---

## Nhóm 5 — `iron` (V, B1): 13 → **6 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **7794** | 7795, 7796 | Sắt (kim loại); chất sắt trong máu, thức ăn; đồ dùng bằng sắt. | N |
| **7801** | 7802 | Sắt đá, cứng cỏi; nhẫn tâm (lòng dạ). | A |
| **7805** | 7806 | Là (quần áo) bằng bàn là. | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 7799 | 6 | Súng lục. | lóng `iron` = súng lục — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `iron|5` |
| 7803 | 10 | Tra sắt vào; bọc sắt. | tra/bọc sắt (v) — Cambridge chỉ có `iron verb (USE DEVICE)`; **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `iron|9` |
| 7804 | 11 | Xiềng xích. | xiềng xích (v) — Cambridge chỉ có `iron noun (CHAINS)`; **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `iron|10` |

Bền qua rebuild: thêm **3** key trên vào `review_flags.json`.

**Kết quả chốt CEFR: 2 sense** (4 sense còn lại chưa chốt, tách sang §2.11)

| order | gloss | cefr | example |
|---|---|---|---|
| 1 | Sắt (kim loại); chất sắt trong máu, thức ăn; đồ dùng bằng sắt. | B1 | Rich deposits of iron ore were discovered beneath the northern hills. |
| 2 | Bàn là (dụng cụ là quần áo). | **B1** | Be careful not to touch the hot iron while it is plugged into the wall. |

Order thiếu trong bảng trên = sense chưa chốt CEFR: 3, 4, 5, 6 (xem §2.11).

---

## Nhóm 6 — `point` (N, A1): 30 → **14 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **10942** | 10943, 10946 | Mũi nhọn (kim, giùi, ngòi bút); mỏm nhọn; nhánh gạc (hươu nai). | N |
| **10950** | 10951 | Điểm (số trong thi cử, thi đấu). | N |
| **10964** | 10968 | Chỉ, trỏ; chĩa, nhắm (vào). | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 10945 | 4 | Đội mũi nhọn. | đội mũi nhọn — **OALD + Cambridge không có** (CAM point verb: SHOW A2, WALLS) ⇒ Tầng D nhánh 2. | `point|3` |
| 10947 | 6 | Đăng ten ren bằng kim ((cũng) point lace). | point lace — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `point|5` |
| 10948 | 7 | Chân ngựa. | chân ngựa — **OALD + Cambridge không có** (CAM `point noun (FEET)` = ballet toes, khác) ⇒ Tầng D nhánh 2. | `point|6` |
| 10956 | 15 | Sự sâu sắc, sự chua cay, sự cay độc, sự châm chọc. | sự sâu sắc/chua cay — **OALD + Cambridge không có** (CAM CHARACTERISTIC B2 = 'đặc điểm', khác) ⇒ Tầng D nhánh 2. | `point|14` |
| 10958 | 17 | Quăng dây buộc mép buồm. | quăng dây buồm (hàng hải) — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `point|16` |
| 10959 | 18 | Ghi. | ghi (nhạc) — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `point|17` |
| 10960 | 19 | Sự đứng sững vểnh mõm làm hiệu chỉ thú săn (chó săn). | chó săn đứng sững vểnh mõm — **OALD + Cambridge không có** (CAM SPORTS POSITION = ice hockey) ⇒ Tầng D nhánh 2. | `point|18` |
| 10962 | 21 | Gắn đầu nhọn vào. | gắn đầu nhọn vào — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `point|20` |
| 10963 | 22 | Làm cho sâu sắc, làm cho chua cay, làm cho cay độc. | làm cho sâu sắc/chua cay (v) — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `point|21` |
| 10965 | 24 | Chấm (câu... ); đánh dấu chấm (bài thánh ca cho dễ hát). | chấm câu thánh ca — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `point|23` |
| 10967 | 26 | Đứng sững vểnh mõm chỉ (thú săn) (chó săn). | trùng nghĩa săn bắn với 10960; **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `point|25` |
| 10971 | 30 | Đứng sững vểnh mõm chỉ chú săn (chó săn). | trùng nghĩa săn bắn với 10960; **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `point|29` |

Bền qua rebuild: thêm **12** key trên vào `review_flags.json`.

**Kết quả chốt CEFR: 10 sense** (4 sense còn lại chưa chốt, tách sang §2.11)

| order | gloss | cefr | example |
|---|---|---|---|
| 1 | Mũi nhọn (kim, giùi, ngòi bút); mỏm nhọn; nhánh gạc (hươu nai). | **B2** | Be careful with the sharp point of that sewing needle. |
| 3 | Chấm, dấu chấm (dấu câu, dấu thập phân). | **B1** | Remember to place a decimal point between the whole number and the fraction. |
| 4 | Điểm (số trong thi cử, thi đấu). | A2 | She lost one point on the spelling test for forgetting a capital letter. |
| 5 | Điểm, vấn đề, khía cạnh (lập luận, nhận xét). | **B1** | You made a very good point about saving water during the meeting. |
| 6 | Điểm, địa điểm, chỗ (trên bản đồ, hành trình). | **B2** | The old train station serves as the starting point for most city tours. |
| 7 | Lúc, thời điểm (at this point: vào lúc này). | **B2** | At this point in the movie, the hero finally discovers the truth. |
| 8 | Nét chính, ý chính (câu chuyện, câu nói đùa). | **B1** | I did not laugh because I completely missed the point of the joke. |
| 11 | Chỉ, trỏ; chĩa, nhắm (vào). | **B1** | It is considered rude to point your finger directly at strangers. |
| 13 | Hướng về, chỉ về (phía nào). | **B1** | The wooden signpost arrows point straight toward the mountain trail. |
| 14 | Chỉ ra, lưu ý (point out: chỉ cho thấy, vạch ra). | **B2** | Let me point out one small mistake in the travel schedule. |

Order thiếu trong bảng trên = sense chưa chốt CEFR: 2, 9, 10, 12 (xem §2.11).

---

## Nhóm 7 — `propose` (V, B2): 7 → **4 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **11573** | 11576 | Đề nghị, đề xuất (kế hoạch, ý kiến); đề cử (ai). | V |
| **11574** | 11578 | Dự định, đặt ra làm mục đích. | V |
| **11577** | 11579 | Cầu hôn. | V |

**Xoá hẳn:** không.

**Kết quả chốt CEFR: 3 sense** (1 sense còn lại chưa chốt, tách sang §2.11)

| order | gloss | cefr | example |
|---|---|---|---|
| 1 | Đề nghị, đề xuất (kế hoạch, ý kiến); đề cử (ai). | B2 | The committee plans to propose several changes to the safety rules next week. |
| 2 | Dự định, đặt ra làm mục đích. | **B2** | In his essay, the thinker seeks to propose truth as the highest goal of inquiry. |
| 4 | Cầu hôn. | **B2** | He bought a diamond ring because he wanted to propose marriage to his girlfriend. |

Order thiếu trong bảng trên = sense chưa chốt CEFR: 3 (xem §2.11).

---

## Nhóm 8 — `stamp` (V, A2): 14 → **8 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **14629** | 14630 | Con dấu; dấu triện, dấu chứng nhận chất lượng. | N |
| **14639** | 14640 | Chứng tỏ, tỏ rõ (tính chất); in sâu (vào trí nhớ). | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 14634 | 7 | Chày nghiền quặng. | chày nghiền quặng — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `stamp|6` |
| 14638 | 11 | Nghiền (quặng). | nghiền quặng (v) — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `stamp|10` |
| 14635 | 8 | Giậm (chân). | giậm chân — Cambridge `stamp verb (MOVE FOOT)` = **C2** ⇒ Tầng D nhánh 1. | `stamp|7` |
| 14641 | 14 | Giậm chân. | giậm chân, trùng 14635; đi theo anchor xoá C2 (nhánh 1). | `stamp|13` |

Bền qua rebuild: thêm **4** key trên vào `review_flags.json`.

**Kết quả chốt CEFR: 2 sense** (6 sense còn lại chưa chốt, tách sang §2.11)

| order | gloss | cefr | example |
|---|---|---|---|
| 1 | Con tem (dán lên thư, bưu phẩm). | A2 | Don't forget to stick a postage stamp on the envelope before mailing the letter. |
| 6 | Đóng dấu, in dấu lên (giấy, kim loại). | **B2** | Please stamp the date of arrival on every box in the warehouse. |

Order thiếu trong bảng trên = sense chưa chốt CEFR: 2, 3, 4, 5, 7, 8 (xem §2.11).

---

## Nhóm 9 — `poll` (V, C1): 19 → **5 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **21667** | 21668 | Thu phiếu bầu của (ai); đạt được (số phiếu). | V |
| **21669** | 21670 | Bỏ phiếu (bầu, biểu quyết). | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 21664 | 3 | Sự kiếm số cử tri. | sự kiếm số cử tri — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `poll|2` |
| 21666 | 5 | ; (đùa cợt) cái đầu. | cái đầu (đùa) — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `poll|4` |
| 21671 | 10 | Con vẹt. | con vẹt — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `poll|9` |
| 21672 | 11 | (từ lóng) những học sinh đỗ thường (ở đại học Căm-brít). | lóng ĐH Cambridge (đỗ không honours) — **OALD + Cambridge Dictionary không có** ⇒ Tầng D nhánh 2. | `poll|10` |
| 21673 | 12 | Đỗ thường. | đỗ thường (ĐH Cambridge) — **OALD + Cambridge Dictionary không có** ⇒ Tầng D nhánh 2. | `poll|11` |
| 21674 | 13 | Thú không sừng, bò không sừng. | thú không sừng — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `poll|12` |
| 21675 | 14 | Cắt ngọn, xén ngọn (cây). | cắt ngọn, xén ngọn cây — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `poll|13` |
| 21676 | 15 | Động tính từ quá khứ) cưa sừng (trâu bò... ). | cưa sừng trâu bò — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `poll|14` |
| 21677 | 16 | Xén (giấy). | xén giấy — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `poll|15` |
| 21678 | 17 | Hớt tóc của (ai); cắt lông của (con vật). | hớt tóc, cắt lông — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `poll|16` |
| 21679 | 18 | Bị cắt ngọn, bị xén ngọn. | polled = bị cắt ngọn — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `poll|17` |
| 21680 | 19 | Bị cưa sừng, không sừng. | polled = bị cưa sừng — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `poll|18` |

Bền qua rebuild: thêm **12** key trên vào `review_flags.json`.

**Kết quả chốt CEFR: 2 sense** (3 sense còn lại chưa chốt, tách sang §2.11)

| order | gloss | cefr | example |
|---|---|---|---|
| 1 | Sự bầu cử; nơi bỏ phiếu (polling station). | C1 | The poll opens at seven in the morning. |
| 3 | Cuộc thăm dò ý kiến (của dân chúng). | C1 | A recent poll showed the party far ahead. |

Order thiếu trong bảng trên = sense chưa chốt CEFR: 2, 4, 5 (xem §2.11).

---

## Nhóm 10 — `double` (V, A2): 26 → **8 sense**

**Gộp**

| Anchor | Gộp từ (id) | Gloss đích | pos |
|---|---|---|---|
| **4110** | 4122, 4124, 4131, 4132 | Gập đôi; gập người, còng lưng lại (vì đau, vì cười). | A,V |
| **4112** | 4114, 4121 | Gấp đôi (về số lượng, mức độ); (danh) cái gấp đôi, lượng gấp đôi. | A,D,N |
| **4117** | 4127 | Diễn viên đóng thế (thay đóng cảnh nguy hiểm); đóng thế. | N,V |
| **4123** | 4126, 4130 | Làm gấp đôi, tăng gấp đôi. | V |

**Xoá hẳn**

| id | order | gloss | lý do | flag |
|---|---|---|---|---|
| 4113 | 5 | Kép (hoa). | kép (hoa) — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `double|4` |
| 4118 | 10 | Bóng ma, hồn (người chết hiện hình). | bóng ma, hồn hiện hình — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `double|9` |
| 4119 | 11 | Sự chạy ngoặt thình lình (thú bị săn đuổi); khúc ngoặt đột ngột (của dòng sông). | chạy ngoặt (thú săn/dòng sông) — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `double|10` |
| 4120 | 12 | (thể dục, thể thao) bước chạy đều. | bước chạy đều — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `double|11` |
| 4125 | 17 | Xếp (một hành khách... ) vào cùng phòng với một người khác. | double up xếp chung phòng — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `double|16` |
| 4128 | 20 | Nắm chặt (nắm tay). | nắm chặt (nắm tay) — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `double|19` |
| 4129 | 21 | Đi quanh (mũi biển). | đi quanh mũi biển (hàng hải) — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `double|20` |
| 4133 | 25 | Rẽ ngoặt thình lình, chạy ngoằn ngoèo (trong khi chạy trốn... ). | rẽ ngoặt, chạy ngoằn ngoèo — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `double|24` |
| 4134 | 26 | ; (thể dục, thể thao) đi bước rào, chạy bước chạy đều. | đi bước rào/chạy đều (thể thao) — **OALD + Cambridge không có** ⇒ Tầng D nhánh 2. | `double|25` |

Bền qua rebuild: thêm **9** key trên vào `review_flags.json`.

**Kết quả chốt CEFR: 7 sense** (1 sense còn lại chưa chốt, tách sang §2.11)

| order | gloss | cefr | example |
|---|---|---|---|
| 1 | Đôi, kép, hai (phòng đôi, phần kép). | A2 | We booked a double room at the hotel for two nights. |
| 2 | Gập đôi; gập người, còng lưng lại (vì đau, vì cười). | **A2** | Use a double sheet of foil so the fish does not tear through. |
| 3 | Hai mặt, hai nghĩa; gian trá, không thành thật. | **A2** | His compliment had a double meaning that made everyone uncomfortable. |
| 4 | Gấp đôi (về số lượng, mức độ); (danh) cái gấp đôi, lượng gấp đôi. | **A2** | Workers receive double pay when they work on public holidays. |
| 6 | Trận đánh đôi (bóng bàn, quần vợt: doubles). | **C1** | She prefers playing doubles rather than singles in table tennis. |
| 7 | Diễn viên đóng thế (thay đóng cảnh nguy hiểm); đóng thế. | **B2** | A trained stunt double jumped off the bridge instead of the lead actor. |
| 8 | Làm gấp đôi, tăng gấp đôi. | **B2** | We plan to double our production output by adding a second shift. |

Order thiếu trong bảng trên = sense chưa chốt CEFR: 5 (xem §2.11).

---

## 2.11 — Sense chưa chốt CEFR (`cefr = NULL`): 26 sense

Các sense dưới đây **vẫn được giữ** (thuộc diện gộp/xoá đã duyệt) nhưng **không có chứng cứ CEFR per-sense** ở OALD lẫn Cambridge, nên `cefr = NULL` + flag — không kế thừa mức của từ. Vì vậy chúng **không nằm trong danh sách chốt** ở các bảng trên.

| Từ | order (mới) | id | gloss | example | flag | nguồn đã tra |
|---|---|---|---|---|---|---|
| `deal` | 1 | 3552 | Gỗ tùng, gỗ thông (fir/pine); tấm ván gỗ tùng/thông. | The carpenter used cheap deal to build the simple bookshelves. | `deal|0` | OALD `deal_2` #4 (wood) không nhãn; Cambridge `deal noun (WOOD)` không nhãn |
| `dress` | 4 | 4276 | Sửa hàng ngũ cho thẳng hàng; bày biện, trưng bày (mặt hàng). | The sergeant ordered the soldiers to dress their ranks before the general arrived. | `dress|4` | OALD `dress_2` (dress ranks) không nhãn; Cambridge không tách military |
| `dress` | 5 | 4277 | Sắm quần áo, phục trang (cho ai, cho vở kịch). | The theater hired a famous designer to dress the actors for the historical play. | `dress|5` | OALD `dress_2` (dress a play) không nhãn; Cambridge không tách theatre |
| `dress` | 6 | 4278 | Đẽo gọt, mài nhẵn (gỗ, đá); hồ (vải), thuộc (da). | Skilled masons use heavy chisels to dress rough blocks of stone for the bridge. | `dress|6` | OALD `dress_2` (dress stone/leather) không nhãn; Cambridge TREAT INJURY = vết thương, khác |
| `dress` | 7 | 4280 | Chải, vấn (tóc); chải lông (ngựa, vật nuôi). | A stylist will wash, cut, and dress your hair before the wedding photos begin. | `dress|8` | OALD `dress_2` (dress hair) không nhãn; Cambridge không tách hair |
| `dress` | 8 | 4282 | Sửa soạn, nêm nếm gia vị (món ăn, xà lách). | I usually dress a green salad with olive oil and fresh lemon juice right before serving. | `dress|10` | OALD `dress_2` (dress salad/food) không nhãn; Cambridge PREPARE FOOD / ADD LIQUID TO SALAD không nhãn |
| `dress` | 9 | 4285 | Ăn mặc phù hợp với dịp, hoàn cảnh nào đó. | Guests are expected to dress for dinner in the main dining hall of the cruise ship. | `dress|13` | OALD `dress_2` (dress for dinner) không nhãn; Cambridge PUT ON CLOTHES A2 = sense cơ bản |
| `iron` | 3 | 7798 | Xiềng, cùm sắt (cho ngựa, tù nhân); cái giá nắn chân vẹo. | In the old prison museum, visitors can see heavy leg irons displayed in glass cases. | `iron|4` | OALD `iron_1` (irons = xiềng, bàn đạp ngựa) không nhãn; Cambridge `iron noun (CHAINS)` không nhãn |
| `iron` | 4 | 7800 | Bằng sắt, làm bằng sắt. | An ornate iron gate stands at the entrance to the botanical garden. | `iron|6` | OALD `iron_3` (adj) không nhãn; Cambridge `iron adjective (MADE OF METAL)` không nhãn |
| `iron` | 5 | 7801 | Sắt đá, cứng cỏi; nhẫn tâm (lòng dạ). | She showed an iron will by finishing the marathon despite a painful ankle injury. | `iron|7` | OALD `iron_3` (adj, iron will) không nhãn; Cambridge không tách |
| `iron` | 6 | 7805 | Là (quần áo) bằng bàn là. | I need to iron my white dress shirt before the job interview tomorrow morning. | `iron|11` | OALD `iron_2` (v) không nhãn; Cambridge `iron verb (USE DEVICE)` không nhãn |
| `point` | 2 | 10944 | Mũi đất, mỏm đất nhô ra (ra biển, ra sông). | The old lighthouse stands on a rocky point overlooking the sea. | `point|2` | OALD `point_1` #13 không nhãn; Cambridge `point noun (PIECE OF LAND)` không nhãn |
| `point` | 9 | 10957 | Point: đơn vị đo cỡ chữ (bằng 0,0138 inch). | Please set the body text to twelve point so the brochure is easy to read. | `point|15` | OALD `point_1` (cỡ chữ) không nhãn; Cambridge UNIT B1 = sense điểm/marks, khác |
| `point` | 10 | 10961 | Vót nhọn (bút chì, dụng cụ). | Artists often point their charcoal pencils with a small knife for fine sketching. | `point|19` | OALD `point_2` (vót nhọn) không nhãn; Cambridge không tách |
| `point` | 12 | 10966 | Trét vữa, hồ vào kẽ (gạch, đá). | The mason will point the gaps between the old bricks with fresh mortar. | `point|24` | OALD `point_2` (trét vữa) không nhãn; Cambridge `point verb (WALLS)` không nhãn |
| `propose` | 3 | 11575 | Đề nghị nâng cốc chúc mừng (propose a toast). | The best man stood up to propose a toast to the bride and groom. | `propose|2` | OALD `propose_1` (toast) không nhãn; Cambridge sub-entry `propose a toast` không nhãn |
| `stamp` | 2 | 14629 | Con dấu; dấu triện, dấu chứng nhận chất lượng. | The clerk pressed an official rubber stamp onto the approved invoice. | `stamp|1` | OALD `stamp_1` #2 không nhãn; Cambridge `stamp noun (MARK)` không nhãn |
| `stamp` | 3 | 14631 | Dấu hiệu đặc trưng (chất riêng thể hiện rõ). | Her paintings bear the unmistakable stamp of her lively personality. | `stamp|3` | OALD `stamp_1` không nhãn; Cambridge `stamp noun (QUALITY)` không nhãn |
| `stamp` | 4 | 14632 | Hạng, loại, kiểu (người/vật loại đó). | Leaders of that honest stamp are rare in modern politics. | `stamp|4` | OALD `stamp_1` #1 (hạng loại) không nhãn; Cambridge không tách |
| `stamp` | 5 | 14633 | Sự giậm chân (mạnh, thể hiện cảm xúc). | With an angry stamp of her foot, the little girl refused to leave the toy store. | `stamp|5` | OALD `stamp_1`/`stamp_2` (sự giậm chân) không nhãn; Cambridge `stamp noun (FOOT)` không nhãn |
| `stamp` | 7 | 14637 | Dán tem vào (thư, bưu phẩm). | Make sure you address and stamp the parcel before dropping it at the post office. | `stamp|9` | OALD `stamp_2` #4 (dán tem) không nhãn; Cambridge không tách |
| `stamp` | 8 | 14639 | Chứng tỏ, tỏ rõ (tính chất); in sâu (vào trí nhớ). | His calm response during the crisis helped stamp him as a true leader. | `stamp|11` | OALD `stamp_2` #6 không nhãn; Cambridge `stamp verb (SHOW QUALITY)` không nhãn |
| `poll` | 2 | 21663 | Số phiếu bầu thu được; số người bỏ phiếu. | The poll was small because of the rain. | `poll|1` | OALD `poll_1` #3 không nhãn; Cambridge `poll noun (OPINION)` không nhãn |
| `poll` | 4 | 21667 | Thu phiếu bầu của (ai); đạt được (số phiếu). | Officers polled the whole district by noon. | `poll|5` | OALD `poll_2` (thu phiếu) không nhãn; Cambridge `poll verb (RECEIVE VOTES)` không nhãn |
| `poll` | 5 | 21669 | Bỏ phiếu (bầu, biểu quyết). | Every member polled a vote at the meeting. | `poll|7` | OALD `poll_2` (bỏ phiếu) không nhãn; Cambridge `poll verb (ELECTION)` không nhãn |
| `double` | 5 | 4115 | Người/vật giống hệt (người/vật khác); bản sao y. | Everyone says that my cousin is the exact double of my grandfather. | `double|6` | OALD `double_2` (bản sao/người giống hệt) không nhãn; Cambridge `double noun (PERSON)` không nhãn |

Tổng: **26** sense (deal 1, dress 6, iron 4, point 4, propose 1, stamp 6, poll 3, double 1).

---

# 3. review_flags.json cần thêm

Hiện tại **591** flag. Thêm **71** key dưới đây → **662**, chia 2 nhóm riêng: **45** key xoá hẳn + **26** key CEFR `NULL`.

**A. Xoá hẳn (45 key)**

```
`count|3`, `count|4`, `dress|1`, `dress|9`, `dress|11`, `iron|5`, `iron|9`, `iron|10`
`point|3`, `point|5`, `point|6`, `point|14`, `point|16`, `point|17`, `point|18`, `point|20`
`point|21`, `point|23`, `point|25`, `point|29`, `stamp|6`, `stamp|10`, `stamp|7`, `stamp|13`
`poll|2`, `poll|4`, `poll|9`, `poll|10`, `poll|11`, `poll|12`, `poll|13`, `poll|14`
`poll|15`, `poll|16`, `poll|17`, `poll|18`, `double|4`, `double|9`, `double|10`, `double|11`
`double|16`, `double|19`, `double|20`, `double|24`, `double|25`
```

**B. CEFR `NULL` (26 key — danh sách sense ở §2.11)**

```
`deal|0`, `dress|4`, `dress|5`, `dress|6`, `dress|8`, `dress|10`, `dress|13`, `iron|4`
`iron|6`, `iron|7`, `iron|11`, `point|2`, `point|15`, `point|19`, `point|24`, `propose|2`
`stamp|1`, `stamp|3`, `stamp|4`, `stamp|5`, `stamp|9`, `stamp|11`, `poll|1`, `poll|5`
`poll|7`, `double|6`
```

Key = index 0-based trong `batch_output` = `sense_order − 1`; B6 đánh lại order không đổi key. Importer bỏ qua sense bị flag; sense đã gộp thì phải gộp bằng SQL (`combines_task.md` §5) vì flag không xoá được sense đã có example.

# 4. Ảnh hưởng sau khi làm

| Mục | Trước | Sau | Δ |
|---|---|---|---|
| words | 4,966 | **4,966** | 0 |
| senses | 24,057 | **23,953** | -104 |
| examples | 42,818 | **42,574** | -244 |
| sense có ≥2 example | 18,001 | **17,939** | -62 |
| sense có đúng 1 example | 6,056 | **6,119** | +63 |
| sense_contexts | 37,963 | **37,929** | -34 |
| sense_relations | 78,266 | **78,146** | -120 |
| entry_ref có sense_id | 4,973 | **4,973** | 0 |
| sense_aliases | 1,917 | **1,914** | -3 |
| sense có cefr NULL | 0 | **26** | +26 |
| sense thiếu example | 0 | **0** | 0 |

Quy tắc 1 example/sense mới áp cho 10 từ này (69 sense). Áp cho cả 24k sense là thay đổi tầm rebuild — chưa làm.

CEFR per-sense (`CEFR_prediction.md`: OALD + Cambridge **per-sense**, lệch ⇒ mức cao hơn; **không** kế thừa mức của từ): **20** ô đổi so với DB (đậm ở §2). **1** sense đạt **C2** (stamp giậm chân, Cambridge MOVE FOOT) ⇒ luật xoá-C2 xoá thêm **1** sense (14635, kéo theo member 14641). **26** sense không có chứng cứ per-sense ở bất kỳ nguồn nào ⇒ `cefr = NULL` + flag, **tách khỏi danh sách chốt** (§2.11; key ở §3-B), không lấy mức của từ nữa. `cefr_map.json` viết lại theo sense: **28** key `word|order` (0 key C2).

# 5. Trạng thái

- `vocabulary.sqlite`: **chưa đụng** (hash như trên).
- `batch_input/`, `batch_output/`: chưa sửa (sense `vi mạch` của chip sẽ thêm khi thực thi).
- `review_flags.json`: vẫn 591 flag; 71 key ở §3 **chưa ghi**.
- Chờ bạn `chốt` trước khi chạy SQL/import.
