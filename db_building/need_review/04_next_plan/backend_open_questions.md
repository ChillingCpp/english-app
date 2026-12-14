# Backend — câu hỏi cần bạn chốt trước khi viết code

Trích §10 của `docs/backend-design.md` (bản đầy đủ nằm ở `backend_design.md` trong cùng folder).

> **Cập nhật 2026-12-13** — câu trả lời đã ghi trong `decisions_needed.md`:
> 4 mức rating (`again/hard/good/easy`); mỗi lần review 1 thẻ, có progress bar + số đếm/hoàn thành;
> Android 10 (`minSdk 29`); không cần mặc định cứng cho daily new-item (queue cap vẫn cấu hình được).
> **Q5 đã chốt:** `db_metadata` + các index đã có trong schema; **chưa cần tăng `dictionary_version`
> khi chưa có app** — chỉ tăng từ lần ship app đầu tiên. Còn cần chốt: `targetSdk` / Kotlin /
> Compose / Room versions.

## 10. Open questions for the user (before/while coding)

1. Daily new-item default cap (Spec §18 example suggests ~15/day) — **không cần mặc định cứng**;
   queue cap vẫn cấu hình được.
2. Flashcard rating granularity — **4 mức** (`again/hard/good/easy`).
3. Review UX & Progress metrics — **mỗi lần 1 thẻ**, có progress bar, số đếm/hoàn thành.
4. Kotlin/Compose minimum SDK & target devices — **Android 10 (`minSdk 29`)**; còn `targetSdk` và
   version pinning của Kotlin/Compose/Room.
5. ~~Pipeline follow-up timing for `db_metadata` + the 3 indexes~~ — **đã chốt:** metadata + index
   có sẵn; pre-release không bump `dictionary_version`; từ app đầu tiên ship thì mọi thay đổi nội
   dung phải bump, không trộn bản cũ/mới.

## Tham khảo app mechanics

Đã đối chiếu <https://parroto.app/> và <https://parroto.app/vocabulary> — xem §11 trong
`backend_design.md` để biết phần nào lấy (deck/topic, SRS, streak/progress, weak-word review) và
phần nào ngoài scope offline (dictation, shadowing, community speaking, IELTS/TOEIC, games).
