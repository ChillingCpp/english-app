# -*- coding: utf-8 -*-
"""Validate batch_output/batch_XX.json against batch_input/batch_XX.json + import rules.

Checks (blocking = exit code 1):
- every batch_input word/sense is present, in order, with pronunciation / cefr /
  part_of_speech / meaning_vi / pos / source / context_labels copied verbatim
- sense count matches batch_input (no silent sense merging/splitting)
- every sense has >= 1 example and every example passes import_to_db's rules
- quality: sentence >= 4 words, no banned template sentence, exactly one "____",
  "____" replaced by the answer restores the sentence, answer is not leaked,
  accepted_answers are clean and deduplicated
- no duplicate sentence inside the same word

Warnings (do not fail the run):
- the same sentence reused across different words (a real content smell, reported
  once per collision)

Usage:
  py validate_batches.py                      # every batch found in batch_input/
  py validate_batches.py --batches 41-67      # only the pending range
  py validate_batches.py --batches 39,40 --details 5
  py validate_batches.py --input-dir batch_input --report validation_report.json

Exit codes: 0 = clean, 1 = blocking errors, 2 = setup problem (no input files).
"""
import argparse
import io
import json
import re
import sys
from collections import Counter
from datetime import datetime, timezone
from pathlib import Path

from batch_validation import (
    SENSE_FIELDS,
    WORD_FIELDS,
    validate_context_labels,
    validate_example,
    validate_example_quality,
)

if hasattr(sys.stdout, 'buffer'):
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

BATCH_FILE_RE = re.compile(r'^batch_(\d+)\.json$')
MAX_ERRORS_PER_BATCH = 300  # keep the JSON report readable for legacy batches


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


def quality_code(message):
    if message.startswith('sentence shorter'):
        return 'sentence_too_short'
    if message.startswith('banned template'):
        return 'banned_template'
    if message.startswith('blank_sentence must'):
        return 'blank_marker_count'
    if message.startswith('replacing ____'):
        return 'blank_restore'
    if message.startswith('duplicate accepted_answer'):
        return 'accepted_answer_duplicate'
    if message.startswith('accepted_answer'):
        return 'accepted_answer_dirty'
    if message.startswith('sentence contains'):
        return 'sentence_contains_blank'
    return 'quality'


