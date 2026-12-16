# -*- coding: utf-8 -*-
"""Build the `entry_ref` table: exactly one canonical sense per Oxford dictionary entry.

Source of truth: dictionary/words.txt (5001 lines, one line = one Oxford entry;
homographs disambiguated by parenthetical hints and digit suffixes) and
need_review/01_word_extraction/pdf_entries_5000.csv (POS + CEFR per entry, in the
same order -- verified 1:1 by position, 0 mismatches).

Hand decisions live in entry_ref_curation.json:
  sense_picks         entry_text -> sense_order
  no_canonical_sense  entry_text -> reason (the entry gets status='flagged',
                      sense_id NULL: dictionary.db has no honest gloss for it)

Everything else is derived: pos match first, dictionary-style grammar notes
("Xem ...", "Dạng quá khứ ...") last, tie-broken by sense_order.

MUST run after create_vocabulary_db.py + import_to_db.py (create wipes the DB).

Usage: py build_entry_ref.py [--dry-run]
"""
import io
import json
import os
import re
import sys
import csv
import sqlite3
from datetime import datetime, timezone
from pathlib import Path

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

DB_PATH = os.environ.get('VOCAB_DB', 'dataset/vocabulary.sqlite')
WORDS_TXT = Path('dictionary/words.txt')
PDF_CSV = Path('need_review/01_word_extraction/pdf_entries_5000.csv')
CURATION = Path('entry_ref_curation.json')
REVIEW_CSV = Path('entry_ref_review.csv')
DRY_RUN = '--dry-run' in sys.argv

# ---------------------------------------------------------------- pos parsing
# longest token first so 'modal v.' wins over 'v.'
POS_TOKENS = [
    ('modal v.', 'M'), ('auxiliary v.', 'M'), ('indefinite article', 'X'),
    ('definite article', 'X'), ('exclam.', 'I'), ('number', 'Y'),
    ('adj.', 'A'), ('adv.', 'D'), ('prep.', 'E'), ('pron.', 'P'),
    ('conj.', 'C'), ('det.', 'T'), ('n.', 'N'), ('v.', 'V'),
]
POS_RE = re.compile('|'.join(re.escape(t) for t, _ in POS_TOKENS))
POS_CODE = dict(POS_TOKENS)
# db senses.pos uses two alphabets; fold the long ones into the short ones
POS_FOLD = {'ADV': 'D', 'ADJ': 'A', 'PRON': 'P', 'NUM': 'Y'}

LEVEL_RE = re.compile(r'\b(A1|A2|B1|B2|C1|C2)\b')

# glosses that describe grammar or cross-reference, not meaning -> never canonical.
# Narrow on purpose: 'Thì giờ rỗi rãi' (leisure) and 'Thì thầm' (whisper) are real
# glosses, so '^Thì ' must NOT be here.
NOTE_RE = re.compile(
    r'^(Xem\b|Dạng |Số nhiều của|nhiều của |Quá khứ|Động chia ngôi|Động từ chia|'
    r'Phân từ|Hiện tại phân|Danh động từ|Tính hữu của|OTHER\b)')


def apos(s):
    return s.replace('\u2019', "'").replace('\u2018', "'")


def base_key(entry):
    """words.txt line -> db word text (drop the parenthetical hint)."""
    return re.sub(r'\s*\([^)]*\)', '', apos(entry)).strip()


def parse_pos(full_entry):
    out = []
    for tok in POS_RE.findall(full_entry):
        code = POS_CODE[tok]
        if code not in out:
            out.append(code)
    return out


def parse_cefr(full_entry):
    m = LEVEL_RE.search(full_entry)
    return m.group(1) if m else None


