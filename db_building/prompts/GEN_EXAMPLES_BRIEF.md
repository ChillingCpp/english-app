# Brief — viết example cho một chunk (agent)

Bạn nhận **một chunk** sense đã được chia sẵn. Nhiệm vụ: viết example sentences tự nhiên
cho từng sense, ghi ra **một file JSON**. Không viết prose, không giải thích.

Luật đầy đủ: `prompts/EXAMPLE_RULES.md`. Brief này là quy trình + schema để chạy đúng.

## 1. Đọc

- Input: `gen_input/batch_NN/chunk_XX.json` — mỗi item:
  `{key, word, pos, meaning_vi, labels, examples_needed}`
- `key` = `"<word>|<sense_index>"`. Đây là khóa duy nhất — **join theo key, không theo
  `meaning_vi`** (nhiều sense trùng text, chỉ khác pos).
- Số example cần: `examples_needed` (1–3). Chất lượng > số lượng; thà 1 câu đúng còn
  hơn 3 câu na ná nhau.

## 2. Viết

Ghi file: `gen_parts/batch_NN/chunk_XX.json` (**đúng tên, đúng thư mục**).

```json
{
 "batch": 67,
 "chunk": 1,
 "items": [
  {"key": "abandon|0",
   "examples": [
    {"sentence": "They had to abandon the car when the road flooded.",
     "blank_sentence": "They had to ____ the car when the road flooded.",
     "answer": "abandon",
     "accepted_answers": ["leave"]}
   ]}
 ]
}
```

- Đủ **mọi** item của chunk, đúng thứ tự, không thêm item lạ, không bỏ sót.
- `answer` = đúng dạng của target word **như nó xuất hiện trong câu** (chia thì/số nhiều
  thì giữ dạng đó — `accounted`, `academics`).
- `blank_sentence` = câu gốc, thay **mọi** chỗ xuất hiện của `answer` bằng `____`.
  Đơn giản nhất: mỗi câu chỉ dùng target word **một lần**.
- `accepted_answers`: mặc định `[]`. Chỉ thêm synonym **thay thế được ngay trong câu đó**
  và không đổi nghĩa. Không chắc thì để rỗng. Không bao giờ chứa lại `answer`.

## 3. Chất lượng câu

1. Thể hiện đúng nghĩa của `meaning_vi` — người học đoán được nghĩa từ ngữ cảnh.
2. Đúng từ loại `pos`; câu ≥ 4 từ; ngữ pháp chuẩn; tiếng Anh tự nhiên, đời thường
   (A1–B2), không văn hoa giả tạo.
3. Đa dạng theo `labels`: mỗi label một tình huống khác nhau nếu có thể.
4. Trong một chunk: không lặp cùng khung câu, không dùng lại một câu cho 2 item.
5. Không dùng từ meta: "This word means...", "In this sentence...".
6. Không câu rỗng nghĩa kiểu `Please remember X.`, `X is important.`,
   `Regular exercise helps X good health.`, `X is useful at home.` — validator chặn.
7. Không bịa sự kiện/số liệu cụ thể không chắc; không lộ đáp án trong `blank_sentence`.

## 4. Sense không thể viết câu tự nhiên

Nếu nghĩa tiếng Việt là cổ/thành ngữ không còn dùng tự nhiên trong tiếng Anh hiện đại
(ví dụ `warming` = trận đòn), hoặc trùng khái niệm với sense khác cùng từ đến mức không
viết được câu phân biệt được, **đừng bịa câu**. Thay `examples` bằng:

```json
{"key": "warming|1",
 "review": "archaic 'warming' = a beating; no natural modern usage"}
```

- Chỉ dùng khi thật sự bất khả thi — mỗi chunk nên có 0–2 item như vậy, không lạm dụng.
- `review` ghi lý do cụ thể; sense sẽ được ghi vào `review_flags.json` và từ đó bị
  `needs_review` trong DB để người kiểm duyệt quyết định.
- Sense bị flag vẫn phải có item trong file; không được bỏ key.

## 5. Tự kiểm tra (bắt buộc)

```powershell
py merge_gen_examples.py --part gen_parts/batch_NN/chunk_XX.json
```

Phải in `errors=0`. Nếu có lỗi, sửa file rồi chạy lại. Lỗi thường gặp:

| Thông báo | Cách sửa |
|---|---|
| `answer not found as whole word in sentence` | `answer` phải khớp nguyên từ trong câu (không thêm hậu tố khác) |
| `blank_sentence has multiple blanks` / `answer leaked` | câu dùng target word 2 lần → viết lại câu chỉ 1 lần |
| `replacing ____ with answer does not restore sentence` | blank phải thay đúng chỗ, giữ nguyên phần còn lại |
| `sentence shorter than 4 words` | viết câu đủ ngữ cảnh |
| `banned template sentence` | viết câu thật, có tình huống cụ thể |
| `accepted_answer duplicates primary answer` | bỏ phần tử đó |
| `duplicate key` / `missing` | mỗi key xuất hiện đúng 1 lần, đủ mọi key của chunk |

## 6. Xong

Chỉ cần báo: file đã ghi, `errors=0`, số item và số example. Không cần dán lại JSON.
Việc ghép batch + audit toàn cục do `merge_gen_examples.py --batches NN` và
`validate_batches.py --batches NN` đảm nhiệm.
