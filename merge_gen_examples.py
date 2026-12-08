# -*- coding: utf-8 -*-
"""Validate agent-written example parts and assemble batch_output/batch_XX.json.

Flow (see prompts/GEN_EXAMPLES_BRIEF.md):
  1. `py make_gen_chunks.py --batches 67`      -> gen_input/batch_67/chunk_*.json
  2. agent writes gen_parts/batch_67/chunk_*.json
  3. `py merge_gen_examples.py --part gen_parts/batch_67/chunk_01.json`   (fast feedback)
  4. `py merge_gen_examples.py --batches 67`   -> batch_output/batch_67.json
  5. `py validate_batches.py --batches 67`     -> must report 0 errors

Part schema (the ONLY thing an agent writes):
{
 "batch": 67, "chunk": 1,
 "items": [
   {"key": "abandon|0",
    "examples": [
      {"sentence": "...", "blank_sentence": "... ____ ...",
       "answer": "abandon", "accepted_answers": []}]}]}

Safety rules:
- every input key must be covered and every sense needs >= 1 example, otherwise the
  batch output is NOT written (no partial/incomplete file ever replaces a good one)
- every example is validated with batch_validation (same rules as import_to_db) plus the
  quality rules (>=4 words, banned templates, exactly one "____", blank restores sentence)
- a sentence may not be reused for two senses of the same word
- word/pronunciation/cefr/part_of_speech/meaning_vi/pos/source/context_labels are copied
  verbatim from batch_input; only `examples` is added

Exit codes: 0 = ok, 1 = errors, 2 = setup problem.
"""
import argparse
import io
import json
import os
import re
import sys
from datetime import datetime, timezone
from pathlib import Path

from batch_validation import (
    validate_context_labels,
    validate_example,
    validate_example_quality,
)

if hasattr(sys.stdout, 'buffer'):
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

BATCH_FILE_RE = re.compile(r'^batch_(\d+)\.json$')
CHUNK_FILE_RE = re.compile(r'^chunk_(\d+)\.json$')
KEY_RE = re.compile(r'^(?P<word>.+)\|(?P<index>\d+)$')
MAX_PRINTED_ERRORS = 40
REVIEW_FLAGS = Path('review_flags.json')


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


def load_json(path):
    return json.loads(path.read_text(encoding='utf-8'))


def expected_keys(input_data):
    """Ordered {key: (word, sense_index, sense)} from batch_input."""
    expected = {}
    for w in input_data.get('words') or []:
        name = (w.get('word') or '').strip()
        for index, sense in enumerate(w.get('senses') or []):
            expected[f'{name}|{index}'] = (name, index, sense)
    return expected


def part_items(part, path):
    """Accept {"items": [...]}, {"items": {key: {...}}}, or {key: {examples: [...]}}."""
    items = part.get('items') if isinstance(part, dict) else None
    if items is None:
        items = {k: v for k, v in part.items() if k not in ('batch', 'chunk')}
    if isinstance(items, dict):
        out = []
        for key, value in items.items():
            entry = dict(value) if isinstance(value, dict) else {'examples': value}
            entry.setdefault('key', key)
            out.append(entry)
        return out
    if isinstance(items, list):
        return items
    raise ValueError(f'{path}: cannot find an "items" array/object')