# ---------------------------------------------------------------- input data
def load_entries():
    txt = [l.strip() for l in WORDS_TXT.read_text(encoding='utf-8').splitlines() if l.strip()]
    rows = list(csv.DictReader(PDF_CSV.open(encoding='utf-8-sig')))

    expanded = []
    for r in rows:
        for part in [p.strip() for p in r['headword'].split(',')]:
            expanded.append((apos(part).strip().lower(), r))

    if len(txt) != len(expanded):
        raise SystemExit(f'entry count mismatch: words.txt={len(txt)} csv={len(expanded)}')
    for i, (line, (hw, _)) in enumerate(zip(txt, expanded)):
        if apos(line).strip().lower() != hw:
            raise SystemExit(f'row {i} misaligned: {line!r} vs {hw!r}')
    return txt, [r for _, r in expanded]


def build_word_index(cur):
    exact, folded = {}, {}
    for wid, word in cur.execute('select id, word from words'):
        exact[word] = wid
        folded.setdefault(word.lower(), []).append((wid, word))
    return exact, folded


def resolve_word(entry, exact, folded):
    key = base_key(entry)
    if key in exact:
        return exact[key]
    cand = folded.get(key.lower())
    if cand and len(cand) == 1:
        return cand[0][0]
    raise SystemExit(f'cannot resolve word for entry {entry!r}')


# ---------------------------------------------------------------- sense pick
def pick_sense(cur, word_id, want_pos):
    senses = cur.execute(
        '''select id, pos, meaning_vi, sense_order from senses
           where word_id=? order by sense_order, id''', (word_id,)).fetchall()
    if not senses:
        return None, 'word has no senses'
    primary = want_pos[0] if want_pos else None
    scored = []
    for sid, pos, gloss, order in senses:
        folded = POS_FOLD.get(pos, pos)
        score = 0
        if folded == primary:
            score += 20          # Oxford lists the entry's main POS first
        elif folded in want_pos:
            score += 10
        if NOTE_RE.match(gloss):
            score -= 100
        scored.append((score, -order, sid, pos, gloss, order))
    scored.sort(reverse=True)
    best = scored[0]
    if best[0] < 0:
        return None, f'only grammar-note gloss: {best[4]!r}'
    return best, None


def load_curation():
    if not CURATION.exists():
        return {}, {}
    data = json.loads(CURATION.read_text(encoding='utf-8'))
    overrides = {int(r['line']): r for r in data.get('overrides', [])}
    flags = {int(r['line']): r.get('reason', '') for r in data.get('no_canonical_sense', [])}
    return overrides, flags


