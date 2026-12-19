# -*- coding: utf-8 -*-
"""Build dataset/grammar.sqlite from grammar_content.json (original EN/VI content only).

Run from db_building/:
    py build_grammar_db.py
Env overrides: GRAMMAR_CONTENT (input JSON), GRAMMAR_DB (output SQLite).
"""
import io
import json
import os
import sqlite3
import sys
from pathlib import Path

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

CONTENT_PATH = Path(os.environ.get('GRAMMAR_CONTENT', 'grammar_content.json'))
DB_PATH = Path(os.environ.get('GRAMMAR_DB', 'dataset/grammar.sqlite'))
CEFR_ORDER = ['A1', 'A2', 'B1', 'B2', 'C1', 'C2']
ITEM_KINDS = {'explanation', 'structure', 'note', 'mistake', 'vi_mistake', 'related'}
EXERCISE_TYPES = {'mcq', 'fill_blank', 'spot_error', 'match', 'type_answer', 'order', 'gap_select'}

SCHEMA = """
CREATE TABLE grammar_points (
    id               INTEGER PRIMARY KEY,
    slug             TEXT NOT NULL UNIQUE,
    title_en         TEXT NOT NULL,
    title_vi         TEXT NOT NULL,
    cefr             TEXT NOT NULL,
    sort_order       INTEGER NOT NULL,
    intro            TEXT,
    example_sentence TEXT,
    example_vi       TEXT
);

CREATE TABLE grammar_items (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    point_id     INTEGER NOT NULL REFERENCES grammar_points(id) ON DELETE CASCADE,
    kind         TEXT NOT NULL,
    position     INTEGER NOT NULL,
    text_en      TEXT,
    text_vi      TEXT,
    related_slug TEXT
);

CREATE TABLE grammar_exercises (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    point_id      INTEGER NOT NULL REFERENCES grammar_points(id) ON DELETE CASCADE,
    exercise_type TEXT NOT NULL,
    position      INTEGER NOT NULL,
    prompt        TEXT,
    prompt_vi     TEXT,
    options_json  TEXT,
    answer        TEXT
);

CREATE INDEX idx_grammar_points_cefr ON grammar_points(cefr, sort_order);
CREATE INDEX idx_grammar_items_point ON grammar_items(point_id);
CREATE INDEX idx_grammar_exercises_point ON grammar_exercises(point_id);
"""


def main():
    data = json.loads(CONTENT_PATH.read_text(encoding='utf-8'))
    version = int(data.get('version', 1))
    points = data.get('points', [])
    if not points:
        raise SystemExit(f'{CONTENT_PATH} has no points')

    # Stable sort by CEFR level, keeping the file order inside each level.
    points = sorted(
        enumerate(points),
        key=lambda pair: (CEFR_ORDER.index(pair[1]['cefr']) if pair[1]['cefr'] in CEFR_ORDER else 99, pair[0]),
    )
    points = [p for _, p in points]

    DB_PATH.parent.mkdir(parents=True, exist_ok=True)
    if DB_PATH.exists():
        DB_PATH.unlink()

    con = sqlite3.connect(DB_PATH)
    cur = con.cursor()
    cur.execute('PRAGMA foreign_keys = ON')
    cur.executescript(SCHEMA)
    cur.execute(f'PRAGMA user_version = {version}')

    seen_slugs = set()
    sort_in_level = {}
    n_items = 0
    n_exercises = 0

    for point_id, p in enumerate(points, start=1):
        slug = p['slug'].strip().lower()
        if not slug or slug in seen_slugs:
            raise SystemExit(f'duplicate or empty slug: {slug!r}')
        seen_slugs.add(slug)
        if p['cefr'] not in CEFR_ORDER:
            raise SystemExit(f'bad cefr for {slug}: {p["cefr"]!r}')
        if not p.get('title_en') or not p.get('title_vi'):
            raise SystemExit(f'{slug} needs title_en and title_vi')
        sort_order = sort_in_level.get(p['cefr'], 0) + 1
        sort_in_level[p['cefr']] = sort_order

        cur.execute(
            'INSERT INTO grammar_points (id, slug, title_en, title_vi, cefr, sort_order, '
            'intro, example_sentence, example_vi) VALUES (?,?,?,?,?,?,?,?,?)',
            (point_id, slug, p['title_en'], p['title_vi'], p['cefr'], sort_order,
             p.get('intro'), p.get('example_sentence'), p.get('example_vi')),
        )

        for pos, item in enumerate(p.get('items', []), start=1):
            kind = item.get('kind')
            if kind not in ITEM_KINDS:
                raise SystemExit(f'{slug}: unknown item kind {kind!r}')
            if kind == 'related':
                if not item.get('related_slug'):
                    raise SystemExit(f'{slug}: related item needs related_slug')
            elif not (item.get('text_en') or item.get('text_vi')):
                raise SystemExit(f'{slug}: {kind} item #{pos} has no text')
            cur.execute(
                'INSERT INTO grammar_items (point_id, kind, position, text_en, text_vi, related_slug) '
                'VALUES (?,?,?,?,?,?)',
                (point_id, kind, pos, item.get('text_en'), item.get('text_vi'), item.get('related_slug')),
            )
            n_items += 1

        for pos, ex in enumerate(p.get('exercises', []), start=1):
            etype = ex.get('type')
            if etype not in EXERCISE_TYPES:
                raise SystemExit(f'{slug}: unknown exercise type {etype!r}')
            if not ex.get('prompt'):
                raise SystemExit(f'{slug}: exercise #{pos} has no prompt')
            options = ex.get('options')
            options_json = json.dumps(options, ensure_ascii=False) if options is not None else None
            cur.execute(
                'INSERT INTO grammar_exercises (point_id, exercise_type, position, prompt, prompt_vi, '
                'options_json, answer) VALUES (?,?,?,?,?,?,?)',
                (point_id, etype, pos, ex['prompt'], ex.get('prompt_vi'), options_json, ex.get('answer')),
            )
            n_exercises += 1

    # Related links must point at an existing slug.
    for (related,) in cur.execute(
        "SELECT related_slug FROM grammar_items WHERE kind = 'related'"
    ).fetchall():
        if related not in seen_slugs:
            raise SystemExit(f'related_slug not found: {related!r}')

    con.commit()
    con.close()
    print(f'grammar.sqlite v{version}: {len(points)} points, {n_items} items, {n_exercises} exercises -> {DB_PATH}')


if __name__ == '__main__':
    main()