def compare_batch(batch, input_path, output_path, flagged=()):
    """Return a result dict for one batch. Never raises for bad content."""
    errors, warnings = [], []
    stats = {'input_words': 0, 'output_words': 0, 'input_senses': 0,
             'output_senses': 0, 'examples': 0}

    def add(bucket, code, message, word=None, sense_index=None, example_index=None):
        entry = {'code': code, 'message': message}
        if word is not None:
            entry['word'] = word
        if sense_index is not None:
            entry['sense_index'] = sense_index
        if example_index is not None:
            entry['example_index'] = example_index
        bucket.append(entry)

    result = {'batch': batch, 'input': input_path.name, 'output': None,
              'stats': stats, 'errors': errors, 'warnings': warnings,
              'error_count': 0, 'warning_count': 0, 'truncated': 0}

    # ---- input ----
    try:
        src_data = load_json(input_path)
    except Exception as exc:  # noqa: BLE001 - report, never crash a sweep
        add(errors, 'input_load', f'cannot read input: {exc}')
        return result
    src_words = src_data.get('words') or []
    stats['input_words'] = len(src_words)
    src_map = {}
    for w in src_words:
        name = (w.get('word') or '').strip()
        if not name:
            add(errors, 'input_word_missing', 'input word entry has no "word"')
            continue
        if name in src_map:
            add(errors, 'input_word_duplicate', 'input contains the word twice', word=name)
            continue
        src_map[name] = w
    stats['input_senses'] = sum(len(w.get('senses') or []) for w in src_words)

    # ---- output presence ----
    if not output_path.exists():
        add(errors, 'output_missing', f'no {output_path} - batch not generated yet')
        _finish(result, errors, warnings)
        return result
    result['output'] = output_path.name
    try:
        out_data = load_json(output_path)
    except Exception as exc:  # noqa: BLE001
        add(errors, 'output_load', f'cannot parse output JSON: {exc}')
        _finish(result, errors, warnings)
        return result

    if out_data.get('batch') != batch:
        add(errors, 'batch_number', f"expected batch {batch}, found {out_data.get('batch')!r}")

    out_words = out_data.get('words') or []
    stats['output_words'] = len(out_words)
    out_map = {}
    for w in out_words:
        name = (w.get('word') or '').strip()
        if not name:
            add(errors, 'output_word_missing', 'output word entry has no "word"')
            continue
        if name in out_map:
            add(errors, 'word_duplicate', 'word appears twice in output', word=name)
            continue
        out_map[name] = w

    for name in src_map:
        if name not in out_map:
            add(errors, 'word_missing', 'word from batch_input is missing in output', word=name)
    for name in out_map:
        if name not in src_map:
            add(errors, 'word_extra', 'word in output does not exist in batch_input', word=name)

    in_order = [n for n in src_map if n in out_map]
    out_order = [(w.get('word') or '').strip() for w in out_words
                 if (w.get('word') or '').strip() in src_map]
    if in_order != out_order:
        add(errors, 'word_order', 'words are not in batch_input order')

    # ---- per word / sense / example ----
    for name in in_order:
        sw, ow = src_map[name], out_map[name]
        for field in WORD_FIELDS:
            if ow.get(field) != sw.get(field):
                add(errors, f'field_drift:{field}',
                    f'{field} differs from batch_input', word=name)
        src_senses = sw.get('senses') or []
        out_senses = ow.get('senses') or []
        if not out_senses:
            add(errors, 'word_no_senses', 'word has no senses in output', word=name)
            continue
        if len(out_senses) != len(src_senses):
            add(errors, 'sense_count',
                f'input has {len(src_senses)} senses, output has {len(out_senses)}',
                word=name)

        seen_sentences = set()
        for si in range(min(len(src_senses), len(out_senses))):
            ss, os_ = src_senses[si], out_senses[si]
            for field in SENSE_FIELDS:
                if field == 'context_labels':
                    if set(os_.get(field) or []) != set(ss.get(field) or []):
                        add(errors, f'sense_drift:{field}',
                            'context_labels differ from batch_input', word=name, sense_index=si)
                elif os_.get(field) != ss.get(field):
                    add(errors, f'sense_drift:{field}',
                        f'{field} differs from batch_input', word=name, sense_index=si)
            for msg in validate_context_labels(os_.get('context_labels')):
                add(errors, 'context_label', msg, word=name, sense_index=si)

            examples = os_.get('examples') or []
            stats['output_senses'] += 1
            if not examples:
                key = f'{name}|{si}'
                if (batch, key) in flagged:
                    warnings.append({'code': 'sense_flagged', 'word': name,
                                     'sense_index': si,
                                     'message': 'no examples (flagged for review)'})
                else:
                    add(errors, 'sense_no_examples', 'sense has no examples',
                        word=name, sense_index=si)
                continue
            for ei, ex in enumerate(examples):
                stats['examples'] += 1
                for msg in validate_example(ex, name):
                    add(errors, 'example_import_rule', msg, word=name,
                        sense_index=si, example_index=ei)
                for msg in validate_example_quality(ex):
                    add(errors, quality_code(msg), msg, word=name,
                        sense_index=si, example_index=ei)
                sent = (ex.get('sentence') or '').strip().lower()
                if sent:
                    if sent in seen_sentences:
                        add(errors, 'duplicate_sentence_in_word',
                            'same sentence used twice for this word',
                            word=name, sense_index=si, example_index=ei)
                    seen_sentences.add(sent)

    _finish(result, errors, warnings)
    return result


def _finish(result, errors, warnings):
    result['error_codes'] = dict(Counter(e['code'] for e in errors))
    if len(errors) > MAX_ERRORS_PER_BATCH:
        result['truncated'] = len(errors) - MAX_ERRORS_PER_BATCH
        del errors[MAX_ERRORS_PER_BATCH:]
    result['error_count'] = (result['truncated'] or 0) + len(errors)
    result['warning_count'] = len(warnings)


def cross_word_duplicates(results, sentence_owners):
    """Warn when one sentence is reused for different words."""
    by_sentence = {}
    for batch, name, sentence, answer in sentence_owners:
        by_sentence.setdefault(sentence, []).append((batch, name, answer))
    seen_pairs = set()
    for sentence, owners in by_sentence.items():
        words = {(b, n) for b, n, _ in owners}
        if len(words) < 2:
            continue
        for batch, name, _ in owners:
            for other_batch, other_name in words:
                if (batch, name) == (other_batch, other_name):
                    continue
                pair = (name, other_name)
                if pair in seen_pairs:
                    continue
                seen_pairs.add(pair)
                results[batch]['warnings'].append({
                    'code': 'duplicate_sentence_cross_word',
                    'message': f'sentence also used for "{other_name}"',
                    'word': name,
                })
                results[batch]['warning_count'] += 1


