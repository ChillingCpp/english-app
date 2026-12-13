# -*- coding: utf-8 -*-
"""Import batch JSON (sinh bởi agent) vào dataset/vocabulary.sqlite.

Định dạng batch_output/batch_XX.json:
{
 "batch": 1,
 "words": [
  {"word": "abandon", "pronunciation": "/.../", "part_of_speech": ["V","N"],
   "senses": [
    {"meaning_vi": "...", "pos": "V", "source": "dictionary.db",
     "context_labels": ["general", "feelings"],
     "examples": [
      {"sentence": "...", "blank_sentence": "...", "answer": "abandon",
       "accepted_answers": []}]}]}]
}

Nguyên tắc:
- idempotent: chạy lại không tạo trùng (khớp theo word / meaning_vi / sentence)
- không bỏ dữ liệu im lặng: bản ghi lỗi -> import_report.json + status=needs_review
- provenance: senses.source_id, examples.source_id, words.word_source, words.cefr
"""
import json
import os
import re
import sqlite3
import sys
import io
from datetime import datetime, timezone
from pathlib import Path

from batch_validation import LABEL_MAX_LEN, LABEL_RE, validate_example

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

DB = Path(os.environ.get('VOCAB_DB', 'dataset/vocabulary.sqlite'))
BATCH_DIR = Path(os.environ.get('VOCAB_BATCH_DIR', 'batch_output'))
REPORT = Path(os.environ.get('VOCAB_REPORT', 'import_report.json'))
BATCH_GLOB = os.environ.get('VOCAB_BATCH_GLOB', 'batch_*.json')
DICT_VERSION = os.environ.get('VOCAB_DICT_VERSION')

WORD_LIST = Path(os.environ.get('VOCAB_WORD_LIST', 'dictionary/words.txt'))
REVIEW_FLAGS = Path(os.environ.get('VOCAB_REVIEW_FLAGS', 'review_flags.json'))


def clean_head(s):
    s = s.replace('’', "'").replace('‘', "'")
    s = re.sub(r'\s*\(.*\)\s*$', '', s)
    return s.strip().lower()


word_lines = WORD_LIST.read_text(encoding='utf-8').splitlines()
# dictionary/words.txt concatenates the Oxford 3000 block then the Oxford 5000
# additional block; "abolish" is the first entry of the second block.
split_at = word_lines.index('abolish') if 'abolish' in word_lines else len(word_lines)
words1_norm = {clean_head(w) for w in word_lines[:split_at] if w.strip()}
words2_norm = {clean_head(w) for w in word_lines[split_at:] if w.strip()}

cefr_map = json.loads(Path('cefr_map.json').read_text(encoding='utf-8'))
flag_entries = (json.loads(REVIEW_FLAGS.read_text(encoding='utf-8')).get('flags', [])
                if REVIEW_FLAGS.exists() else [])
FLAGGED_KEYS = {f['key'] for f in flag_entries}

# Example / label rules live in batch_validation.py so validate_batches.py and this
# importer can never disagree about what "valid" means.


def word_source(w):
    n = clean_head(w)
    if n in words1_norm:
        return 'Oxford 3000'
    if n in words2_norm:
        return 'Oxford 5000'
    return None


con = sqlite3.connect(DB)
con.execute('PRAGMA foreign_keys = ON')
cur = con.cursor()

src_id = {}
for sid, name in cur.execute('SELECT id, source_name FROM sources').fetchall():
    src_id[name] = sid


def get_source_id(name):
    if name == 'dictionary':
        name = 'dictionary.db'
    if name in src_id:
        return src_id[name]
    cur.execute('INSERT INTO sources (source_name, verified) VALUES (?, 0)', (name,))
    src_id[name] = cur.lastrowid
    return src_id[name]


def ctx_id(name):
    cur.execute('SELECT id FROM contexts WHERE name = ?', (name,))
    row = cur.fetchone()
    if row:
        return row[0]
    cur.execute('INSERT INTO contexts (name) VALUES (?)', (name,))
    return cur.lastrowid


files = sorted(BATCH_DIR.glob(BATCH_GLOB))
if not files:
    print('no batch files found in batch_output/')
    sys.exit(0)

report = {'files': [], 'stats': {}}
stats = {'words_inserted': 0, 'words_existing': 0, 'senses_inserted': 0,
         'senses_existing': 0, 'links_inserted': 0, 'examples_inserted': 0,
         'answers_inserted': 0, 'senses_skipped_flagged': 0,
         'words_skipped_empty': 0, 'invalid': []}