def validate_part(part, path, expected, batch_number, errors, warnings):
    """Return ({key: [examples]}, {key: review_reason}). Appends to errors/warnings."""
    if not isinstance(part, dict):
        errors.append(('part', f'{path}: top level must be a JSON object'))
        return {}, {}
    if part.get('batch') not in (None, batch_number):
        errors.append(('part', f'{path}: batch is {part.get("batch")!r}, expected {batch_number}'))
    result, flags = {}, {}
    try:
        items = part_items(part, path)
    except ValueError as exc:
        errors.append(('part', str(exc)))
        return {}, {}
    for item in items:
        if not isinstance(item, dict):
            errors.append(('part', f'{path}: item is not an object'))
            continue
        key = (item.get('key') or '').strip()
        m = KEY_RE.match(key)
        if not m:
            errors.append(('part', f'{path}: bad key {key!r} (want "word|sense_index")'))
            continue
        if key in result:
            errors.append(('part', f'{path}: duplicate key {key}'))
            continue
        if key not in expected:
            errors.append(('part', f'{path}: key {key} is not in batch_input'))
            continue
        word, index, sense = expected[key]
        needed = max(1, min(3, len(sense.get('context_labels') or [])))
        examples = item.get('examples')
        review = (item.get('review') or '').strip()
        if (not isinstance(examples, list) or not examples) and review:
            flags[key] = review
            continue
        if not isinstance(examples, list) or not examples:
            errors.append((key, f'{path}: no examples list for {key}'))
            continue
        cleaned = []
        for ei, ex in enumerate(examples):
            if not isinstance(ex, dict):
                errors.append((key, f'{path}: example #{ei} is not an object'))
                continue
            ex = {k: ex.get(k) for k in ('sentence', 'blank_sentence', 'answer',
                                         'accepted_answers')}
            ex['accepted_answers'] = ex.get('accepted_answers') or []
            for msg in validate_example(ex, word):
                errors.append((key, f'{path}: example #{ei}: {msg}'))
            for msg in validate_example_quality(ex):
                errors.append((key, f'{path}: example #{ei}: {msg}'))
            cleaned.append(ex)
        if not cleaned:
            continue
        if len(cleaned) < needed:
            warnings.append((key, f'{key}: {len(cleaned)} example(s), target {needed}'))
        result[key] = cleaned
    return result, flags


def merge_batch(batch, input_path, parts_dir, output_dir, check_only=False):
    input_data = load_json(input_path)
    expected = expected_keys(input_data)
    errors, warnings = [], []

    part_files = sorted((parts_dir / f'batch_{batch:02d}').glob('chunk_*.json')) \
        if (parts_dir / f'batch_{batch:02d}').is_dir() else []

    collected, flags = {}, {}
    for path in part_files:
        try:
            part = load_json(path)
        except Exception as exc:  # noqa: BLE001 - report and keep going
            errors.append(('part', f'{path}: invalid JSON: {exc}'))
            continue
        part_examples, part_flags = validate_part(part, path, expected, batch, errors, warnings)
        for key, examples in part_examples.items():
            if key in collected:
                errors.append((key, f'{path}: key {key} already provided by another chunk'))
            else:
                collected[key] = examples
        for key, reason in part_flags.items():
            if key in flags:
                errors.append((key, f'{path}: key {key} flagged twice'))
            else:
                flags[key] = reason

    missing = [k for k in expected if k not in collected and k not in flags]
    for key in missing:
        errors.append((key, 'missing: no part file provided examples for this sense'))

    # one sentence may not illustrate two senses of the same word
    seen = {}
    for key, examples in collected.items():
        word = expected[key][0]
        for ex in examples:
            sent = (ex.get('sentence') or '').strip().lower()
            if not sent:
                continue
            if (word, sent) in seen:
                errors.append((key, f'same sentence used for {seen[(word, sent)]} and {key}'))
            else:
                seen[(word, sent)] = key

    stats = {
        'expected_senses': len(expected),
        'covered_senses': len(collected),
        'flagged_senses': len(flags),
        'examples': sum(len(e) for e in collected.values()),
        'part_files': len(part_files),
    }

    print(f"batch {batch:02d}: {stats['covered_senses']}/{stats['expected_senses']} senses, "
          f"{stats['examples']} examples, {stats['flagged_senses']} flagged, "
          f"{stats['part_files']} part file(s), errors={len(errors)} warnings={len(warnings)}")
    for key, msg in errors[:MAX_PRINTED_ERRORS]:
        print(f"  ERROR {msg}")
    if len(errors) > MAX_PRINTED_ERRORS:
        print(f'  ... {len(errors) - MAX_PRINTED_ERRORS} more error(s)')
    for key, msg in warnings[:10]:
        print(f'  warn  {msg}')
    if len(warnings) > 10:
        print(f'  ... {len(warnings) - 10} more warning(s)')

    if errors:
        print(f'batch {batch:02d}: NOT written (fix the errors above)')
        return 1

    # assemble: batch_input is copied verbatim, only `examples` is attached
    out = json.loads(json.dumps(input_data))  # deep copy, preserves key order
    for w in out.get('words') or []:
        name = (w.get('word') or '').strip()
        for index, sense in enumerate(w.get('senses') or []):
            key = f'{name}|{index}'
            sense['examples'] = collected.get(key, [])
            for msg in validate_context_labels(sense.get('context_labels')):
                print(f'  warn  {name}|{index}: {msg}')

    if check_only:
        print(f'batch {batch:02d}: check passed (output not written, --check)')
        return 0

    flag_entries = [
        {'batch': batch, 'key': key, 'word': expected[key][0],
         'meaning_vi': expected[key][2].get('meaning_vi'), 'reason': reason}
        for key, reason in sorted(flags.items())
    ]
    update_review_flags(REVIEW_FLAGS, batch, flag_entries)

    output_dir.mkdir(parents=True, exist_ok=True)
    target = output_dir / input_path.name
    tmp = target.with_suffix('.json.tmp')
    tmp.write_text(json.dumps(out, ensure_ascii=False, indent=1), encoding='utf-8')
    os.replace(tmp, target)
    print(f'batch {batch:02d}: wrote {target}')
    return 0


