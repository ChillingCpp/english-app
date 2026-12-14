"""Build sense_aliases from WordNet.

Two passes, both restricted to aliases that already exist in `words`
(no invented headwords, no orphans):

1. verified=1, kind='synonym'
   word+POS has exactly ONE WordNet synset -> every in-vocabulary synonym of
   that synset is a safe alias. High precision, low coverage.

2. verified=0, kind='synonym-disambiguated'
   word+POS has several synsets (big, bank, right, ...). Our sense is picked
   with a Lesk-style overlap between the sense's example sentences and each
   synset's definition / examples / lemma + hypernym names, biased by the
   sense's context tags. Only an outright win is accepted:
       best >= MIN_SCORE and (best - second) >= MIN_MARGIN
   Ties and thin evidence are skipped, so polysemous senses are still mostly
   left alone instead of getting a random synonym. These rows are candidates:
   they need the manual audit (sense_aliases_audit.csv) before the app may
   treat them as correct.

Run after every DB rebuild: create_vocabulary_db.py drops the table.
"""
import csv
import re
import sqlite3

import wn

DB = 'dataset/vocabulary.sqlite'
AUDIT = 'sense_aliases_audit.csv'

POS = {'N': {'n'}, 'V': {'v'}, 'A': {'a', 's'}, 'ADJ': {'a', 's'},
       'ADV': {'r'}, 'D': {'r'}}

MIN_SCORE = 3     # absolute evidence required
MIN_MARGIN = 2    # must beat the runner-up by this much
MAX_CONTEXT_BONUS = 4

STOP = set('''a an the of to in on at by for with and or but is are was were be been
being it its this that these those as from into over under than then so such not no
you your he she they we i his her their our my me him them us do does did have has had
will would can could may might must shall should very more most much many some any
one two also just only even still while when where which who whom what how why all
both each few own same other another there here about after before during between
through against above below off out up down again further once'''.split())


def tokens(text):
    out = set()
    for w in re.findall(r"[a-z][a-z'-]+", (text or '').lower()):
        w = w.strip("'-")
        if len(w) > 2 and w not in STOP:
            out.add(w)
    return out


def lemma_name(lem):
    name = lem.name() if hasattr(lem, 'name') else str(lem)
    return name.replace('_', ' ').lower()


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
rows = con.execute('''select s.id, s.pos, s.meaning_vi, w.word
                      from senses s join words w on w.id = s.word_id''').fetchall()

examples = {}
for sid, sent in con.execute('select sense_id, sentence from examples'):
    examples.setdefault(sid, []).append(sent)

contexts = {}
for sid, name in con.execute('''select sc.sense_id, c.name from sense_contexts sc
                                join contexts c on c.id = sc.context_id'''):
    contexts.setdefault(sid, set()).add(name.lower())

synset_cache = {}
bag_cache = {}


def synsets_for(base, poses):
    key = (base, tuple(sorted(poses)))
    if key not in synset_cache:
        try:
            synset_cache[key] = [ss for ss in wn.synsets(base.replace(' ', '_'))
                                 if ss.pos in poses]
        except Exception:
            synset_cache[key] = []
    return synset_cache[key]


def synset_bag(ss):
    """Searchable English evidence attached to one synset."""
    key = ss.id
    if key not in bag_cache:
        parts = [ss.definition() or '']
        try:
            parts.extend(ss.examples() or [])
        except Exception:
            pass
        names = set()
        for lem in ss.lemmas():
            names.add(lemma_name(lem))
        try:
            for hyper in ss.hypernyms():
                for lem in hyper.lemmas():
                    names.add(lemma_name(lem))
                parts.append(hyper.definition() or '')
        except Exception:
            pass
        bag = tokens(' '.join(parts)) | tokens(' '.join(names))
        bag_cache[key] = (bag, names)
    return bag_cache[key]


def in_vocab_aliases(names, base, word):
    out = []
    for name in sorted(names):
        if name == base or name == word.lower():
            continue
        target = head.get(name)
        if target and target.lower() != word.lower():
            out.append(target)
    return out


verified, disambig, audit_rows = [], [], []
grouped = {}
stats = {'single': 0, 'picked': 0, 'tie': 0, 'weak': 0, 'no_alias': 0}

