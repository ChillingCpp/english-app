package com.englishapp.data.study

import com.englishapp.domain.model.Lesson
import com.englishapp.domain.model.LessonKey
import com.englishapp.domain.model.LessonSession
import com.englishapp.domain.model.ReviewType
import com.englishapp.domain.model.lessonsFrom
import com.englishapp.domain.repository.DictionaryRepository
import com.englishapp.domain.repository.LearningRepository
import com.englishapp.domain.service.ReviewService
import com.englishapp.domain.service.StudyService

/**
 * Cuts lessons out of the dictionary's (context, CEFR) buckets.
 *
 * Lesson boundaries are re-derived from the ordered sense list on every call, so re-opening
 * a level always shows the same lessons. What *is* persisted is which words of a lesson were
 * already studied: a lesson left half-way resumes with the remaining words, and "Học lại"
 * clears that record so the lesson starts from the beginning in a new order.
 */
class DefaultStudyService(
    private val dictionary: DictionaryRepository,
    private val review: ReviewService,
    private val learning: LearningRepository
) : StudyService {

    override suspend fun lessons(contextId: Long, cefr: String): List<Lesson> =
        lessonsFrom(dictionary.sensesByContextAndLevel(contextId, cefr))

    override suspend fun levelCounts(contextId: Long): Map<String, Int> =
        dictionary.levelCountsForContext(contextId)

    override suspend fun lessonProgress(
        contextId: Long,
        cefr: String,
        reviewType: ReviewType
    ): Map<Int, Set<Long>> =
        learning.lessonProgress(contextId, cefr, reviewType)

    override suspend fun resetLesson(key: LessonKey) {
        learning.clearLessonProgress(key)
    }

    override suspend fun startLesson(key: LessonKey): LessonSession {
        val lesson = lessons(key.contextId, key.cefr).getOrNull(key.lessonIndex)
            ?: return LessonSession(key, emptyList(), totalCount = 0, completedCount = 0)
        val studied = learning.lessonProgress(key.contextId, key.cefr, key.reviewType)[key.lessonIndex]
            .orEmpty()
        val remaining = lesson.senses.filterNot { it.senseId in studied }
        return LessonSession(
            key = key,
            cards = review.itemsFor(remaining.shuffled(), key.reviewType, isNew = true),
            totalCount = lesson.senses.size,
            completedCount = lesson.senses.count { it.senseId in studied }
        )
    }
}
