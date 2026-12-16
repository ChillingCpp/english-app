package com.englishapp.data.study

import com.englishapp.domain.model.Lesson
import com.englishapp.domain.model.ReviewItem
import com.englishapp.domain.model.ReviewType
import com.englishapp.domain.model.lessonsFrom
import com.englishapp.domain.repository.DictionaryRepository
import com.englishapp.domain.service.ReviewService
import com.englishapp.domain.service.StudyService

/**
 * Cuts lessons out of the dictionary's (context, CEFR) buckets.
 *
 * Nothing is persisted about a lesson: boundaries are re-derived from the ordered
 * sense list every time, so re-opening a level always shows the same lessons. Only
 * the order *inside* a lesson is shuffled, which is what makes a re-study new.
 */
class DefaultStudyService(
    private val dictionary: DictionaryRepository,
    private val review: ReviewService
) : StudyService {

    override suspend fun lessons(contextId: Long, cefr: String): List<Lesson> =
        lessonsFrom(dictionary.sensesByContextAndLevel(contextId, cefr))

    override suspend fun levelCounts(contextId: Long): Map<String, Int> =
        dictionary.levelCountsForContext(contextId)

    override suspend fun startLesson(
        contextId: Long,
        cefr: String,
        lessonIndex: Int,
        reviewType: ReviewType
    ): List<ReviewItem> {
        val lesson = lessons(contextId, cefr).getOrNull(lessonIndex) ?: return emptyList()
        return lesson.senses
            .shuffled()
            .mapNotNull { review.itemFor(it.senseId, reviewType, isNew = true, ref = it) }
    }
}
