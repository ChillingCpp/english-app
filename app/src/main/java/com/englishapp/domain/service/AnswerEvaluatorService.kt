package com.englishapp.domain.service

import com.englishapp.domain.model.AnswerOutcome
import com.englishapp.domain.model.AnswerSet

/**
 * Exact-match grading only — no fuzzy matching and no LLM judging (Spec §11–12).
 *
 * The accepted set is explicit, so "close enough" is never correct. Cloze answers must be checked
 * with `allowSynonyms = false`: an `accepted_answers` row describes one sentence, a `sense_aliases`
 * row describes the whole meaning, and only meaning-recall modes may use the latter.
 */
interface AnswerEvaluatorService {

    /** Trim, lowercase, collapse internal whitespace, Unicode NFC — diacritics are preserved. */
    fun normalize(input: String): String

    fun evaluate(
        expected: AnswerSet,
        userAnswer: String,
        allowSynonyms: Boolean = true
    ): AnswerOutcome
}