for bf in files:
    try:
        data = json.loads(bf.read_text(encoding='utf-8'))
    except Exception as e:
        report['files'].append({'file': bf.name, 'error': f'JSON parse error: {e}'})
        continue

    fentry = {'file': bf.name, 'words': 0, 'errors': []}
    for w in data.get('words', []):
        wname = (w.get('word') or '').strip()
        if not wname:
            fentry['errors'].append('word entry missing "word"')
            continue
        senses = w.get('senses') or []
        if not senses:
            fentry['errors'].append(f'{wname}: no senses')
            stats['invalid'].append({'word': wname, 'error': 'no senses'})
            continue

        # --- word ---
        cur.execute('SELECT id, pronunciation, cefr, part_of_speech FROM words WHERE word = ?',
                    (wname,))
        row = cur.fetchone()
        ws = word_source(wname)
        cefr = cefr_map.get(wname)
        pos_list = w.get('part_of_speech') or sorted(
            {s.get('pos') for s in senses if s.get('pos')})
        pos_str = ','.join(p for p in pos_list if p) or None
        if row:
            wid = row[0]
            stats['words_existing'] += 1
            cur.execute('''UPDATE words SET pronunciation = COALESCE(?, pronunciation),
                           cefr = COALESCE(?, cefr),
                           part_of_speech = COALESCE(?, part_of_speech),
                           word_source = COALESCE(?, word_source) WHERE id = ?''',
                        (w.get('pronunciation'), cefr, pos_str, ws, wid))
        else:
            cur.execute('''INSERT INTO words (word, pronunciation, cefr, part_of_speech, word_source)
                           VALUES (?, ?, ?, ?, ?)''',
                        (wname, w.get('pronunciation'), cefr, pos_str, ws))
            wid = cur.lastrowid
            stats['words_inserted'] += 1

        # --- senses ---
        kept_senses = 0
        for order, s in enumerate(senses, 1):
            if f'{wname}|{order - 1}' in FLAGGED_KEYS:
                stats['senses_skipped_flagged'] += 1
                # Drop only an empty stale copy of this flagged sense. Matching pos too
                # (and requiring no examples) means a kept sense that happens to share
                # the gloss is never deleted, so sense ids stay stable across re-imports.
                spos_flag = (s.get('pos') or '').strip() or None
                cur.execute('''SELECT id FROM senses WHERE word_id = ? AND meaning_vi = ?
                               AND COALESCE(pos, '') = COALESCE(?, '')
                               AND NOT EXISTS (SELECT 1 FROM examples e
                                               WHERE e.sense_id = senses.id)''',
                            (wid, (s.get('meaning_vi') or '').strip(), spos_flag))
                for (stale_id,) in cur.fetchall():
                    cur.execute('''DELETE FROM accepted_answers WHERE example_id IN
                                   (SELECT id FROM examples WHERE sense_id = ?)''', (stale_id,))
                    cur.execute('DELETE FROM examples WHERE sense_id = ?', (stale_id,))
                    cur.execute('DELETE FROM sense_contexts WHERE sense_id = ?', (stale_id,))
                    cur.execute('DELETE FROM senses WHERE id = ?', (stale_id,))
                continue
            mv = (s.get('meaning_vi') or '').strip()
            if not mv:
                fentry['errors'].append(f'{wname}: sense #{order} missing meaning_vi')
                stats['invalid'].append({'word': wname, 'error': 'missing meaning_vi'})
                continue
            ssource = s.get('source') or 'dictionary.db'
            spos = (s.get('pos') or '').strip() or None
            cur.execute('SELECT id FROM senses WHERE word_id = ? AND meaning_vi = ? AND COALESCE(pos, "") = COALESCE(?, "")',
                        (wid, mv, spos))
            srow = cur.fetchone()
            if srow:
                sid = srow[0]
                stats['senses_existing'] += 1
            else:
                cur.execute('''INSERT INTO senses (word_id, meaning_vi, pos, sense_order, source_id)
                               VALUES (?, ?, ?, ?, ?)''',
                            (wid, mv, spos, order, get_source_id(ssource)))
                sid = cur.lastrowid
                stats['senses_inserted'] += 1

            # --- contexts ---
            labels = s.get('context_labels') or []
            if not labels:
                fentry['errors'].append(f'{wname}: sense "{mv[:30]}" has no context_labels')
            for lab in labels:
                lab = str(lab).strip().lower()
                if not lab:
                    continue
                if not LABEL_RE.match(lab) or len(lab) > LABEL_MAX_LEN:
                    fentry['errors'].append(f'{wname}: invalid context_label "{lab}"')
                    stats['invalid'].append({'word': wname, 'context_label': lab,
                                             'error': 'invalid context_label'})
                    continue
                cid = ctx_id(lab)
                cur.execute('''INSERT OR IGNORE INTO sense_contexts (sense_id, context_id)
                               VALUES (?, ?)''', (sid, cid))
                stats['links_inserted'] += cur.rowcount

            # --- examples ---
            examples = s.get('examples') or []
            if not examples:
                fentry['errors'].append(f'{wname}: sense "{mv[:30]}" has no examples')
                stats['invalid'].append({'word': wname, 'sense': mv[:40],
                                         'error': 'no examples'})
            for ex in examples:
                errs = validate_example(ex, wname)
                if errs:
                    fentry['errors'].append(
                        f'{wname}: example "{str(ex.get("sentence"))[:40]}": {"; ".join(errs)}')
                    stats['invalid'].append({'word': wname, 'sentence': ex.get('sentence'),
                                             'error': '; '.join(errs)})
                    continue
                sent = ex['sentence'].strip()
                cur.execute('SELECT id FROM examples WHERE sense_id = ? AND sentence = ?',
                            (sid, sent))
                erow = cur.fetchone()
                if erow:
                    eid = erow[0]
                else:
                    cur.execute('''INSERT INTO examples (sense_id, sentence, blank_sentence,
                                   answer, source_id) VALUES (?, ?, ?, ?, ?)''',
                                (sid, sent, ex['blank_sentence'].strip(),
                                 ex['answer'].strip(), get_source_id('AI-generated')))
                    eid = cur.lastrowid
                    stats['examples_inserted'] += 1
                for alt in ex.get('accepted_answers') or []:
                    alt = str(alt).strip()
                    if not alt or alt.lower() == ex['answer'].strip().lower():
                        continue
                    cur.execute('''INSERT OR IGNORE INTO accepted_answers
                                   (example_id, answer) VALUES (?, ?)''', (eid, alt))
                    stats['answers_inserted'] += cur.rowcount

            kept_senses += 1

        if kept_senses == 0:
            cur.execute('DELETE FROM words WHERE id = ?', (wid,))
            stats['words_skipped_empty'] += 1
            continue

        # mark word needs_review if any structural error for this word
        word_errs = [e for e in fentry['errors'] if e.startswith(wname + ':')]
        if word_errs:
            cur.execute("UPDATE words SET status = 'needs_review' WHERE id = ?", (wid,))
        else:
            cur.execute("UPDATE words SET status = 'ready' WHERE id = ?", (wid,))

        fentry['words'] += 1

    report['files'].append(fentry)

