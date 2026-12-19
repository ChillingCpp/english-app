package com.englishapp.data.review

import com.englishapp.data.evaluation.DefaultAnswerEvaluator
import com.englishapp.domain.model.AnswerSet
import com.englishapp.domain.model.Context
import com.englishapp.domain.model.ContextCount
import com.englishapp.domain.model.SenseRelation
import com.englishapp.domain.model.Example
import com.englishapp.domain.model.LearningState
import com.englishapp.domain.model.LearningStatus
import com.englishapp.domain.model.LessonKey
import com.englishapp.domain.model.QueueConfig
import com.englishapp.domain.model.QueueSeedCounts
import com.englishapp.domain.model.Rating
import com.englishapp.domain.model.ReviewItem
import com.englishapp.domain.model.ReviewRecord
import com.englishapp.domain.model.ReviewSubmission
import com.englishapp.domain.model.ReviewType
import com.englishapp.domain.model.SenseAlias
import com.englishapp.domain.model.SenseRef
import com.englishapp.domain.model.Word
import com.englishapp.domain.model.WordSummary
import com.englishapp.domain.repository.DictionaryRepository
import com.englishapp.domain.repository.LearningRepository
import com.englishapp.domain.srs.Sm2Scheduler
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultReviewServiceTest {

    private val now = 1_700_000_000_000L

    private val achieve = SenseRef(1, 10, "achieve", "đạt được", "V", 0)
    private val bank = SenseRef(2, 11, "bank", "bờ sông", "N", 0)
    private val zenith = SenseRef(3, 12, "zenith", "đỉnh cao, điểm cao nhất.", "N", 0)

    private val examples = mapOf(
        1L to listOf(
            Example(100, 1, "They achieve success.", "They ____ success.", "achieve", listOf("attain"))
        )
        // sense 2 and 3 deliberately have no example
    )

    private val aliasRows = mapOf(
        2L to listOf(SenseAlias("shore", "noun", true), SenseAlias("slope", "noun", false))
    )

    private val dictionary = FakeDictionary(listOf(achieve, bank, zenith), examples, aliasRows)
    private val learning = FakeLearning()

    private fun service() = DefaultReviewService(
        dictionary, learning, DefaultAnswerEvaluator(), Sm2Scheduler()
    ) { now }

    private fun queue(config: QueueConfig) = runBlocking { service().buildQueue(config) }

    private fun submit(item: ReviewItem, answer: String?, rating: Rating? = null) = runBlocking {
        service().submit(
            item,
            ReviewSubmission(
                presentedAt = now - 2_000,
                answeredAt = now,
                userAnswer = answer,
                firstAttemptTimeMs = if (rating == null) 1_000 else null,
                selfRating = rating
            )
        )
    }

    // ------------------------------------------------------------- buildQueue

    @Test
    fun `queue puts due cards first then unseen senses`() {
        learning.due[ReviewType.FLASHCARD] = listOf(2L)

        val items = queue(QueueConfig(ReviewType.FLASHCARD, dueLimit = 10, newLimit = 2))

        assertEquals(listOf(2L, 1L, 3L), items.map { it.senseId })
        assertEquals(listOf(false, true, true), items.map { it.isNew })
    }

    @Test
    fun `new cards skip senses already tracked for that review type`() {
        learning.states[1L to ReviewType.FLASHCARD] = LearningState(
            senseId = 1, reviewType = ReviewType.FLASHCARD,
            dueAt = now - 1, createdAt = now - 1, updatedAt = now - 1
        )

        val items = queue(QueueConfig(ReviewType.FLASHCARD, dueLimit = 0, newLimit = 5))

        assertEquals(listOf(2L, 3L), items.map { it.senseId })
    }

    @Test
    fun `new cards honour the new limit`() {
        assertEquals(1, queue(QueueConfig(ReviewType.FLASHCARD, 0, 1)).size)
    }

    @Test
    fun `cloze cards are skipped when a sense has no example`() {
        val items = queue(QueueConfig(ReviewType.CONTEXT_EN, 0, 5))

        assertEquals(listOf(1L), items.map { it.senseId })
        assertEquals("They ____ success.", items.single().promptText)
        assertEquals(listOf("attain"), items.single().answer.accepted)
    }

    @Test
    fun `word recall cards carry the verified synonym tier`() {
        val item = queue(QueueConfig(ReviewType.VI_EN, 0, 5)).first { it.senseId == 2L }

        assertEquals("bờ sông", item.promptText)
        assertEquals("bank", item.answer.primary)
        assertEquals(listOf("shore"), item.answer.synonyms)
        assertEquals(listOf("slope"), item.answer.candidateSynonyms)
    }

    // ---------------------------------------------------------------- submit

    @Test
    fun `correct typed answer advances the card and is recorded`() {
        val item = queue(QueueConfig(ReviewType.EN_VI, 0, 1)).single()

        val outcome = submit(item, item.answer.primary)

        assertTrue(outcome.isCorrect)
        assertEquals(Rating.EASY, outcome.rating) // answered in 1s
        assertEquals(LearningStatus.LEARNING, outcome.state.status)
        assertEquals(1, outcome.state.repetitions)
        assertEquals(1, learning.records.size)
        assertEquals(1_000L, learning.records.single().retrievalTimeMs)
    }

    @Test
    fun `wrong answer relearns and counts a lapse`() {
        val item = queue(QueueConfig(ReviewType.EN_VI, 0, 1)).single()

        val outcome = submit(item, "sai hoàn toàn")

        assertFalse(outcome.isCorrect)
        assertEquals(Rating.AGAIN, outcome.rating)
        assertEquals(LearningStatus.RELEARNING, outcome.state.status)
        assertEquals(1, outcome.state.lapses)
        assertNull(learning.records.single().matchedAnswer)
    }

    @Test
    fun `answer is normalised before it is stored`() {
        val item = queue(QueueConfig(ReviewType.EN_VI, 0, 1)).single()

        submit(item, "  ${item.answer.primary.uppercase()}  ")

        val record = learning.records.single()
        assertTrue(record.isCorrect)
        assertEquals(item.answer.primary.lowercase(), record.normalizedAnswer)
    }

    @Test
    fun `cloze accepts the alternate answer`() {
        val item = queue(QueueConfig(ReviewType.CONTEXT_EN, 0, 1)).single()
        assertTrue(submit(item, "attain").isCorrect)
    }

    @Test
    fun `meaning recall accepts one segment of a compound gloss`() {
        val item = queue(QueueConfig(ReviewType.EN_VI, 0, 5)).first { it.senseId == 3L }

        assertEquals("zenith", item.promptText)
        assertEquals("đỉnh cao, điểm cao nhất.", item.answer.primary)
        assertEquals(listOf("đỉnh cao", "điểm cao nhất"), item.answer.accepted)
        assertTrue(submit(item, "  Điểm cao nhất ").isCorrect)
    }

    @Test
    fun `word recall accepts a verified synonym but meaning recall does not`() {
        val viEn = queue(QueueConfig(ReviewType.VI_EN, 0, 5)).first { it.senseId == 2L }
        assertTrue(submit(viEn, "shore").isCorrect)

        learning.records.clear()
        val enVi = queue(QueueConfig(ReviewType.EN_VI, 0, 5)).first { it.senseId == 2L }
        assertFalse(submit(enVi, "shore").isCorrect)
    }

    @Test
    fun `flashcard grades the self report not the text`() {
        val item = queue(QueueConfig(ReviewType.FLASHCARD, 0, 1)).single()

        val outcome = submit(item, "totally wrong text", Rating.AGAIN)

        assertFalse(outcome.isCorrect)
        assertEquals(Rating.AGAIN, outcome.rating)
        assertNull(learning.records.single().matchedAnswer)
    }

    @Test
    fun `state and history are both written on submit`() {
        val item = queue(QueueConfig(ReviewType.EN_VI, 0, 1)).single()

        val outcome = submit(item, item.answer.primary)

        val saved = learning.states[item.senseId to item.reviewType]
        assertEquals(outcome.state.repetitions, saved?.repetitions)
        assertEquals(outcome.historyId, learning.records.size.toLong())
    }

    @Test
    fun `grammar queue is never built from the dictionary`() {
        learning.due[ReviewType.GRAMMAR] = listOf(1L)
        assertTrue(queue(QueueConfig(ReviewType.GRAMMAR, 10, 5)).isEmpty())
    }

    @Test
    fun `grammar submit grades the self report under its own review type`() {
        val item = ReviewItem(
            senseId = 1L, wordId = 0L, word = "", meaningVi = "",
            reviewType = ReviewType.GRAMMAR, isNew = true, promptText = "",
            answer = AnswerSet(primary = "")
        )

        val outcome = submit(item, answer = null, rating = Rating.GOOD)

        assertTrue(outcome.isCorrect)
        assertEquals(ReviewType.GRAMMAR, learning.states[1L to ReviewType.GRAMMAR]?.reviewType)
    }

    // ----------------------------------------------------------------- fakes

    private class FakeDictionary(
        private val senses: List<SenseRef>,
        private val examples: Map<Long, List<Example>>,
        private val aliasRows: Map<Long, List<SenseAlias>>
    ) : DictionaryRepository {

        override suspend fun search(query: String, limit: Int) = emptyList<WordSummary>()

        override suspend fun getWord(word: String): Word? = null

        override suspend fun getExamples(senseId: Long) = examples[senseId].orEmpty()

        override suspend fun examplesFor(senseIds: List<Long>): Map<Long, List<Example>> =
            senseIds.mapNotNull { id -> examples[id]?.let { rows -> id to rows } }.toMap()

        override suspend fun aliasesFor(senseIds: List<Long>): Map<Long, List<SenseAlias>> =
            senseIds.mapNotNull { id -> aliasRows[id]?.let { rows -> id to rows } }.toMap()

        override suspend fun sensesByIds(ids: List<Long>): List<SenseRef> =
            senses.filter { it.senseId in ids }

        override suspend fun contextById(id: Long): Context? = null

        override suspend fun allContexts() = emptyList<Context>()

        override suspend fun counts() = QueueSeedCounts(0, 0, 0)

        override suspend fun dictionaryVersion() = "2"

        override suspend fun firstSenses(limit: Int, offset: Int) = sorted().drop(offset).take(limit)

        override suspend fun aliases(senseId: Long) = aliasRows[senseId].orEmpty()

        override suspend fun senseById(senseId: Long) = senses.firstOrNull { it.senseId == senseId }

        override suspend fun relations(senseId: Long): List<SenseRelation> = emptyList()

        override suspend fun contextsWithCounts(): List<ContextCount> = emptyList()

        override suspend fun sensesByContextAndLevel(
            contextId: Long,
            cefr: String
        ): List<SenseRef> = emptyList()

        override suspend fun levelCountsForContext(contextId: Long): Map<String, Int> =
            emptyMap()

        private fun sorted() = senses.sortedWith(
            compareBy({ it.word }, { it.senseOrder }, { it.senseId })
        )
    }

    private class FakeLearning : LearningRepository {

        val states = mutableMapOf<Pair<Long, ReviewType>, LearningState>()
        val records = mutableListOf<ReviewRecord>()
        val due = mutableMapOf<ReviewType, List<Long>>()
        val lessonStudied = mutableMapOf<LessonKey, MutableSet<Long>>()

        override suspend fun state(senseId: Long, reviewType: ReviewType) =
            states[senseId to reviewType]

        override suspend fun save(state: LearningState) {
            val id = if (state.id == 0L) states.size + 1L else state.id
            states[state.senseId to state.reviewType] = state.copy(id = id)
        }

        override suspend fun record(record: ReviewRecord): Long {
            records += record
            return records.size.toLong()
        }

        override suspend fun dueCount(now: Long) = due.values.sumOf { it.size }

        override suspend fun dueCount(now: Long, reviewType: ReviewType) =
            due[reviewType].orEmpty().size

        override suspend fun trackedCount() = states.size

        override suspend fun dueSenseIds(now: Long, reviewType: ReviewType, limit: Int) =
            due[reviewType].orEmpty().take(limit)

        override suspend fun trackedSenseIds(reviewType: ReviewType) =
            states.keys.filter { it.second == reviewType }.map { it.first }.toSet()

        override suspend fun history(senseId: Long, limit: Int) = records.takeLast(limit)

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
}
