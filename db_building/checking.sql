SELECT word w, senses.meaning_vi, senses.id, words.id
FROM words JOIN senses ON words.id = senses.word_id WHERE w = 'chip';

-- SELECT word w, senses.meaning_vi, senses.id, words.id
-- FROM words JOIN senses ON words.id = senses.word_id WHERE w = 'ID';


-- UPDATE entry_ref
-- SET sense_id = 165
-- WHERE word_id = 32