# --- ensure db_metadata is present and updated ---
cur.execute('''CREATE TABLE IF NOT EXISTS db_metadata (
                   key TEXT PRIMARY KEY,
                   value TEXT NOT NULL
               )''')
now_iso = datetime.now(timezone.utc).isoformat()
cur.execute("INSERT OR IGNORE INTO db_metadata (key, value) VALUES ('schema_version', '1')")
if DICT_VERSION is not None:
    cur.execute("INSERT OR REPLACE INTO db_metadata (key, value) VALUES ('dictionary_version', ?)",
                (str(DICT_VERSION),))
else:
    cur.execute("INSERT OR IGNORE INTO db_metadata (key, value) VALUES ('dictionary_version', '1')")
cur.execute("INSERT OR REPLACE INTO db_metadata (key, value) VALUES ('updated_at', ?)", (now_iso,))

con.commit()

# --- final stats ---
report['stats'] = stats
for t in ('words', 'senses', 'contexts', 'sense_contexts', 'examples', 'accepted_answers'):
    cur.execute(f'SELECT COUNT(*) FROM {t}')
    report.setdefault('db_counts', {})[t] = cur.fetchone()[0]
con.close()

REPORT.write_text(json.dumps(report, ensure_ascii=False, indent=1), encoding='utf-8')
print(json.dumps({'db_counts': report['db_counts'],
                  'stats': {k: v for k, v in stats.items() if k != 'invalid'},
                  'invalid_count': len(stats['invalid']),
                  'file_errors': sum(len(f.get('errors', [])) for f in report['files'])},
                 ensure_ascii=False, indent=1))
print(f'report -> {REPORT}')
