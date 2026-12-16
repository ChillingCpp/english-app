# -*- coding: utf-8 -*-
"""Gán CEFR cho từng sense (bảng `senses.cefr`).

CEFR ở bảng `words` là sai (một từ nhiều nghĩa khác mức). CEFR đúng phải theo
*nghĩa*, xét 2 tiêu chí:

1. Mức phổ thông của nghĩa: sense nào là entry chính thức của Oxford
   (`entry_ref.sense_id`) thì lấy đúng CEFR của entry đó.
2. Modern English: sense phụ (không phải entry Oxford) chỉ được hưởng CEFR của
   từ nếu gloss không mang dấu hiệu cổ / ít dùng / lóng / văn học. Có dấu hiệu
   (hoặc từ không có CEFR) thì coi là C2.

Chạy SAU `import_to_db.py` và `build_entry_ref.py` (cần `entry_ref`), TRƯỚC
`build_sense_aliases.py`. Idempotent: chỉ UPDATE, không tạo bản ghi.

Usage: build_sense_cefr.py [--dry-run]
"""
import io
import json
import os
import re
import sqlite3
import sys
from pathlib import Path

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

DB = Path(os.environ.get('VOCAB_DB', 'dataset/vocabulary.sqlite'))
CEFR_MAP = Path('cefr_map.json')
DRY_RUN = '--dry-run' in sys.argv

# Gloss mang dấu hiệu không còn là modern English phổ thông -> C2.
STALE_MARKERS = re.compile(
    r'cổ|xưa|ít dùng|hiếm dùng|không dùng nữa|lỗi thời|từ cũ|nghĩa cũ'
    r'|từ lóng|thông tục|lóng'
    r'|văn học|thơ ca|thi ca',
    re.IGNORECASE,
)

LEVELS = ('A1', 'A2', 'B1', 'B2', 'C1', 'C2')

con = sqlite3.connect(DB)
cur = con.cursor()

# entry_ref: sense_id -> CEFR của entry Oxford chính thức
canonical = {}
for sense_id, cefr in cur.execute(
        "SELECT sense_id, cefr FROM entry_ref "
        "WHERE sense_id IS NOT NULL AND status = 'ready' AND cefr IS NOT NULL"):
    if cefr in LEVELS:
        canonical[sense_id] = cefr

cefr_map = json.loads(CEFR_MAP.read_text(encoding='utf-8'))

rows = cur.execute("""
    SELECT s.id, s.meaning_vi, s.sense_order, w.word
    FROM senses s JOIN words w ON w.id = s.word_id
""").fetchall()

updates = []
stats = {'canonical': 0, 'word_level': 0, 'escalated': 0, 'stale_c2': 0, 'unknown_c2': 0}
for sense_id, meaning_vi, sense_order, word in rows:
    level = canonical.get(sense_id)
    if level:
        stats['canonical'] += 1
    elif STALE_MARKERS.search(meaning_vi or ''):
        level = 'C2'
        stats['stale_c2'] += 1
    else:
        word_level = cefr_map.get(word) or cefr_map.get(word.lower())
        if word_level in LEVELS:
            # Secondary senses are rarer than the word's core meaning, so they
            # sit one step higher on the scale. C2 is reserved for senses
            # flagged as no longer modern English, so escalation stops at C1.
            step = 0 if (sense_order or 1) <= 1 else 1
            idx = LEVELS.index(word_level) + step
            level = LEVELS[min(idx, LEVELS.index('C1'))]
            if level == word_level:
                stats['word_level'] += 1
            else:
                stats['escalated'] += 1
        else:
            level = 'C2'
            stats['unknown_c2'] += 1
    updates.append((level, sense_id))

if DRY_RUN:
    print('dry-run, would update', len(updates), 'senses')
else:
    cur.executemany('UPDATE senses SET cefr = ? WHERE id = ?', updates)
    con.commit()

print('senses:', len(rows))
for key, value in stats.items():
    print(f'  {key}: {value}')
print()
for level in LEVELS:
    n = cur.execute('SELECT COUNT(*) FROM senses WHERE cefr = ?', (level,)).fetchone()[0]
    print(f'  {level}: {n}')
print()
print('per word: distinct CEFR across its senses')
mixed = cur.execute("""
    SELECT COUNT(*) FROM (
        SELECT word_id FROM senses
        WHERE cefr IS NOT NULL
        GROUP BY word_id HAVING COUNT(DISTINCT cefr) > 1)
""").fetchone()[0]
print('  words with mixed levels:', mixed)
con.close()
print('done ->', DB)
