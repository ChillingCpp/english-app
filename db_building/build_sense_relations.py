# -*- coding: utf-8 -*-
"""Build `sense_relations` from `dictionary.db`.`word_relations`.

`dictionary.db` có bảng `word_relations(word_id, related_word, relation_type)` với
4 loại: `s` đồng nghĩa, `a` trái nghĩa, `d` từ phái sinh, `r` liên quan
(xem `dataset/sql_query_example.ts` -> RELATION_LABELS).

Khác `sense_aliases`: bảng đó chỉ chứa synonym đã kiểm (dùng để CHẤM ĐIỂM câu trả
lời). `sense_relations` là dữ liệu TRA CỨU để hiển thị trong màn chi tiết từ, nên
mọi hàng đều `verified = 0` và KHÔNG được đưa vào bộ đáp án chấp nhận.

Quan hệ trong `dictionary.db` là ở mức TỪ, không phải mức NGHĨA, nên gắn cho mọi
sense của từ đó. Lọc bỏ rác: chính nó, chuỗi rỗng, chứa chữ số, quá dài.

Chạy SAU `import_to_db.py` (cần `words`/`senses`), TRƯỚC hoặc SAU
`build_sense_aliases.py` đều được (khác bảng). Idempotent.

Usage: build_sense_relations.py [--dry-run]
"""
import io
import os
import re
import sqlite3
import sys
from pathlib import Path

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

VOCAB = Path(os.environ.get('VOCAB_DB', 'dataset/vocabulary.sqlite'))
DICT = Path(os.environ.get('VOCAB_DICT_DB', 'dataset/dictionary.db'))
DRY_RUN = '--dry-run' in sys.argv

RELATION_TYPES = ('s', 'a', 'd', 'r')
MAX_PER_SENSE = 20

JUNK = re.compile(r'[0-9]')

vocab = sqlite3.connect(VOCAB)
cur = vocab.cursor()

word_senses = {}
for word_id, word in cur.execute('SELECT id, word FROM words'):
    word_senses.setdefault(word.lower(), []).append(word_id)

if not DICT.exists():
    print('SKIP: dictionary.db missing (gitignored, must exist locally) ->', DICT)
    raise SystemExit(1)

source = sqlite3.connect(DICT)
rows = source.execute("""
    SELECT lower(w.word), wr.relation_type, wr.related_word
    FROM word_relations wr JOIN words w ON w.id = wr.word_id
    WHERE w.lang_code = 'en'
""").fetchall()

# headword -> {type: [related...]}
by_word = {}
for headword, rtype, related in rows:
    if rtype not in RELATION_TYPES:
        continue
    if headword not in word_senses:
        continue
    rel = (related or '').strip().strip('.,;')
    if not rel or JUNK.search(rel) or len(rel) > 60:
        continue
    if rel.lower() == headword:
        continue
    bucket = by_word.setdefault(headword, {}).setdefault(rtype, [])
    if rel.lower() not in {r.lower() for r in bucket}:
        bucket.append(rel)

inserts = []
stats = {t: 0 for t in RELATION_TYPES}
for headword, types in by_word.items():
    for word_id in word_senses[headword]:
        sense_ids = [r[0] for r in cur.execute(
            'SELECT id FROM senses WHERE word_id = ?', (word_id,))]
        for rtype, related_list in types.items():
            for rel in related_list[:MAX_PER_SENSE]:
                stats[rtype] += 1
                for sense_id in sense_ids:
                    inserts.append((sense_id, rel, rtype))

if DRY_RUN:
    print('dry-run, would insert', len(inserts), 'sense_relations')
else:
    cur.execute('DELETE FROM sense_relations')
    cur.executemany("""
        INSERT OR IGNORE INTO sense_relations (sense_id, related_word, relation_type, verified)
        VALUES (?, ?, ?, 0)
    """, inserts)
    vocab.commit()

print('source relations (en):', len(rows))
print('headwords matched:', len(by_word))
print('relation rows (word-level):', sum(stats.values()), stats)
print('sense_relations rows:', len(inserts))
print()
if not DRY_RUN:
    for rtype, n in cur.execute(
            'SELECT relation_type, COUNT(*) FROM sense_relations GROUP BY 1 ORDER BY 1'):
        print(f'  {rtype}: {n}')
    covered = cur.execute(
        'SELECT COUNT(DISTINCT sense_id) FROM sense_relations').fetchone()[0]
    total = cur.execute('SELECT COUNT(*) FROM senses').fetchone()[0]
    print(f'  senses covered: {covered}/{total}')
vocab.close()
source.close()
print('done ->', VOCAB)