def update_review_flags(path, batch, entries):
    """Replace this batch's entries in review_flags.json (other batches are kept)."""
    data = {'flags': []}
    if path.exists():
        try:
            data = load_json(path)
        except Exception:  # noqa: BLE001 - a corrupt scratch file must not block a merge
            data = {'flags': []}
    data.setdefault('flags', [])
    data['flags'] = [f for f in data['flags'] if f.get('batch') != batch] + entries
    data['generated_at'] = datetime.now(timezone.utc).isoformat()
    path.write_text(json.dumps(data, ensure_ascii=False, indent=1), encoding='utf-8')


def find_chunk_input(batch, chunk, gen_dir):
    path = gen_dir / f'batch_{batch:02d}' / f'chunk_{chunk:02d}.json'
    if path.exists():
        return path
    # fall back to whatever chunk numbering exists
    candidates = sorted((gen_dir / f'batch_{batch:02d}').glob('chunk_*.json'))
    for cand in candidates:
        m = CHUNK_FILE_RE.match(cand.name)
        if m and int(m.group(1)) == chunk:
            return cand
    return None


def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument('--batches', default='', help='e.g. "67", "41-67" (default: all)')
    ap.add_argument('--input-dir', default='batch_input')
    ap.add_argument('--parts-dir', default='gen_parts')
    ap.add_argument('--output-dir', default='batch_output')
    ap.add_argument('--gen-dir', default='gen_input', help='chunk dir, used to resolve --part')
    ap.add_argument('--part', default='', help='validate one part file, e.g. gen_parts/batch_67/chunk_01.json')
    ap.add_argument('--check', action='store_true', help='validate everything but do not write output')
    args = ap.parse_args(argv)

    if args.part:
        part_path = Path(args.part)
        m = re.search(r'batch_(\d+)', part_path.parent.name)
        c = CHUNK_FILE_RE.match(part_path.name)
        if not (m and c):
            print(f'error: cannot infer batch/chunk from {part_path}')
            return 2
        batch, chunk = int(m.group(1)), int(c.group(1))
        input_path = Path(args.input_dir) / f'batch_{batch:02d}.json'
        if not input_path.exists():
            print(f'error: missing {input_path}')
            return 2
        expected = expected_keys(load_json(input_path))
        errors, warnings = [], []
        try:
            part = load_json(part_path)
        except Exception as exc:  # noqa: BLE001
            print(f'error: {part_path}: invalid JSON: {exc}')
            return 1
        collected, flags = validate_part(part, part_path, expected, batch, errors, warnings)
        print(f'{part_path}: keys={len(collected)} flagged={len(flags)} '
              f'errors={len(errors)} warnings={len(warnings)}')
        for _, msg in errors:
            print(f'  ERROR {msg}')
        for _, msg in warnings:
            print(f'  warn  {msg}')
        return 1 if errors else 0

    in_dir = Path(args.input_dir)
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

    failed = 0
    for batch in batches:
        failed += merge_batch(batch, available[batch], Path(args.parts_dir),
                              Path(args.output_dir), check_only=args.check)
    if failed:
        print(f'FAIL: {failed} batch(es) have errors')
    return 1 if failed else 0


if __name__ == '__main__':
    sys.exit(main())
