# -*- coding: utf-8 -*-
"""Split batch_input/*.json into small "generation chunks" for example writing.

The pipeline no longer has an API-driven generator: an agent (or several in parallel)
reads one chunk, writes one part file, and `merge_gen_examples.py` assembles + validates
the batch. Chunking exists so a part file stays small enough to write reliably.

Layout:
  gen_input/batch_67/chunk_01.json   <- agent input (one chunk)
  gen_input/batch_67/manifest.json   <- index of chunks + targets
  gen_parts/batch_67/chunk_01.json   <- agent output (schema in prompts/GEN_EXAMPLES_BRIEF.md)

Chunk file:
{
 "batch": 67, "chunk": 1, "of": 3,
 "items": [
   {"key": "abandon|0", "word": "abandon", "pos": "V",
    "meaning_vi": "...", "labels": ["general"], "examples_needed": 1}
 ]
}
`key` = "<word>|<sense_index>" (0-based index into that word's senses) and is the only
safe join key: 70 same-text senses differ only by pos, so meaning_vi is not unique.

Usage:
  py make_gen_chunks.py                          # auto: batches without a complete output
  py make_gen_chunks.py --batches 67 --chunk-size 24
  py make_gen_chunks.py --batches 41-67 --force
"""
import argparse
import io
import json
import re
import sys
from pathlib import Path

if hasattr(sys.stdout, 'buffer'):
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

BATCH_FILE_RE = re.compile(r'^batch_(\d+)\.json$')


def parse_batch_spec(spec, available):
    if not spec:
        return sorted(available)
    wanted = set()
    for part in spec.replace(' ', '').split(','):
        if not part:
            continue
        if '-' in part:
            lo, hi = part.split('-', 1)
            wanted.update(range(int(lo), int(hi) + 1))
        else:
            wanted.add(int(part))
    return sorted(n for n in wanted if n in available)


def examples_needed(labels):
    """1-3 examples, matching how the finished batches were built (~2 avg)."""
    return max(1, min(3, len(labels or [])))


def output_is_complete(input_path, output_path):
    """True when every sense already has at least one example (quick, not a full audit)."""
    if not output_path.exists():
        return False
    try:
        src = json.loads(input_path.read_text(encoding='utf-8'))
        out = json.loads(output_path.read_text(encoding='utf-8'))
    except Exception:  # noqa: BLE001 - a broken output means "not complete"
        return False
    out_words = {w.get('word'): w for w in out.get('words') or []}
    for w in src.get('words') or []:
        ow = out_words.get(w.get('word'))
        if not ow:
            return False
        out_senses = ow.get('senses') or []
        if len(out_senses) != len(w.get('senses') or []):
            return False
        if any(not (s.get('examples') or []) for s in out_senses):
            return False
    return True


def build_chunks(words, chunk_size):
    """Greedy word packing (keeps a word's senses together); split words longer than chunk_size."""
    units = []
    for w in words:
        name = (w.get('word') or '').strip()
        senses = w.get('senses') or []
        if not name or not senses:
            continue
        units.append((name, list(enumerate(senses))))

    chunks, current = [], []
    for name, indexed_senses in units:
        if len(indexed_senses) > chunk_size:
            if current:
                chunks.append(current)
                current = []
            # rare: a single word with more senses than a whole chunk
            for start in range(0, len(indexed_senses), chunk_size):
                chunks.append([(name, index, sense) for index, sense in
                               indexed_senses[start:start + chunk_size]])
            continue
        if current and len(current) + len(indexed_senses) > chunk_size:
            chunks.append(current)
            current = []
        current.extend((name, index, sense) for index, sense in indexed_senses)
    if current:
        chunks.append(current)
    return chunks


def chunk_payload(batch, number, total, items):
    return {
        'batch': batch,
        'chunk': number,
        'of': total,
        'items': [
            {
                'key': f'{name}|{index}',
                'word': name,
                'pos': sense.get('pos'),
                'meaning_vi': sense.get('meaning_vi'),
                'labels': sense.get('context_labels') or [],
                'examples_needed': examples_needed(sense.get('context_labels')),
            }
            for name, index, sense in items
        ],
    }


def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument('--batches', default='', help='e.g. "67", "41-67" (default: every incomplete batch)')
    ap.add_argument('--input-dir', default='batch_input')
    ap.add_argument('--output-dir', default='batch_output', help='used only to skip complete batches')
    ap.add_argument('--out-dir', default='gen_input')
    ap.add_argument('--chunk-size', type=int, default=48, help='max senses per chunk (default 48)')
    ap.add_argument('--force', action='store_true', help='overwrite existing chunk files')
    args = ap.parse_args(argv)

    in_dir, out_dir, gen_dir = Path(args.input_dir), Path(args.output_dir), Path(args.out_dir)
    available = {}
    for path in sorted(in_dir.glob('batch_*.json')):
        m = BATCH_FILE_RE.match(path.name)
        if m:
            available[int(m.group(1))] = path
    if not available:
        print(f'error: no batch_*.json in {in_dir}')
        return 2

    batches = parse_batch_spec(args.batches, available)
    if not batches:
        print('error: no batch matched')
        return 2

    written = skipped_complete = 0
    for batch in batches:
        input_path = available[batch]
        output_path = out_dir / input_path.name
        if not args.batches and output_is_complete(input_path, output_path):
            skipped_complete += 1
            continue

        data = json.loads(input_path.read_text(encoding='utf-8'))
        chunks = build_chunks(data.get('words') or [], args.chunk_size)
        if not chunks:
            print(f'batch {batch:02d}: no senses, skipped')
            continue

        batch_dir = gen_dir / f'batch_{batch:02d}'
        if batch_dir.exists() and any(batch_dir.glob('chunk_*.json')) and not args.force:
            print(f'batch {batch:02d}: {batch_dir} already has chunks (use --force to rebuild)')
            continue

        batch_dir.mkdir(parents=True, exist_ok=True)
        for old in batch_dir.glob('chunk_*.json'):
            old.unlink()

        manifest_chunks = []
        for i, items in enumerate(chunks, 1):
            payload = chunk_payload(batch, i, len(chunks), items)
            name = f'chunk_{i:02d}.json'
            (batch_dir / name).write_text(json.dumps(payload, ensure_ascii=False, indent=1),
                                          encoding='utf-8')
            manifest_chunks.append({
                'file': name,
                'senses': len(items),
                'examples_target': sum(it['examples_needed'] for it in payload['items']),
            })

        target = sum(c['examples_target'] for c in manifest_chunks)
        manifest = {
            'batch': batch,
            'words': len({u[0] for c in chunks for u in c}),
            'senses': sum(c['senses'] for c in manifest_chunks),
            'examples_target': target,
            'chunks': manifest_chunks,
            'brief': 'prompts/GEN_EXAMPLES_BRIEF.md',
            'write_parts_to': f'gen_parts/batch_{batch:02d}/',
        }
        (batch_dir / 'manifest.json').write_text(
            json.dumps(manifest, ensure_ascii=False, indent=1), encoding='utf-8')

        print(f'batch {batch:02d}: {len(chunks)} chunk(s), {manifest["senses"]} senses, '
              f'{target} examples target -> {batch_dir}')
        written += 1

    if skipped_complete:
        print(f'skipped {skipped_complete} batch(es) whose batch_output is already complete')
    return 0 if written or skipped_complete else 1


if __name__ == '__main__':
    sys.exit(main())
