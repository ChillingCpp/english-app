"""Build sense_aliases from WordNet.

Only a word/POS pair with exactly one WordNet synset gets verified aliases, so
polysemous words (big, bank, ...) are skipped instead of mixing senses.
Run after every DB rebuild: create_vocabulary_db.py drops the table.
"""
import re
import sqlite3

import wn

DB = 'dataset/vocabulary.sqlite'
POS = {'N': {'n'}, 'V': {'v'}, 'A': {'a', 's'}, 'ADJ': {'a', 's'},
       'ADV': {'r'}, 'D': {'r'}}

con = sqlite3.connect(DB)
con.execute('''create table if not exists sense_aliases (
    id integer primary key autoincrement,
    sense_id integer not null,
    alias text not null,
    kind text,
    verified integer default 0,
    created_at timestamp default current_timestamp,
    unique (sense_id, alias),
    foreign key (sense_id) references senses(id) on delete cascade)''')
con.execute('delete from sense_aliases')

head = {w.lower(): w for (w,) in con.execute('select word from words')}
rows = con.execute('''select s.id, s.pos, w.word
                      from senses s join words w on w.id = s.word_id''').fetchall()

cache = {}
pairs = []
for sid, pos, word in rows:
    poses = POS.get(pos)
    if not poses:
        continue
    base = re.sub(r'\d+$', '', word).strip().lower()
    key = (base, pos)
    if key not in cache:
        found = set()
        try:
            syns = [ss for ss in wn.synsets(base.replace(' ', '_'))
                    if ss.pos in poses]
            if len(syns) == 1:
                for lem in syns[0].lemmas():
                    name = lem.name() if hasattr(lem, 'name') else str(lem)
                    name = name.replace('_', ' ').lower()
                    if name != base and name in head:
                        found.add(head[name])
        except Exception:
            pass
        cache[key] = found
    for alias in cache[key]:
        if alias.lower() != word.lower():
            pairs.append((sid, alias, 'synonym', 1))

con.executemany('''insert or ignore into sense_aliases
                   (sense_id, alias, kind, verified) values (?, ?, ?, ?)''', pairs)
con.commit()
print('senses', len(rows), 'pairs', len(pairs))
print('rows', con.execute('select count(*) from sense_aliases').fetchone()[0])
print('words_with_alias', con.execute('select count(distinct sense_id) from sense_aliases').fetchone()[0])
