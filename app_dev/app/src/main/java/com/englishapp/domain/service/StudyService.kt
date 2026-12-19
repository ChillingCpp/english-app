package com.englishapp.domain.service

import com.englishapp.domain.model.Lesson
import com.englishapp.domain.model.LessonKey
import com.englishapp.domain.model.LessonSession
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
     * The resumable session for one lesson: the cards still to study (already studied
     * words are skipped), the lesson size and how many words are already done.
     */
    suspend fun startLesson(key: LessonKey): LessonSession

    /** Studied sense ids per lesson index for one (context, level, mode). */
    suspend fun lessonProgress(
        contextId: Long,
        cefr: String,
        reviewType: ReviewType
    ): Map<Int, Set<Long>>

    /** Forgets the progress of one lesson so it can be studied from the start again. */
    suspend fun resetLesson(key: LessonKey)
}
