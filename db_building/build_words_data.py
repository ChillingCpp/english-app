# -*- coding: utf-8 -*-
"""Gộp tmp + sus.json + add_meaning.json -> words_data.json.

- Loại meaning bị đánh dấu sai (sus.json)
- Bổ sung nghĩa thủ công cho từ không có nghĩa dùng được (add_meaning.json)
Python chỉ xử lý dữ liệu; việc đọc/đánh nghĩa đã do assistant review thủ công.
"""
import json
import re
import sys
import io
from pathlib import Path

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

TMP = Path('tmp')
SUS = Path('sus.json')
ADD = Path('add_meaning.json')
OUT = Path('words_data.json')

# --- parse tmp ---
words = []
current = None
meaning_re = re.compile(r'^\s+(\d+)\.\s+\[([^\]]*)\]\s+(.*)$')

for raw in TMP.read_text(encoding='utf-8').splitlines():
    line = raw.rstrip('\r')
    if line.startswith('=== ') and line.endswith(' ==='):
        current = {
            'word': line[4:-4].strip(),
            'root_form': None,
            'lang': None,
            'pos': '',
            'pronunciation': None,
            'found': True,
            'meanings': [],
        }
        words.append(current)
        continue
    if current is None:
        continue
    if line.startswith('(root: '):
        current['root_form'] = line[7:-1]
    elif line.startswith('(lang: '):
        current['lang'] = line[7:-1]
    elif line.startswith('POS: '):
        current['pos'] = line[5:].strip()
    elif line.startswith('Pronunciation: '):
        current['pronunciation'] = line[14:].strip()
    elif line.startswith('NOT FOUND'):
        current['found'] = False
    elif line.startswith('Meanings ('):
        pass
    else:
        m = meaning_re.match(line)
        if m:
            body = m.group(3)
            ex = None
            if ' | Ex: ' in body:
                body, ex = body.split(' | Ex: ', 1)
            current['meanings'].append({
                'pos': m.group(2).strip(),
                'meaning': body.strip(),
                'example': ex,
                'source': 'dictionary.db',
            })

print(f'parsed words: {len(words)}')

# --- apply sus exclusions ---
sus = json.loads(SUS.read_text(encoding='utf-8'))
sus_index = {}
for s in sus:
    sus_index.setdefault((s['word'], s['meaning']), 0)
    sus_index[(s['word'], s['meaning'])] += 1

removed = 0
for w in words:
    kept = []
    for m in w['meanings']:
        key = (w['word'], m['meaning'])
        if sus_index.get(key, 0) > 0:
            sus_index[key] -= 1
            removed += 1
            continue
        # Clean stray leading comma from dictionary.db definitions (e.g. ", (hoá học) ...")
        cleaned = re.sub(r'^,\s*', '', m['meaning']).strip()
        m['meaning'] = cleaned
        kept.append(m)
    w['meanings'] = kept

unmatched = [k for k, v in sus_index.items() if v > 0]
print(f'sus entries removed: {removed}, unmatched (e.g. already dropped by strict en lookup): {len(unmatched)}')

# --- apply manual meanings ---
adds = json.loads(ADD.read_text(encoding='utf-8'))
by_word = {w['word']: w for w in words}
added = 0
missing_words = []
for a in adds:
    w = by_word.get(a['word'])
    if w is None:
        missing_words.append(a['word'])
        continue
    pos_val = (a.get('từ loại') or a.get('pos') or '').strip()
    m_val = a['meaning'].strip()
    if any(m['meaning'] == m_val and m['pos'] == pos_val for m in w['meanings']):
        continue
    w['meanings'].append({
        'pos': pos_val,
        'meaning': m_val,
        'example': None,
        'source': 'manual review',
        'context_hint': a.get('ngữ cảnh') or a.get('context'),
    })
    # Ensure word-level POS includes manually added POS
    if pos_val:
        existing_pos = [p.strip() for p in (w.get('pos') or '').split(',') if p.strip()]
        if pos_val not in existing_pos:
            existing_pos.append(pos_val)
            w['pos'] = ', '.join(existing_pos)
    added += 1
print(f'manual meanings added: {added}, words not in tmp: {missing_words}')

# --- separate paired numbered homographs (Oxford 1/2 entries) ---
# Each entry maps numbered headword -> (allowed_pos_set, keep_substring_any, drop_substring_any)
HOMOGRAPH_RULES = {
    'can1': ({'V'}, ('Có thể', 'Có được không', 'Biết'), ()),
    'can2': ({'N'}, (), ()),
    'close1': ({'V', 'N'}, (), ()),
    'close2': ({'A', 'D'}, (), ()),
    'content1': ({'N'}, ('Nội dung', 'Sức chứa', 'Lượng, phân lượng'), ()),
    'content2': ({'A'}, (), ()),
    'lie1': ({'V', 'N'}, ('Nằm', 'hợp lệ', 'Tình hình', 'Nơi ẩn'), ('nói dối', 'Nói dối', 'sai lầm')),
    'lie2': ({'V', 'N'}, ('nói dối', 'Nói dối', 'sai lầm'), ()),
    'live1': ({'V'}, (), ()),
    'live2': ({'A', 'D'}, (), ()),
    'minute1': ({'N'}, (), ()),
    'minute2': ({'A'}, (), ()),
    'ring1': ({'N'}, (), ('chuông', 'Tiếng rung', 'Vẻ.')),
    'ring2': ({'V', 'N'}, ('chuông', 'Rung', 'Văng vẳng', 'Nghe có vẻ', 'Ù lên', 'Gõ xem', 'Tiếng rung', 'Vẻ.'), ()),
    'tear1': ({'V', 'N'}, (), ('Nước mắt', 'Giọt (nhựa')),
    'tear2': ({'N'}, ('Nước mắt', 'Giọt (nhựa'), ()),
    'used1': ({'A'}, ('Quen',), ()),
    'used2': ({'A'}, ('Được dùng', 'Cũ,'), ()),
    'wind1': ({'N'}, ('Gió', 'Phương gió', 'phương trời', 'Hơi', 'Ức', 'rỗng tuếch', 'Nhạc khí'), ()),
    'wind2': ({'V'}, ('Cuộn', 'Lượn', 'Bọc', 'Quay', 'Lên dây', 'Quấn', 'Quanh co', 'Vênh'), ()),
}

homograph_filtered = 0
for w in words:
    rule = HOMOGRAPH_RULES.get(w['word'])
    if not rule:
        continue
    allowed_pos, keep_subs, drop_subs = rule
    filtered = []
    for m in w['meanings']:
        if allowed_pos and m['pos'] not in allowed_pos:
            homograph_filtered += 1
            continue
        if keep_subs and not any(sub in m['meaning'] for sub in keep_subs):
            homograph_filtered += 1
            continue
        if drop_subs and any(sub in m['meaning'] for sub in drop_subs):
            homograph_filtered += 1
            continue
        filtered.append(m)
    if filtered:
        w['meanings'] = filtered
        w['pos'] = ', '.join(sorted({m['pos'] for m in filtered if m['pos']}))
print(f'homograph senses separated/filtered: {homograph_filtered}')

# --- report words with no usable meaning ---
empty = [w['word'] for w in words if not w['meanings']]
print(f'words with 0 meanings: {len(empty)}')
for e in empty:
    print(f'  EMPTY: {e}')

# --- write output ---
OUT.write_text(
    json.dumps(words, ensure_ascii=False, indent=1),
    encoding='utf-8')
print(f'wrote {OUT} ({OUT.stat().st_size} bytes)')
