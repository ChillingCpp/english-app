# -*- coding: utf-8 -*-
"""Shared rules for validating batch JSON (examples, blanks, context labels).

Single source of truth:
- `import_to_db.py` uses `validate_example` to decide what to import and when to set
  `words.status = 'needs_review'`.
- `validate_batches.py` uses the same rules plus stricter quality checks, so a batch can
  be audited *before* a DB rebuild.

Error strings are part of the pipeline contract (they end up in reports and docs);
keep the wording stable unless you update both callers.
"""
import re

# A blank marker is 2+ underscores; the legacy spec also allowed "( . . . )".
BLANK_RE = re.compile(r'_{2,}|\(\s*\.\s*\.\s*\.\s*\)')
MID_WORD_BLANK_RE = re.compile(r'[A-Za-z]_{2,}|_{2,}[A-Za-z]')
LABEL_RE = re.compile(r'^[a-z][a-z\s\-]*$')
LABEL_MAX_LEN = 30

MIN_SENTENCE_WORDS = 4

# Fake template sentences used to fill batch_output before the rework
# (see docs/PROJECT_STATUS_AND_HANDOFF.md). Any hit means the batch is not real content.
BANNED_SENTENCE_PATTERNS = tuple(re.compile(p, re.IGNORECASE) for p in (
    r'^Please remember\b',
    r'^Studying .+ helps learning\.?$',
    r'^Meeting friends through\b',
    r'^Regular exercise helps .+ good health\.?$',
    r'^Plants and\b',
    r'^Research on\b',
    r'is important for career success\.?$',
    r'^Managing .+ is important\.?$',
    r'is needed for trips\.?$',
    r'affects family life\.?$',
    r'is useful at home\.?$',
))

# Fields that must be copied verbatim from batch_input (agents may only add `examples`).
WORD_FIELDS = ('pronunciation', 'cefr', 'part_of_speech')
SENSE_FIELDS = ('meaning_vi', 'pos', 'source', 'context_labels')


def headword_pattern(answer):
    """Whole-word, case-insensitive matcher for `answer`."""
    return re.compile(r'(?<!\w)' + re.escape(answer) + r'(?!\w)', re.IGNORECASE)


def clean_headword(word):
    """'wind1' -> 'wind', 'can2' -> 'can' (sense suffixes must never leak into content)."""
    return re.sub(r'\d+$', '', word or '')


def has_trailing_sense_digit(text):
    text = (text or '').strip()
    return bool(re.search(r'\d+$', text)) and not text.isdigit()


def validate_example(ex, word=None):
    """Blocking example errors returned by the importer ([] = valid).

    `word` is accepted for call-site symmetry; the rules are sentence-local.
    """
    errs = []
    sent = (ex.get('sentence') or '').strip()
    blank = (ex.get('blank_sentence') or '').strip()
    ans = (ex.get('answer') or '').strip()
    if not sent:
        errs.append('empty sentence')
    if not blank:
        errs.append('empty blank_sentence')
    if not ans:
        errs.append('empty answer')
    if ans and re.search(r'\d+$', ans) and not re.match(r'^\d+$', ans):
        errs.append('answer contains trailing sense digit')
    if sent and ans and not headword_pattern(ans).search(sent):
        errs.append('answer not found as whole word in sentence')
    if blank:
        blanks = BLANK_RE.findall(blank)
        if not blanks:
            errs.append('blank_sentence has no blank marker')
        elif len(blanks) > 1:
            errs.append('blank_sentence has multiple blanks')
        if MID_WORD_BLANK_RE.search(blank):
            errs.append('blank_sentence has mid-word blank corruption')
    if blank and ans and headword_pattern(ans).search(blank):
        errs.append('answer leaked into blank_sentence')
    for alt in ex.get('accepted_answers') or []:
        if not str(alt).strip():
            errs.append('empty accepted_answer')
        elif str(alt).strip().lower() == ans.lower():
            errs.append('accepted_answer duplicates primary answer')
    return errs


def validate_example_quality(ex):
    """Extra checks the importer does not enforce but a release build requires."""
    errs = []
    sent = (ex.get('sentence') or '').strip()
    blank = (ex.get('blank_sentence') or '').strip()
    ans = (ex.get('answer') or '').strip()

    if sent and len(sent.split()) < MIN_SENTENCE_WORDS:
        errs.append(f'sentence shorter than {MIN_SENTENCE_WORDS} words')
    if '____' in sent:
        errs.append('sentence contains a blank marker')
    for pat in BANNED_SENTENCE_PATTERNS:
        if sent and pat.search(sent):
            errs.append(f'banned template sentence ({pat.pattern})')
            break

    if blank:
        markers = blank.count('____')
        if markers != 1:
            errs.append(f'blank_sentence must contain exactly one "____" (found {markers})')
        if sent and ans and markers == 1 and blank.replace('____', ans).lower() != sent.lower():
            errs.append('replacing ____ with answer does not restore sentence')

    seen = set()
    for alt in ex.get('accepted_answers') or []:
        a = str(alt).strip()
        if not a:
            continue
        if has_trailing_sense_digit(a):
            errs.append(f'accepted_answer has trailing sense digit "{a}"')
        low = a.lower()
        if low in seen:
            errs.append(f'duplicate accepted_answer "{a}"')
        seen.add(low)
    return errs


def validate_context_labels(labels):
    """Errors for a sense's `context_labels` (stricter than the importer's loop)."""
    errs = []
    if not labels:
        return ['sense has no context_labels']
    seen = set()
    for lab in labels:
        low = str(lab).strip().lower()
        if not low:
            errs.append('empty context_label')
            continue
        if len(low) > LABEL_MAX_LEN or not LABEL_RE.match(low):
            errs.append(f'invalid context_label "{low}"')
        if low in seen:
            errs.append(f'duplicate context_label "{low}"')
        seen.add(low)
    return errs
