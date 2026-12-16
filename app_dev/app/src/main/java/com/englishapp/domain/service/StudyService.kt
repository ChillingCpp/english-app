package com.englishapp.domain.service

import com.englishapp.domain.model.Lesson
import com.englishapp.domain.model.ReviewItem
import com.englishapp.domain.model.ReviewType

/**
 * Builds lessons out of the dictionary's (context, CEFR) buckets.
 *
 * Lessons are derived on every call from the ordered sense list, so the same
 * context + level always yields the same lesson boundaries. Word order inside a
 * lesson is shuffled on each start, which is what makes a re-study feel new.
 */
interface StudyService {

    /** All lessons for one context at one CEFR level, in dictionary order. */
    suspend fun lessons(contextId: Long, cefr: String): List<Lesson>

    /** How many senses sit under each CEFR level for [contextId]. */
    suspend fun levelCounts(contextId: Long): Map<String, Int>

    /**
     * Cards for one lesson, shuffled. Returns an empty list when the lesson is
     * empty or (for CONTEXT_EN) no sense has a usable cloze sentence.
     */
    suspend fun startLesson(
        contextId: Long,
        cefr: String,
        lessonIndex: Int,
        reviewType: ReviewType
    ): List<ReviewItem>
}