def main():
    overrides, flags = load_curation()

    txt, pdf_rows = load_entries()
    con = sqlite3.connect(DB_PATH)
    con.row_factory = sqlite3.Row
    cur = con.cursor()
    cur.execute('PRAGMA foreign_keys = ON')
    exact, folded = build_word_index(cur)

    rows_out, conflicts, used = [], [], {}
    for i, (entry, pdf) in enumerate(zip(txt, pdf_rows)):
        line = i + 1
        word_id = resolve_word(entry, exact, folded)
        want_pos = parse_pos(pdf['full_pdf_entry'])
        cefr = parse_cefr(pdf['full_pdf_entry'])
        source_id = 1 if pdf['source_pdf'] == '3000A1-B2' else 2

        status, note, sense_id = 'ready', None, None
        if line in flags:
            status, note = 'flagged', flags[line]
        elif line in overrides:
            order = overrides[line]['sense_order']
            hit = cur.execute(
                'select id from senses where word_id=? and sense_order=?',
                (word_id, order)).fetchone()
            if not hit:
                raise SystemExit(f'curation line {line} ({entry!r}): '
                                 f'no sense_order={order} for word_id={word_id}')
            sense_id = hit['id']
        else:
            best, why = pick_sense(cur, word_id, want_pos)
            if best is None:
                status, note = 'flagged', why
            else:
                sense_id = best[2]

        if sense_id is not None:
            if sense_id in used:
                conflicts.append((entry, used[sense_id], sense_id))
            used[sense_id] = entry

        rows_out.append(dict(
            entry_text=entry, word_id=word_id, sense_id=sense_id,
            source_id=source_id, cefr=cefr, pos=' '.join(want_pos) or None,
            pdf_index=int(pdf['index_in_pdf']), status=status, note=note,
            _line=line, _pdf=pdf['full_pdf_entry']))

    ready = [r for r in rows_out if r['status'] == 'ready']
    flagged = [r for r in rows_out if r['status'] == 'flagged']
    print(f'entries       : {len(rows_out)}')
    print(f'ready         : {len(ready)}')
    print(f'flagged       : {len(flagged)}')
    print(f'distinct words: {len({r["word_id"] for r in ready})}')
    if conflicts:
        print(f'!! {len(conflicts)} entries share a sense with another entry:')
        for c in conflicts:
            print('   ', c)
    print()
    print('=== flagged entries')
    for r in flagged:
        print(f'  {r["entry_text"]:32} {r["note"]}')

    # review sheet: every row with the gloss that was picked, so a human can audit
    with open(REVIEW_CSV, 'w', encoding='utf-8-sig', newline='') as fh:
        w = csv.writer(fh)
        w.writerow(['line', 'entry_text', 'pdf_entry', 'cefr', 'pos_pdf', 'pos_db',
                    'sense_order', 'gloss', 'status', 'note', 'risky'])
        for r in rows_out:
            pos_db = gloss = ''
            order = ''
            if r['sense_id']:
                got = cur.execute('select pos, meaning_vi, sense_order from senses where id=?',
                                  (r['sense_id'],)).fetchone()
                pos_db, gloss, order = got[0], got[1], got[2]
            pos_db = POS_FOLD.get(pos_db, pos_db)
            risky = ''
            if r['status'] == 'ready' and r['pos'] and pos_db not in r['pos'].split():
                risky = 'pos-mismatch'
            w.writerow([r['_line'], r['entry_text'], r['_pdf'], r['cefr'], r['pos'],
                        pos_db, order, gloss, r['status'], r['note'] or '', risky])
    print(f'\nreview sheet -> {REVIEW_CSV}')

    if DRY_RUN:
        print('\n(dry run: nothing written)')
        return

    cur.executescript('''
        CREATE TABLE IF NOT EXISTS entry_ref (
            id          INTEGER PRIMARY KEY AUTOINCREMENT,
            entry_text  TEXT NOT NULL,
            word_id     INTEGER NOT NULL,
            sense_id    INTEGER,
            source_id   INTEGER,
            cefr        TEXT,
            pos         TEXT,
            pdf_index   INTEGER,
            status      TEXT NOT NULL DEFAULT 'ready',
            note        TEXT,
            created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            FOREIGN KEY (word_id)  REFERENCES words(id)  ON DELETE CASCADE,
            FOREIGN KEY (sense_id) REFERENCES senses(id) ON DELETE CASCADE,
            FOREIGN KEY (source_id) REFERENCES sources(id),
            UNIQUE (entry_text, source_id)
        );
        CREATE INDEX IF NOT EXISTS idx_entry_ref_word_id  ON entry_ref(word_id);
        CREATE INDEX IF NOT EXISTS idx_entry_ref_sense_id ON entry_ref(sense_id);
        CREATE INDEX IF NOT EXISTS idx_entry_ref_status   ON entry_ref(status);
    ''')
    cur.execute('DELETE FROM entry_ref')
    cur.executemany(
        '''insert into entry_ref
           (entry_text, word_id, sense_id, source_id, cefr, pos, pdf_index, status, note)
           values (:entry_text, :word_id, :sense_id, :source_id, :cefr, :pos,
                   :pdf_index, :status, :note)''', rows_out)
    cur.execute(
        '''insert into db_metadata(key, value) values('entry_ref_version', ?)
           on conflict(key) do update set value=excluded.value''',
        (datetime.now(timezone.utc).strftime('%Y-%m-%dT%H:%M:%SZ'),))
    cur.execute(
        '''insert into db_metadata(key, value) values('entry_ref_ready', ?)
           on conflict(key) do update set value=excluded.value''', (str(len(ready)),))
    con.commit()
    con.close()
    print(f'\nwrote {len(rows_out)} rows to entry_ref in {DB_PATH}')


if __name__ == '__main__':
    main()
