# Kiểm chứng trích xuất từ 2 PDF Oxford

## Nguồn

| File | Nội dung | Số trang | Số mục |
|---|---|---|---|
| `dictionary/3000A1-B2.pdf` | The Oxford 3000 (A1–B2) | 11 | 3.000 |
| `dictionary/2000_moreB2-C1.pdf` | The Oxford 5000 – 2.000 từ bổ sung (B2–C1) | 8 | 2.000 |
| | **Tổng** | 19 | **5.000** |

Công cụ: `pypdf` (đọc text từng trang). Header/footer và các dòng tiêu đề bị loại; dòng bị ngắt được ghép lại; mỗi entry kết thúc bằng một CEFR level (A1–C1).

## Kết quả

| Chỉ số | Giá trị |
|---|---|
| Entry đọc được | **3.000 + 2.000 = 5.000** (0 dòng lỗi) |
| Dòng trong `words_from_2_pdfs.txt` | **5.001** |
| Headword unique (so khớp nguyên văn) | **4.983** |
| Spelling unique (bỏ số thứ tự/ngoặc) | **4.953** |
| Nhóm từ trùng được giữ | **47** (xem `duplicates_kept.csv`) |
| Từ gặp ở cả 2 PDF | **22** |

**Vì sao 5.001 dòng:** mục `a, an indefinite article A1` chứa 2 từ, được tách thành `a` và `an` để mỗi từ một dòng.

## Đối chiếu với dữ liệu pipeline

Tập spelling chuẩn hoá từ PDF **trùng khít** `words_data.json`:

- PDF: 4.953 spelling
- `words_data.json`: 4.953 spelling
- Thiếu: **0** · Thừa: **0**

Nghĩa là không có từ nào trong 2 PDF bị bỏ sót (và không có từ nào trong pipeline không đến từ PDF).

## Vì sao 5.000 entry → 4.966 word record

`words_data.json` / DB lưu 4.966 record, không phải 5.000, vì:

| Điều chỉnh | Số lượng |
|---|---|
| Headword trùng y nguyên giữa 2 PDF (arm, blow, fine, …) → gộp 1 record | −18 |
| Cặp phân biệt bằng ngoặc (`bank (money)` / `bank (river)`) → gộp 1 record | −17 |
| Tách `a, an` thành 2 record | +1 |
| **5.000 − 18 − 17 + 1** | **= 4.966** |

Ngược lại: 4.953 spelling + 13 cặp được giữ riêng (`can1/2`, `close1/2`, `content1/2`, `IT/it`, `lie1/2`, `live1/2`, `March/march`, `May/may`, `minute1/2`, `ring1/2`, `tear1/2`, `used1/2`, `wind1/2`) = **4.966 record**.

## Từ trùng được giữ nguyên (bằng chứng)

- Trong cùng một PDF: `live1` / `live2`, `bank (money)` / `bank (river)`, `rock (stone)` / `rock (music)`, `last1 (final)` / `last1 (taking time)`, `can1` / `can2`, …
- Giữa 2 PDF: 22 từ có nghĩa/POS/level khác nhau bị tách sang 2 danh sách, ví dụ:
  - `arm n. A1` (3000) + `arm v. C1` (2000)
  - `minute1 n. A1` (3000) + `minute2 adj. C1` (2000)
  - `rock (stone)/(music) A2` (3000) + `rock v. C1` (2000)
  - `March n. A1` (3000) + `march n., v. C1` (2000)

Chi tiết đầy đủ: `duplicates_kept.csv` (47 nhóm) và `pdf_entries_5000.csv` (từng entry gốc).

## Phần KHÔNG lossless: CEFR theo từng nghĩa

`cefr_map.json` / DB lưu **một** CEFR cho mỗi word record, trong khi PDF ghi level theo từng POS/nghĩa:

- **309 entry** có ≥2 CEFR level ngay trên cùng một dòng (ví dụ `account n. B1, v. B2`).
- **330 từ** có level trong PDF không còn xuất hiện trong `cefr_map` — thường chỉ giữ level thấp nhất. Ví dụ:
  - `account` PDF {B1, B2} → lưu **B1**
  - `arm` PDF {A1, C1} → lưu **A1**
  - `bank` PDF {A1, B1} → lưu **A1**
  - `back` PDF {A1, A2, B2} → lưu **A1**

Danh sách đầy đủ: `cefr_collapse_report.csv` (330 dòng, kèm entry gốc).

Ngoài ra POS do PDF gán cho entry **không** được lưu vào DB; `words_data.pos` lấy từ `dictionary.db` nên có thể rộng hơn PDF. Toàn bộ POS/level gốc vẫn còn trong `pdf_entries_5000.csv` nếu cần khôi phục.

## Kết luận

- **Danh sách từ: lossless** — đủ 5.000/5.000 entry, không thiếu từ nào.
- **Metadata theo nghĩa: không lossless** — CEFR bị gộp còn 1 level/từ ở 330 từ; POS gốc của PDF không vào DB.

## Tái lập

```powershell
py need_review/01_word_extraction/extract_from_pdfs.py
```

Script đọc lại 2 PDF và ghi danh sách từ; in ra số entry từng file và các chỉ số trên.
