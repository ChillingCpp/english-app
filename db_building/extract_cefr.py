# -*- coding: utf-8 -*-
"""Build cefr_map.json from the two Oxford PDFs in dictionary/.

The Oxford 3000 PDF covers A1-B2 and the Oxford 5000 additional PDF covers
B2-C1. When a headword appears more than once (different senses, parts of
speech, or in both PDFs), the easiest level is kept, matching the previous
behaviour of this script.
"""
import io
import json
import re
import sys
from pathlib import Path

from pypdf import PdfReader

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

PDFS = (
    ('dictionary/3000A1-B2.pdf', {'A1', 'A2', 'B1', 'B2'}),
    ('dictionary/2000_moreB2-C1.pdf', {'B1', 'B2', 'C1'}),
)
DEFAULT_OUT = Path('cefr_map.json')
RANK = {'A1': 1, 'A2': 2, 'B1': 3, 'B2': 4, 'C1': 5, 'C2': 6}

LEVEL_AT_END = re.compile(r'(A1|A2|B1|B2|C1|C2)\s*$')
LEVEL_ANY = re.compile(r'\b(A1|A2|B1|B2|C1|C2)\b')
POS_TOKENS = [
    'indefinite article', 'definite article', 'modal v.', 'auxiliary v.',
    'infinitive marker', 'noun.', 'number', 'exclam.', 'prep.', 'conj.',
    'pron.', 'det.', 'adj.', 'adv.', 'n.', 'v.',
]
POS_RE = re.compile(r'(?<![A-Za-z])(?:' + '|'.join(re.escape(p) for p in POS_TOKENS) + ')')
SKIP = re.compile(
    r'(©|Oxford University Press|The Oxford (3000|5000)™|is the list of the|'
    r'expanded core word list|includes an additional|^3000, it includes)')


def entries(path):
    """Return one string per PDF entry, joining wrapped headword lines."""
    text = '\n'.join((page.extract_text() or '') for page in PdfReader(path).pages)
    raw = [line.strip() for line in text.splitlines()]
    raw = [line for line in raw if line and not SKIP.search(line)]
    out, buf = [], ''
    for line in raw:
        cand = (buf + ' ' + line).strip() if buf else line
        if LEVEL_AT_END.search(cand):
            out.append(cand)
            buf = ''
        else:
            buf = cand
    if buf:
        raise SystemExit(f'unparsed trailing line in {path}: {buf!r}')
    return out


def headword(entry):
    """Strip the part-of-speech / level tail from a PDF entry."""
    match = POS_RE.search(entry)
    if match.start() == 0:  # headword is itself a POS word, e.g. "number n. ..."
        match = POS_RE.search(entry, match.end())
    return entry[:match.start()].strip()


def clean_head(hw):
    hw = hw.replace('’', "'").replace('‘', "'")
    hw = re.sub(r'\s*\(.*\)\s*$', '', hw)
    return hw.strip()


def build():
    merged = {}
    for path, allowed in PDFS:
        found = entries(path)
        print(f'{path}: {len(found)} entries')
        for entry in found:
            levels = [lv for lv in LEVEL_ANY.findall(entry) if lv in allowed]
            if not levels:
                continue
            level = min(levels, key=RANK.__getitem__)
            raw_head = headword(entry)
            names = ['a', 'an'] if raw_head == 'a, an' else [clean_head(raw_head)]
            for name in names:
                if not name:
                    continue
                if name not in merged or RANK[level] < RANK[merged[name]]:
                    merged[name] = level
    return merged


def main():
    out = DEFAULT_OUT
    args = sys.argv[1:]
    if '--out' in args:
        idx = args.index('--out')
        try:
            out = Path(args[idx + 1])
        except IndexError:
            raise SystemExit('--out needs a path')

    merged = build()
    words_data = json.loads(Path('words_data.json').read_text(encoding='utf-8'))
    expected = {w['word'] for w in words_data}
    missing = sorted(expected - set(merged))
    extra = sorted(set(merged) - expected)
    print(f'cefr_map keys: {len(merged)}')
    print(f'missing from map: {len(missing)} {missing[:10]}')
    print(f'extra in map: {len(extra)} {extra[:10]}')

    out.write_text(json.dumps(merged, ensure_ascii=False, indent=0, sort_keys=True),
                   encoding='utf-8')
    print(f'wrote {out}')


if __name__ == '__main__':
    main()