def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument('--input-dir', default='batch_input')
    ap.add_argument('--output-dir', default='batch_output')
    ap.add_argument('--batches', default='', help='e.g. "41-67" or "39,40" (default: all)')
    ap.add_argument('--report', default='validation_report.json',
                    help='JSON report path (default: validation_report.json)')
    ap.add_argument('--no-report', action='store_true')
    ap.add_argument('--details', type=int, default=0, help='print first N errors per failing batch')
    ap.add_argument('--flags', default='review_flags.json',
                    help='senses flagged in this file may have no examples (default review_flags.json)')
    ap.add_argument('--quiet', action='store_true', help='only print totals')
    args = ap.parse_args(argv)

    in_dir, out_dir = Path(args.input_dir), Path(args.output_dir)
    if not in_dir.is_dir():
        print(f'error: input dir not found: {in_dir}')
        return 2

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
        print(f'error: --batches {args.batches!r} matches no input file')
        return 2

    flagged = set()
    flag_path = Path(args.flags)
    if flag_path.exists():
        try:
            for entry in load_json(flag_path).get('flags') or []:
                flagged.add((entry.get('batch'), entry.get('key')))
        except Exception as exc:  # noqa: BLE001 - optional scratch file
            print(f'warning: cannot read {flag_path}: {exc}')
    if flagged:
        print(f'review_flags: {len(flagged)} sense(s) allowed to have no examples')

    results, sentence_owners = [], []
    code_counter = Counter()

    for batch in batches:
        input_path = available[batch]
        output_path = out_dir / input_path.name
        result = compare_batch(batch, input_path, output_path, flagged)
        results.append(result)
        code_counter.update(result['error_codes'])

        if output_path.exists():
            try:
                data = load_json(output_path)
            except Exception:  # noqa: BLE001 - already reported above
                data = None
            if data:
                for w in data.get('words') or []:
                    name = (w.get('word') or '').strip()
                    for s in w.get('senses') or []:
                        for ex in s.get('examples') or []:
                            sent = (ex.get('sentence') or '').strip().lower()
                            if sent:
                                sentence_owners.append((batch, name, sent,
                                                        (ex.get('answer') or '').strip().lower()))

    by_batch = {r['batch']: r for r in results}
    cross_word_duplicates(by_batch, sentence_owners)

    # ---- print matrix ----
    if not args.quiet:
        header = (f"{'batch':>5}  {'in_w':>4} {'out_w':>5}  {'in_s':>5} {'out_s':>5} "
                  f"{'examples':>8}  {'errors':>6} {'warns':>5}")
        print(header)
        print('-' * len(header))
        for r in results:
            st = r['stats']
            flag = '  <-- FAIL' if r['error_count'] or r['truncated'] else ''
            print(f"{r['batch']:>5}  {st['input_words']:>4} {st['output_words']:>5}  "
                  f"{st['input_senses']:>5} {st['output_senses']:>5}  {st['examples']:>8}  "
                  f"{r['error_count']:>6} {r['warning_count']:>5}{flag}")
            if args.details and r['error_count']:
                shown = 0
                for e in r['errors']:
                    if shown >= args.details:
                        break
                    loc = e.get('word', '?')
                    if 'sense_index' in e:
                        loc += f"#{e['sense_index']}"
                    if 'example_index' in e:
                        loc += f"/ex{e['example_index']}"
                    print(f"        {loc}: [{e['code']}] {e['message']}")
                    shown += 1
                if r['error_count'] > shown:
                    print(f"        ... {r['error_count'] - shown} more error(s) "
                          f"({args.report})")

    totals = {
        'batches': len(results),
        'input_words': sum(r['stats']['input_words'] for r in results),
        'output_words': sum(r['stats']['output_words'] for r in results),
        'input_senses': sum(r['stats']['input_senses'] for r in results),
        'output_senses': sum(r['stats']['output_senses'] for r in results),
        'examples': sum(r['stats']['examples'] for r in results),
        'errors': sum(r['error_count'] + r['truncated'] for r in results),
        'warnings': sum(r['warning_count'] for r in results),
        'flagged_senses': sum(1 for r in results for w in r['warnings']
                              if w.get('code') == 'sense_flagged'),
        'failing_batches': [r['batch'] for r in results if r['error_count'] or r['truncated']],
    }

    print()
    print(f"TOTAL: {totals['batches']} batch(es) | {totals['input_words']} words | "
          f"{totals['input_senses']} input senses | {totals['output_senses']} output senses | "
          f"{totals['examples']} examples")
    print(f"       errors={totals['errors']} warnings={totals['warnings']} "
          f"failing_batches={len(totals['failing_batches'])}")
    if code_counter:
        print('       top error codes: ' + ', '.join(f'{c}={n}' for c, n in code_counter.most_common(8)))
    if totals['failing_batches']:
        print('       FAIL: ' + ', '.join(f'{b:02d}' for b in totals['failing_batches']))
    else:
        print('       OK: every requested batch passed')

    if not args.no_report:
        report = {
            'generated_at': datetime.now(timezone.utc).isoformat(),
            'input_dir': str(in_dir),
            'output_dir': str(out_dir),
            'totals': totals,
            'error_codes': dict(code_counter),
            'batches': results,
        }
        Path(args.report).write_text(json.dumps(report, ensure_ascii=False, indent=1),
                                     encoding='utf-8')
        print(f'       report -> {args.report}')

    return 1 if totals['errors'] else 0


if __name__ == '__main__':
    sys.exit(main())
