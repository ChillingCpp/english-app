package com.englishapp.data.study

import com.englishapp.domain.model.AnswerOutcome
import com.englishapp.domain.model.AnswerSet
import com.englishapp.domain.model.Context
import com.englishapp.domain.model.ContextCount
import com.englishapp.domain.model.Example
import com.englishapp.domain.model.LearningState
import com.englishapp.domain.model.LessonKey
import com.englishapp.domain.model.QueueConfig
import com.englishapp.domain.model.QueueSeedCounts
import com.englishapp.domain.model.Rating
import com.englishapp.domain.model.ReviewItem
import com.englishapp.domain.model.ReviewOutcome
import com.englishapp.domain.model.ReviewRecord
import com.englishapp.domain.model.ReviewSubmission
import com.englishapp.domain.model.ReviewType
import com.englishapp.domain.model.SenseAlias
import com.englishapp.domain.model.SenseRef
import com.englishapp.domain.model.SenseRelation
import com.englishapp.domain.model.Word
import com.englishapp.domain.model.WordSummary
import com.englishapp.domain.repository.DictionaryRepository
import com.englishapp.domain.repository.LearningRepository
import com.englishapp.domain.service.ReviewService
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

/** A lesson remembers which words were studied: it resumes with the rest and can be cleared. */
class DefaultStudyServiceTest {

    private val senses = listOf(
        SenseRef(1, 10, "alpha", "một", "N", 0),
        SenseRef(2, 11, "beta", "hai", "N", 1),
        SenseRef(3, 12, "gamma", "ba", "N", 2)
    )

    private val dictionary = FakeDictionary(senses)
    private val learning = FakeLearning()
    private val service = DefaultStudyService(dictionary, FakeReview(), learning)
    private val key = LessonKey(7L, "A1", 0, ReviewType.VI_EN)

    @Test
    fun `a lesson resumes with the words that are not studied yet`() = runBlocking {
        learning.markLessonStudied(key, 1L, 0L)

        val session = service.startLesson(key)

        assertEquals(3, session.totalCount)
        assertEquals(1, session.completedCount)
        assertEquals(listOf(2L, 3L), session.cards.map { it.senseId }.sorted())
    }

    @Test
    fun `resetting a lesson brings every word back`() = runBlocking {
        learning.markLessonStudied(key, 1L, 0L)

        service.resetLesson(key)
        val session = service.startLesson(key)

        assertEquals(3, session.totalCount)
        assertEquals(0, session.completedCount)
        assertEquals(3, session.cards.size)
    }

    @Test
    fun `the progress of one lesson does not leak into another`() = runBlocking {
        // 31 senses split into two lessons (30 + 1) by the fixed lesson size.
        val big = FakeDictionary(
            (1L..31L).map { SenseRef(it, it + 100, "word$it", "nghĩa$it", "N", it.toInt()) }
        )
        val bigService = DefaultStudyService(big, FakeReview(), learning)
        learning.markLessonStudied(key, 1L, 0L)

        val session = bigService.startLesson(key.copy(lessonIndex = 1))

        assertEquals(1, session.totalCount)
        assertEquals(0, session.completedCount)
        assertEquals(1, session.cards.size)
    }

    // ----------------------------------------------------------------- fakes

    private class FakeDictionary(private val senses: List<SenseRef>) : DictionaryRepository {

        override suspend fun search(query: String, limit: Int): List<WordSummary> = emptyList()

        override suspend fun getWord(word: String): Word? = null

        override suspend fun getExamples(senseId: Long): List<Example> = emptyList()

        override suspend fun examplesFor(senseIds: List<Long>): Map<Long, List<Example>> = emptyMap()

        override suspend fun aliasesFor(senseIds: List<Long>): Map<Long, List<SenseAlias>> = emptyMap()

        override suspend fun sensesByIds(ids: List<Long>): List<SenseRef> =
            senses.filter { it.senseId in ids }

        override suspend fun contextById(id: Long): Context? = null

        override suspend fun allContexts(): List<Context> = emptyList()

        override suspend fun contextsWithCounts(): List<ContextCount> = emptyList()

