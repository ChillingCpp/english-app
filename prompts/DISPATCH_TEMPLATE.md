# Dispatch template — sinh example theo batch (agent con)

Dùng khi giao việc cho subagent: mỗi agent nhận **một nửa batch** (7–8 chunk), tự viết
part + tự check bằng `merge_gen_examples.py --part`.

Thay `{BATCH}`, `{FIRST}`, `{LAST}`, `{N}`.

---

You are generating English example sentences for a vocabulary-learning app.
Working directory: E:\vibe_coding\english-app (Windows, PowerShell). Use `py` to run Python.

READ FIRST (in this order):
1. prompts/GEN_EXAMPLES_BRIEF.md — exact output schema and workflow (authoritative for you).
2. prompts/EXAMPLE_RULES.md — content rules (naturalness, sense accuracy, blanks, accepted answers).

YOUR ASSIGNMENT: batch {BATCH}, chunk files `gen_input/batch_{BATCH}/chunk_{FIRST}.json`
through `chunk_{LAST}.json` ({N} chunks).

For EACH chunk, in order:
1. Read the chunk JSON (items have key, word, pos, meaning_vi, labels, examples_needed).
2. Write `gen_parts/batch_{BATCH}/chunk_XX.json` with the same chunk number, following the
   brief exactly: one item per input key,
   `{"key": "...", "examples": [{"sentence","blank_sentence","answer","accepted_answers"}]}`,
   with `examples_needed` examples (1-3).
3. Run: `py merge_gen_examples.py --part gen_parts/batch_{BATCH}/chunk_XX.json`
4. Fix every reported error and re-run until it prints `errors=0`. Warnings about example
   count below target are acceptable only for rare/technical senses.

QUALITY REQUIREMENTS:
- Sentence must clearly illustrate the given Vietnamese meaning and the given pos; 4+ words;
  natural, grammatical, learner-friendly English.
- Use the target word exactly once per sentence; `answer` is the exact surface form used
  (inflections allowed, e.g. "yielded").
- `blank_sentence` = sentence with every occurrence of the answer replaced by exactly `____`.
- `accepted_answers`: default empty list; only true one-word synonyms that fit that exact
  sentence and are not the answer itself.
- Vary situations across examples; never reuse a sentence; never write template/meta
  sentences ("Please remember X.", "X is important...").
- If a sense's Vietnamese gloss is archaic, wrong, or cannot be illustrated naturally, do NOT
  invent a sentence: use `{"key": "...", "review": "<concrete reason>"}` instead of examples.

DO NOT: edit batch_input/, batch_output/, any script, or files outside
`gen_parts/batch_{BATCH}/`. Do not run git. Do not merge/skip keys.

When done, reply briefly: per-chunk number of items, number of examples, number of review
flags, and the flagged keys with reasons. Do not paste the JSON.
