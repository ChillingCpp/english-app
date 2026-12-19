package com.englishapp.domain.model

/**
 * What the UI puts on the card. [promptText] is already the string to render; [reviewType] tells
 * the UI whether the input is free text or a self-report and how to lay the card out (Spec §10).
 */
data class ReviewItem(
    val senseId: Long,
    val wordId: Long,
    val word: String,
    val meaningVi: String,
    val reviewType: ReviewType,
    val isNew: Boolean,
    val promptText: String,
    val answer: AnswerSet,
    val exampleId: Long? = null,
    /** Part of speech of the studied sense, as stored in the dictionary (may be absent). */
    val partOfSpeech: String? = null,
    /** A full example sentence for the sense, shown on the answer panel. */
    val exampleSentence: String? = null
)

/** Session caps (Spec §18). There is no global fixed daily cap — the caller decides. */
data class QueueConfig(
    val reviewType: ReviewType = ReviewType.FLASHCARD,
    val dueLimit: Int = 37,
    val newLimit: Int = 15
)

/** ViewModels own input, so they measure the timings and pass them in (Spec §13–14). */
data class ReviewSubmission(
    val presentedAt: Long,
    val answeredAt: Long,
    val userAnswer: String? = null,
    val attemptCount: Int = 1,
    val firstAttemptTimeMs: Long? = null,
    /** Flashcard self-report; null for typed modes, which derive the rating from speed. */
    val selfRating: Rating? = null,
    /** Set when the card belongs to a lesson; the submission then updates lesson progress. */
    val lessonKey: LessonKey? = null
)

data class ReviewOutcome(
    val isCorrect: Boolean,
    val matchedAnswer: String?,
    val rating: Rating,
    val state: LearningState,
    val historyId: Long
)
