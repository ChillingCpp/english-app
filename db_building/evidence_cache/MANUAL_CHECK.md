# MANUAL_CHECK — từ cần user tự tra thủ công

> **Khi nào ghi vào đây:** chỉ khi **cả 3 nguồn** Cambridge, OALD, EVP đều **HTTP request fail** (không fetch được — khác với "fetch được nhưng không có sense/nhãn").
> Khi đó: **không xoá** sense theo Tầng D (vắng mặt chưa được chứng minh), sense để `cefr = NULL` + flag, và ghi từ đó vào file này + `MANUAL_CHECK.json`.
>
> **Trạng thái hiện tại:** chưa chạy crawl (Pha 1) ⇒ `items` rỗng. File này được tạo sẵn với schema; các mục sẽ được thêm dần trong Pha 1.

## Cột

| Word | Batch | Sense id | Order | POS | Gloss | CEFR auto | Lỗi nguồn (CAM / OALD / EVP) | cefr_user (user điền) |
|---|---|---|---|---|---|---|---|---|

_Chưa có từ nào._
