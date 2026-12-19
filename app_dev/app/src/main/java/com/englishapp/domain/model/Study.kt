package com.englishapp.domain.model

/**
 * Identifies one lesson inside a (context, CEFR) bucket and one study mode.
 *
 * The key is the identity of a lesson session: it is what progress is stored under, so
 * the same word can be studied in two different lessons (or two different modes) without
 * one overwriting the other.
 */
data class LessonKey(
    val contextId: Long,
    val cefr: String,
    val lessonIndex: Int,
    val reviewType: ReviewType
)

/**
 * A resumable lesson session.
 *
 * [cards] holds only the words that are still to study (already studied ones are
 * skipped), [totalCount] is the size of the whole lesson and [completedCount] how many
 * of its words are already done — together they drive the progress bar.
 */
data class LessonSession(
    val key: LessonKey,
    val cards: List<ReviewItem>,
    val totalCount: Int,
    val completedCount: Int
)