for sid, pos, meaning, word in rows:
    poses = POS.get(pos)
    if not poses:
        continue
    base = re.sub(r'\d+$', '', word).strip().lower()
    syns = synsets_for(base, poses)

    if len(syns) == 1:
        names, _ = synset_bag(syns[0])
        bag_names = set()
        for lem in syns[0].lemmas():
            bag_names.add(lemma_name(lem))
        aliases = in_vocab_aliases(bag_names, base, word)
        for alias in aliases:
            verified.append((sid, alias, 'synonym', 1))
        if aliases:
            stats['single'] += 1
        continue

    if len(syns) < 2:
        continue

    ctx = tokens(' '.join(examples.get(sid, [])))
    ctx.discard(base)
    ctx_terms = set(contexts.get(sid, set()))
    if not ctx:
        stats['weak'] += 1
        continue

    scored = []
    for ss in syns:
        bag, names = synset_bag(ss)
        score = len(ctx & bag)
        bonus = 0
        for term in ctx_terms:
            parts = set(re.findall(r"[a-z]+", term)) | {term}
            if parts & (bag | names):
                bonus += 2
            elif term in (ss.definition() or '').lower():
                bonus += 2
        scored.append((score + min(bonus, MAX_CONTEXT_BONUS), ss))
    scored.sort(key=lambda t: t[0], reverse=True)

    grouped.setdefault((base, pos), []).append({
        'sid': sid, 'word': word, 'meaning': meaning,
        'scores': scored, 'used': False,
    })

# Greedy global assignment per (word, pos): a WordNet synset may back at most
# ONE of our senses, otherwise one gloss would collect synonyms of another
# sense's synset (the `post` -> "a job in an organization" x3 mistake).
for key, items in grouped.items():
    taken = set()
    while True:
        best_pick = None
        for item in items:
            if item['used']:
                continue
            for score, ss in item['scores']:
                if ss.id in taken or score < MIN_SCORE:
                    continue
                if best_pick is None or score > best_pick[0]:
                    best_pick = (score, item, ss)
                break
        if best_pick is None:
            break
        score, item, ss = best_pick
        runner = next((s for s, other in item['scores']
                       if other.id not in taken and other.id != ss.id), 0)
        base, pos = key
        names = {lemma_name(lem) for lem in ss.lemmas()}
        aliases = in_vocab_aliases(names, base, item['word'])
        item['used'] = True
        taken.add(ss.id)
        if score - runner < MIN_MARGIN:
            stats['tie'] += 1
            continue
        if not aliases:
            stats['no_alias'] += 1
            continue
        stats['picked'] += 1
        for alias in aliases:
            disambig.append((item['sid'], alias, 'synonym-disambiguated', 0))
            audit_rows.append([item['word'], pos, item['meaning'], alias,
                               ss.id, ss.definition() or '', score, runner,
                               '; '.join(sorted(contexts.get(item['sid'], set())))])

con.executemany('''insert or ignore into sense_aliases
                   (sense_id, alias, kind, verified) values (?, ?, ?, ?)''',
                verified + disambig)
con.commit()

with open(AUDIT, 'w', newline='', encoding='utf-8-sig') as fh:
    w = csv.writer(fh)
    w.writerow(['word', 'pos', 'meaning_vi', 'alias', 'synset',
                'synset_definition', 'score', 'runner_up', 'contexts'])
    w.writerows(audit_rows)

q = lambda s: con.execute(s).fetchone()[0]
print('senses', len(rows))
print('pass1  verified=1  rows', len(verified), 'senses', stats['single'])
print('pass2  verified=0  rows', len(disambig), 'senses', stats['picked'])
print('pass2 skipped: tie', stats['tie'], 'weak', stats['weak'],
      'no_alias', stats['no_alias'])
print('total rows', q('select count(*) from sense_aliases'))
print('total senses', q('select count(distinct sense_id) from sense_aliases'))
print('total words', q('''select count(distinct w.id) from sense_aliases a
                          join senses s on s.id = a.sense_id
                          join words w on w.id = s.word_id'''))
print('audit ->', AUDIT)
