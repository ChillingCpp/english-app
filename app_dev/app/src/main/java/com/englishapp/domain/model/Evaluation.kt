package com.englishapp.domain.model

/**
 * The full set of answers accepted for one card (Spec §12).
 *
 * [accepted] are the alternate forms of *this* example's answer (`accepted_answers`), so they only
 * apply to a cloze. [synonyms] / [candidateSynonyms] are meaning-level synonyms of the headword
 * (`sense_aliases`), split by the `verified` flag so the app can gate the unverified tier.
 */
data class AnswerSet(
    val primary: String,
    val accepted: List<String> = emptyList(),
    val synonyms: List<String> = emptyList(),
    val candidateSynonyms: List<String> = emptyList()
)

/** Which part of the [AnswerSet] produced a match — recorded for auditing, never shown as a hint. */
enum class MatchSource {
    PRIMARY,
    ACCEPTED,
    SYNONYM,
    CANDIDATE_SYNONYM
}

sealed interface AnswerOutcome {
    data class Correct(val matchedAnswer: String, val source: MatchSource) : AnswerOutcome
    data object Incorrect : AnswerOutcome
}

/** The four flashcard buttons (Spec §10, decided 2026-12-14). */
enum class Rating {
    AGAIN,
    HARD,
    GOOD,
    EASY
}

/**
 * Derives a [Rating] from speed for typed answers (Spec §13).
 *
 * Absolute millisecond thresholds, deliberately documented constants: the first valid retrieval is
 * the primary speed metric. A self-reported flashcard passes its rating in directly instead.
 */
object RatingPolicy {
    const val EASY_MS = 1_500L
    const val GOOD_MS = 5_000L

    fun fromTiming(isCorrect: Boolean, retrievalTimeMs: Long?): Rating = when {
        !isCorrect -> Rating.AGAIN
        retrievalTimeMs == null -> Rating.GOOD
        retrievalTimeMs <= EASY_MS -> Rating.EASY
        retrievalTimeMs <= GOOD_MS -> Rating.GOOD
        else -> Rating.HARD
    }
}
