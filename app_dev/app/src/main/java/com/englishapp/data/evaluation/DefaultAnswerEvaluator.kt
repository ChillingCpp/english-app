package com.englishapp.data.evaluation

import com.englishapp.domain.model.AnswerOutcome
import com.englishapp.domain.model.AnswerSet
import com.englishapp.domain.model.MatchSource
import com.englishapp.domain.service.AnswerEvaluatorService
import java.text.Normalizer

/**
 * Exact-match evaluator (Spec §11–12).
 *
 * Normalisation lowercases and collapses whitespace but **never strips diacritics**: Vietnamese
 * glosses differ only by them. The unverified `sense_aliases` tier is off by default because only
 * ~94% of those candidates were audited — turn it on with [acceptCandidateSynonyms] once you are
 * comfortable with that trade-off.
 */
class DefaultAnswerEvaluator(
    private val acceptCandidateSynonyms: Boolean = false
) : AnswerEvaluatorService {

    override fun normalize(input: String): String =
        Normalizer.normalize(input, Normalizer.Form.NFC)
            .lowercase()
            .replace(WHITESPACE, " ")
            .trim()

    override fun evaluate(
        expected: AnswerSet,
        userAnswer: String,
        allowSynonyms: Boolean
    ): AnswerOutcome {
        val answer = normalize(userAnswer)
        if (answer.isEmpty()) return AnswerOutcome.Incorrect

        val primary = normalize(expected.primary)
        if (answer == primary) return matched(expected.primary, MatchSource.PRIMARY)

        expected.accepted.firstOrNull { normalize(it) == answer }
            ?.let { return matched(it, MatchSource.ACCEPTED) }

        if (!allowSynonyms) return AnswerOutcome.Incorrect

        expected.synonyms.firstOrNull { normalize(it) == answer }
            ?.let { return matched(it, MatchSource.SYNONYM) }

        if (acceptCandidateSynonyms) {
            expected.candidateSynonyms.firstOrNull { normalize(it) == answer }
                ?.let { return matched(it, MatchSource.CANDIDATE_SYNONYM) }
        }
        return AnswerOutcome.Incorrect
    }

    private fun matched(answer: String, source: MatchSource) =
        AnswerOutcome.Correct(answer, source)

    private companion object {
        val WHITESPACE = Regex("[\\s\\u00A0]+")
    }
}
