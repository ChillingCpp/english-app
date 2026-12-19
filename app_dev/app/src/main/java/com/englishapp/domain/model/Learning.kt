package com.englishapp.domain.model

/**
 * One prompt/answer mode. Progress is tracked per (sense, reviewType) so mastering one sense of
 * "bank" never implies the others (Spec §7, §10).
 */
enum class ReviewType {
    FLASHCARD,
    EN_VI,
    VI_EN,
    CONTEXT_EN,
    GRAMMAR;

    /** Wire form stored in `learning.db`: `flashcard | en_vi | vi_en | context_en | grammar`. */
    val wire: String get() = name.lowercase()

    companion object {
        fun fromWire(value: String): ReviewType =
            entries.firstOrNull { it.wire == value.lowercase() }
                ?: throw IllegalArgumentException("unknown review_type: $value")
    }
}

/** SM-2 phase of a (sense, reviewType) pair (Spec §7). */
enum class LearningStatus {
    NEW,
    LEARNING,
    REVIEW,
    RELEARNING;

    val wire: String get() = name.lowercase()

    companion object {
        fun fromWire(value: String): LearningStatus =
            entries.firstOrNull { it.wire == value.lowercase() }
                ?: throw IllegalArgumentException("unknown status: $value")
    }
}

/**
 * SRS state for one (sense, reviewType). Rows are created lazily: a "new" item simply has no row
 * yet, so nothing is bulk-seeded at install (Spec §7).
 */
data class LearningState(
    val id: Long = 0,
    val senseId: Long,
    val reviewType: ReviewType,
    val status: LearningStatus = LearningStatus.NEW,
    val dueAt: Long,
    val intervalDays: Double = 0.0,
    val easeFactor: Double = 2.5,
    val repetitions: Int = 0,
    val lapses: Int = 0,
    val lastReviewAt: Long? = null,
    val createdAt: Long,
    val updatedAt: Long
)

/** One answered card. Append-only: never updated or deleted (Spec §17). */
data class ReviewRecord(
    val id: Long = 0,
    val senseId: Long,
    val exampleId: Long? = null,
    val reviewType: ReviewType,
    val presentedAt: Long,
    val answeredAt: Long,
    val retrievalTimeMs: Long? = null,
    val firstAttemptTimeMs: Long? = null,
    val userAnswer: String? = null,
    val normalizedAnswer: String? = null,
    val isCorrect: Boolean,
    val matchedAnswer: String? = null,
    val attemptCount: Int = 1,
    val validRetrievalCount: Int? = null
)
