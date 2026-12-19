package com.englishapp.data.learning

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.englishapp.data.db.learning.LearningDatabase
import com.englishapp.domain.model.LearningState
import com.englishapp.domain.model.LessonKey
import com.englishapp.domain.model.LearningStatus
import com.englishapp.domain.model.ReviewRecord
import com.englishapp.domain.model.ReviewType
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Runs against a real on-disk Room database (not in-memory) because surviving process death is a
 * required property of `learning.db` (Spec §37).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class RoomLearningRepositoryTest {

    private lateinit var context: Context
    private lateinit var database: LearningDatabase
    private lateinit var repo: RoomLearningRepository

    private val dbName = "test-learning.db"

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.deleteDatabase(dbName)
        open()
    }

    @After
    fun tearDown() {
        database.close()
        context.deleteDatabase(dbName)
    }

    private fun open() {
        database = LearningDatabase.openForTest(context, dbName)
        repo = RoomLearningRepository(database)
    }

    private fun stateOf(
        senseId: Long,
        reviewType: ReviewType = ReviewType.FLASHCARD,
        dueAt: Long = 1_000L,
        status: LearningStatus = LearningStatus.REVIEW
    ) = LearningState(
        senseId = senseId,
        reviewType = reviewType,
        status = status,
        dueAt = dueAt,
        intervalDays = 3.0,
        easeFactor = 2.36,
        repetitions = 2,
        lapses = 1,
        lastReviewAt = 900L,
        createdAt = 100L,
        updatedAt = 900L
    )

    @Test
    fun `a pair without a row is new`() = runTest {
        assertNull(repo.state(7L, ReviewType.FLASHCARD))
        assertEquals(0, repo.trackedCount())
    }

    @Test
    fun `saved state round-trips every field`() = runTest {
        repo.save(stateOf(7L))
        val loaded = repo.state(7L, ReviewType.FLASHCARD)
        assertNotNull(loaded)
        with(loaded!!) {
            assertEquals(7L, senseId)
            assertEquals(ReviewType.FLASHCARD, reviewType)
            assertEquals(LearningStatus.REVIEW, status)
            assertEquals(1_000L, dueAt)
            assertEquals(3.0, intervalDays, 0.0)
            assertEquals(2.36, easeFactor, 1e-9)
            assertEquals(2, repetitions)
            assertEquals(1, lapses)
            assertEquals(900L, lastReviewAt)
            assertEquals(100L, createdAt)
            assertEquals(900L, updatedAt)
            assertTrue(id > 0)
        }
    }

    @Test
    fun `saving the same pair twice updates instead of duplicating`() = runTest {
        repo.save(stateOf(7L, status = LearningStatus.LEARNING))
        val first = repo.state(7L, ReviewType.FLASHCARD)!!
        repo.save(first.copy(status = LearningStatus.REVIEW, repetitions = 5))

        val second = repo.state(7L, ReviewType.FLASHCARD)!!
        assertEquals(first.id, second.id)
        assertEquals(LearningStatus.REVIEW, second.status)
        assertEquals(5, second.repetitions)
        assertEquals(1, repo.trackedCount())
    }

    @Test
    fun `review types and senses are independent`() = runTest {
        repo.save(stateOf(7L, ReviewType.FLASHCARD))
        repo.save(stateOf(7L, ReviewType.EN_VI))
        repo.save(stateOf(8L, ReviewType.FLASHCARD))

        assertEquals(3, repo.trackedCount())
        assertEquals(LearningStatus.REVIEW, repo.state(7L, ReviewType.EN_VI)!!.status)
        assertNull(repo.state(8L, ReviewType.EN_VI))
    }

    @Test
    fun `due count ignores rows scheduled in the future`() = runTest {
        repo.save(stateOf(1L, dueAt = 500L))
        repo.save(stateOf(2L, dueAt = 1_500L))
        repo.save(stateOf(3L, dueAt = 2_500L))

        assertEquals(1, repo.dueCount(1_000L))
        assertEquals(2, repo.dueCount(2_000L))
        assertEquals(3, repo.dueCount(3_000L))
    }

    @Test
    fun `due sense ids are ordered by deadline and capped`() = runTest {
        repo.save(stateOf(1L, dueAt = 300L))
        repo.save(stateOf(2L, dueAt = 100L))
        repo.save(stateOf(3L, dueAt = 200L))
        repo.save(stateOf(4L, dueAt = 900L))

        val due = repo.dueSenseIds(1_000L, ReviewType.FLASHCARD, limit = 3)
        assertEquals(listOf(2L, 3L, 1L), due)
        assertEquals(listOf(2L, 3L), repo.dueSenseIds(1_000L, ReviewType.FLASHCARD, limit = 2))
    }

    @Test
    fun `due sense ids are filtered by review type`() = runTest {
        repo.save(stateOf(1L, ReviewType.FLASHCARD))
        repo.save(stateOf(2L, ReviewType.VI_EN))

        assertEquals(listOf(1L), repo.dueSenseIds(1_000L, ReviewType.FLASHCARD, limit = 10))
        assertEquals(listOf(2L), repo.dueSenseIds(1_000L, ReviewType.VI_EN, limit = 10))
    }

    @Test
    fun `history is appended and read newest first`() = runTest {
        val first = repo.record(
            ReviewRecord(
                senseId = 5L,
                reviewType = ReviewType.EN_VI,
                presentedAt = 100L,
                answeredAt = 200L,
                userAnswer = "ngân hàng",
                normalizedAnswer = "ngân hàng",
                isCorrect = true,
                matchedAnswer = "bank",
                retrievalTimeMs = 1_200L,
                firstAttemptTimeMs = 1_200L,
                attemptCount = 1
            )
        )
        val second = repo.record(
            ReviewRecord(
                senseId = 5L,
                reviewType = ReviewType.EN_VI,
                presentedAt = 300L,
                answeredAt = 400L,
                userAnswer = "bờ",
                normalizedAnswer = "bờ",
                isCorrect = false,
                attemptCount = 2
            )
        )
        assertTrue(second > first)

        val history = repo.history(5L)
        assertEquals(2, history.size)
        assertEquals(false, history[0].isCorrect)
        assertEquals(true, history[1].isCorrect)
        assertEquals("bank", history[1].matchedAnswer)
    }

    @Test
    fun `history rows are never rewritten`() = runTest {
        repeat(3) { i ->
            repo.record(
                ReviewRecord(
                    senseId = 5L,
                    reviewType = ReviewType.CONTEXT_EN,
                    exampleId = 42L,
                    presentedAt = i.toLong(),
                    answeredAt = i.toLong() + 1,
                    isCorrect = true
                )
            )
        }
        assertEquals(3, repo.history(5L, limit = 10).size)
    }

    @Test
    fun `history of another sense is not returned`() = runTest {
        repo.record(
            ReviewRecord(
                senseId = 5L,
                reviewType = ReviewType.FLASHCARD,
                presentedAt = 1L,
                answeredAt = 2L,
                isCorrect = true
            )
        )
        assertTrue(repo.history(6L).isEmpty())
    }

    @Test
    fun `lesson progress is grouped by lesson and can be cleared`() = runTest {
        val key = LessonKey(contextId = 3L, cefr = "A2", lessonIndex = 1, reviewType = ReviewType.VI_EN)
        repo.markLessonStudied(key, 11L, studiedAt = 100L)
        repo.markLessonStudied(key, 12L, studiedAt = 200L)

        val progress = repo.lessonProgress(3L, "A2", ReviewType.VI_EN)
        assertEquals(setOf(11L, 12L), progress[1])
        assertTrue(progress.getOrDefault(0, emptySet()).isEmpty())

        repo.clearLessonProgress(key)
        assertTrue(repo.lessonProgress(3L, "A2", ReviewType.VI_EN).isEmpty())
    }

    @Test
    fun `lesson progress survives closing and reopening the database`() = runTest {
        val key = LessonKey(contextId = 3L, cefr = "A2", lessonIndex = 1, reviewType = ReviewType.VI_EN)
        repo.markLessonStudied(key, 11L, studiedAt = 100L)
        database.close()

        open()

        assertEquals(setOf(11L), repo.lessonProgress(3L, "A2", ReviewType.VI_EN)[1])
    }

    /** A version 1 database, written by hand, so the 1 -> 2 migration runs for real. */
    private fun writeLegacyDatabase() {
        val file = context.getDatabasePath(dbName)
        file.parentFile?.mkdirs()
        val legacy = SQLiteDatabase.openOrCreateDatabase(file, null)
        legacy.execSQL(
            "CREATE TABLE IF NOT EXISTS learning_state (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, sense_id INTEGER NOT NULL, " +
                "review_type TEXT NOT NULL, status TEXT NOT NULL, due_at INTEGER NOT NULL, " +
                "interval_days REAL NOT NULL, ease_factor REAL NOT NULL, " +
                "repetitions INTEGER NOT NULL, lapses INTEGER NOT NULL, " +
                "last_review_at INTEGER, created_at INTEGER NOT NULL, updated_at INTEGER NOT NULL)"
        )
        legacy.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS learning_state_sense_type_idx " +
                "ON learning_state (sense_id, review_type)"
        )
        legacy.execSQL(
            "CREATE INDEX IF NOT EXISTS learning_state_due_idx ON learning_state (due_at)"
        )
        legacy.execSQL(
            "CREATE TABLE IF NOT EXISTS review_history (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, sense_id INTEGER NOT NULL, " +
                "example_id INTEGER, review_type TEXT NOT NULL, presented_at INTEGER NOT NULL, " +
                "answered_at INTEGER NOT NULL, retrieval_time_ms INTEGER, " +
                "first_attempt_time_ms INTEGER, user_answer TEXT, normalized_answer TEXT, " +
                "is_correct INTEGER NOT NULL, matched_answer TEXT, attempt_count INTEGER NOT NULL, " +
                "valid_retrieval_count INTEGER)"
        )
        legacy.execSQL(
            "CREATE INDEX IF NOT EXISTS review_history_sense_idx " +
                "ON review_history (sense_id, answered_at)"
        )
        legacy.version = 1
        legacy.close()
    }

    @Test
    fun `an old database is migrated and gains the lesson progress table`() = runTest {
        database.close()
        context.deleteDatabase(dbName)
        writeLegacyDatabase()

        open()

        val key = LessonKey(contextId = 3L, cefr = "A2", lessonIndex = 1, reviewType = ReviewType.VI_EN)
        repo.markLessonStudied(key, 11L, studiedAt = 100L)
        assertEquals(setOf(11L), repo.lessonProgress(3L, "A2", ReviewType.VI_EN)[1])
    }

    @Test
    fun `state and history survive closing and reopening the database`() = runTest {
        repo.save(stateOf(11L, dueAt = 5_000L))
        repo.record(
            ReviewRecord(
                senseId = 11L,
                reviewType = ReviewType.FLASHCARD,
                presentedAt = 1L,
                answeredAt = 2L,
                isCorrect = true
            )
        )
        database.close()

        open()

        val restored = repo.state(11L, ReviewType.FLASHCARD)
        assertNotNull(restored)
        assertEquals(5_000L, restored!!.dueAt)
        assertEquals(1, repo.history(11L).size)
    }
}
