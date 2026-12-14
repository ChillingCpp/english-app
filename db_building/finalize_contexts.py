# -*- coding: utf-8 -*-
"""Gộp context_tmp(1..3) -> contexts_final.json + ctx_conflicts.json.

Quy tắc gộp (theo chỉ dẫn của user trong prompt_history.md):
- kết hợp cả 3 lượt
- ưu tiên context KHÁC general hơn (chỉ dùng 'general' khi tất cả các lượt đều chỉ có 'general')
- nếu có 2 context cụ thể khác nhau trên cùng 1 nghĩa (không đồng thuận giữa các lượt)
  -> đưa vào ctx_conflicts.json để phán đoán lại theo nghĩa hiện tại của từ
"""
import json
import re
import sys
import io
from pathlib import Path

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

LABEL_RE = re.compile(r'^[a-z][a-z\s\-]*$')

# Bộ label chuẩn ưu tiên tái sử dụng (từ CONTEXT_RULES.md), không bao gồm 'general'
CANONICAL_SPECIFIC = [
    'daily life', 'social', 'time', 'feelings', 'emotions', 'personality',
    'appearance', 'clothing', 'body', 'health', 'medicine', 'exercise', 'sleep',
    'education', 'work', 'career', 'business', 'finance', 'economy', 'money',
    'shopping', 'technology', 'programming', 'internet', 'media', 'communication',
    'travel', 'transportation', 'food', 'cooking', 'restaurant', 'family',
    'friendship', 'relationships', 'marriage', 'home', 'animals', 'plants',
    'nature', 'environment', 'weather', 'government', 'law', 'politics', 'crime',
    'safety', 'military', 'science', 'industry', 'mining', 'construction',
    'engineering', 'farming', 'sports', 'entertainment', 'arts', 'music',
    'literature', 'photography', 'design', 'history', 'geography', 'culture',
    'religion', 'philosophy', 'psychology', 'success', 'management', 'teamwork',
    'competition', 'holiday', 'leisure', 'hobby', 'tourism', 'urban', 'rural',
    'formal', 'informal',
]
CANONICAL_SET = set(CANONICAL_SPECIFIC)


def label_sort_key(label, freq):
    # 1. Non-general ALWAYS beats general (per Prompt 1: "ưu tiên context khác general hơn")
    is_general = 1 if label == 'general' else 0
    # 2. Higher agreement across runs
    # 3. Canonical reusable labels preferred over one-off ad-hoc labels
    is_non_canonical = 0 if label in CANONICAL_SET else 1
    return (is_general, -freq[label], is_non_canonical, label)


# đọc 3 lượt
runs = {}
for n in (1, 2, 3):
    p = Path(f'context_tmp({n})')
    d = {}
    if p.exists():
        for line in p.read_text(encoding='utf-8').splitlines():
            if not line.strip():
                continue
            word, meaning, labels = line.split('\t')
            clean = []
            for l in labels.split(','):
                l = re.sub(r'</?[a-z_]+>', '', l.strip().lower()).strip()
                if l and LABEL_RE.match(l) and len(l) <= 30 and l not in clean:
                    clean.append(l)
            if clean:
                d[(word, meaning)] = clean
    runs[n] = d
    print(f'run{n}: {len(d)} meanings')

all_keys = set()
for d in runs.values():
    all_keys |= set(d)
print(f'union meanings: {len(all_keys)}')

final = {}
conflicts = []
missing = []

for key in all_keys:
    word, meaning = key
    present = {n: runs[n].get(key) for n in (1, 2, 3)}
    lists = [v for v in present.values() if v]
    if not lists:
        missing.append({'word': word, 'meaning': meaning, 'reason': 'no run covered'})
        continue

    # đếm số lượt có label này
    freq = {}
    for lst in lists:
        for lab in set(lst):
            freq[lab] = freq.get(lab, 0) + 1

    specific_labels = [l for l in freq if l != 'general']
    if specific_labels:
        # Ưu tiên context KHÁC general hơn -> loại bỏ 'general' khi có context cụ thể
        ordered = sorted(specific_labels, key=lambda l: label_sort_key(l, freq))
        agreed_specific = [l for l in ordered if freq[l] >= 2]
        # Nếu có >= 1 specific label đồng thuận (từ >=2 lượt), ưu tiên dùng chúng (tối đa 4)
        top = agreed_specific[:4] if agreed_specific else ordered[:4]
        specific_runs = [
            [l for l in lst if l != 'general']
            for lst in lists
            if any(l != 'general' for l in lst)
        ]
        is_conflict = (len(specific_runs) >= 2 and not agreed_specific) or len(specific_labels) > 6
    else:
        top = ['general']
        is_conflict = False

    if is_conflict:
        conflicts.append({
            'word': word, 'meaning': meaning,
            'run1': present[1], 'run2': present[2], 'run3': present[3],
            'picked': top,
        })

    final.setdefault(word, {})[meaning] = top

# điền word còn thiếu meaning? (so với words_data)
words = json.loads(Path('words_data.json').read_text(encoding='utf-8'))
miss_words = []
for w in words:
    for m in w['meanings']:
        if m['meaning'] not in final.get(w['word'], {}):
            missing.append({'word': w['word'], 'meaning': m['meaning'],
                            'reason': 'not in any run'})

Path('contexts_final.json').write_text(
    json.dumps(final, ensure_ascii=False, indent=1), encoding='utf-8')
Path('ctx_conflicts.json').write_text(
    json.dumps(conflicts, ensure_ascii=False, indent=1), encoding='utf-8')
Path('ctx_missing.json').write_text(
    json.dumps(missing, ensure_ascii=False, indent=1), encoding='utf-8')

print(f'contexts_final: {sum(len(v) for v in final.values())} meanings in {len(final)} words')
print(f'conflicts for manual review: {len(conflicts)}')
print(f'missing: {len(missing)}')