        override suspend fun counts() = QueueSeedCounts(0, 0, 0)

        override suspend fun dictionaryVersion(): String? = "2"

        override suspend fun firstSenses(limit: Int, offset: Int): List<SenseRef> =
            senses.drop(offset).take(limit)

        override suspend fun aliases(senseId: Long): List<SenseAlias> = emptyList()

        override suspend fun senseById(senseId: Long): SenseRef? =
            senses.firstOrNull { it.senseId == senseId }

        override suspend fun relations(senseId: Long): List<SenseRelation> = emptyList()

        override suspend fun sensesByContextAndLevel(
            contextId: Long,
            cefr: String
        ): List<SenseRef> = senses

        override suspend fun levelCountsForContext(contextId: Long): Map<String, Int> =
            mapOf("A1" to senses.size)
    }

    private class FakeLearning : LearningRepository {

        val lessonStudied = mutableMapOf<LessonKey, MutableSet<Long>>()

        override suspend fun state(senseId: Long, reviewType: ReviewType): LearningState? = null

        override suspend fun save(state: LearningState) = Unit

        override suspend fun record(record: ReviewRecord): Long = 0L

        override suspend fun dueCount(now: Long) = 0

        override suspend fun dueCount(now: Long, reviewType: ReviewType) = 0

        override suspend fun trackedCount() = 0

        override suspend fun dueSenseIds(now: Long, reviewType: ReviewType, limit: Int) = emptyList<Long>()

        override suspend fun trackedSenseIds(reviewType: ReviewType) = emptySet<Long>()

        override suspend fun history(senseId: Long, limit: Int): List<ReviewRecord> = emptyList()

        override suspend fun lessonProgress(
            contextId: Long,
            cefr: String,
            reviewType: ReviewType
        ): Map<Int, Set<Long>> = lessonStudied
            .filterKeys {
                it.contextId == contextId && it.cefr == cefr && it.reviewType == reviewType
            }
            .entries
            .groupBy({ it.key.lessonIndex }, { it.value.toSet() })
            .mapValues { (_, sets) -> sets.flatten().toSet() }

        override suspend fun markLessonStudied(key: LessonKey, senseId: Long, studiedAt: Long) {
            lessonStudied.getOrPut(key) { mutableSetOf() } += senseId
        }

        override suspend fun clearLessonProgress(key: LessonKey) {
            lessonStudied.remove(key)
        }

        override suspend fun <T> transaction(block: suspend () -> T): T = block()
    }

    private class FakeReview : ReviewService {

        override suspend fun buildQueue(config: QueueConfig): List<ReviewItem> = emptyList()

        override suspend fun itemFor(
            senseId: Long,
            reviewType: ReviewType,
            isNew: Boolean,
            ref: SenseRef?
        ): ReviewItem? = ref?.let { card(it, reviewType) }

        override suspend fun itemsFor(
            senses: List<SenseRef>,
            reviewType: ReviewType,
            isNew: Boolean
        ): List<ReviewItem> = senses.map { card(it, reviewType) }

        override suspend fun evaluate(item: ReviewItem, userAnswer: String): AnswerOutcome =
            AnswerOutcome.Incorrect

        override suspend fun submit(
            item: ReviewItem,
            submission: ReviewSubmission
        ): ReviewOutcome = ReviewOutcome(
            isCorrect = true,
            matchedAnswer = null,
            rating = submission.selfRating ?: Rating.GOOD,
            state = LearningState(
                senseId = item.senseId,
                reviewType = item.reviewType,
                dueAt = submission.answeredAt,
                createdAt = submission.answeredAt,
                updatedAt = submission.answeredAt
            ),
            historyId = 0L
        )

        private fun card(ref: SenseRef, reviewType: ReviewType) = ReviewItem(
            senseId = ref.senseId,
            wordId = ref.wordId,
            word = ref.word,
            meaningVi = ref.meaningVi,
            reviewType = reviewType,
            isNew = true,
            promptText = ref.meaningVi,
            answer = AnswerSet(primary = ref.word)
        )
    }
}
