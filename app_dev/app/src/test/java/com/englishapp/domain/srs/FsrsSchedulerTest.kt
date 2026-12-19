package com.englishapp.domain.srs

import com.englishapp.domain.model.LearningState
import com.englishapp.domain.model.LearningStatus
import com.englishapp.domain.model.Rating
import com.englishapp.domain.model.ReviewType
import com.englishapp.domain.service.ReviewResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FsrsSchedulerTest {

    private val scheduler = FsrsScheduler()
    private val now = 1_700_000_000_000L
    private val minute = 60_000L
    private val day = 86_400_000L

    private fun review(state: LearningState, rating: Rating) =
        scheduler.nextState(state, ReviewResult(rating), now)

    private fun fresh() = scheduler.newFor(7L, ReviewType.VI_EN, now)

    private fun state(
        status: LearningStatus,
        repetitions: Int,
        stability: Double,
        difficulty: Double,
        lastReviewAt: Long?,
    ) = LearningState(
        senseId = 7L,
        reviewType = ReviewType.VI_EN,
        status = status,
        dueAt = now,
        intervalDays = stability,
        easeFactor = difficulty,
        repetitions = repetitions,
        lapses = 0,
        lastReviewAt = lastReviewAt,
        createdAt = now,
        updatedAt = now,
    )

    @Test
    fun `new card is due immediately and unreviewed`() {
        val state = fresh()
        assertEquals(LearningStatus.NEW, state.status)
        assertEquals(now, state.dueAt)
        assertEquals(0, state.repetitions)
        assertEquals(null, state.lastReviewAt)
    }

    @Test
    fun `first easy review graduates to review one interval out`() {
        val state = review(fresh(), Rating.EASY)
        assertEquals(LearningStatus.REVIEW, state.status)
        assertEquals(now + 8L * day, state.dueAt) // interval == round(S0(Easy)) == round(8.2956)
        assertEquals(now, state.lastReviewAt)
        assertTrue(state.intervalDays in 8.0..8.3)
    }

    @Test
    fun `first again goes to learning step zero and its short interval`() {
        val state = review(fresh(), Rating.AGAIN)
        assertEquals(LearningStatus.LEARNING, state.status)
        assertEquals(0, state.repetitions)
        assertEquals(now + minute, state.dueAt)
        assertTrue(state.intervalDays < 0.3)
    }

    @Test
    fun `first good advances one learning step`() {
        val state = review(fresh(), Rating.GOOD)
        assertEquals(LearningStatus.LEARNING, state.status)
        assertEquals(1, state.repetitions)
        assertEquals(now + 10L * minute, state.dueAt) // step 1 of [1, 10]
    }

    @Test
    fun `good on the last learning step graduates to review`() {
        val learning = state(LearningStatus.LEARNING, repetitions = 1, stability = 2.3065, difficulty = 2.1157, lastReviewAt = now)
        val state = review(learning, Rating.GOOD) // same-day -> short-term stability keeps S
        assertEquals(LearningStatus.REVIEW, state.status)
        assertEquals(now + 2L * day, state.dueAt) // round(S) == round(2.3065)
        assertEquals(0, state.repetitions)
    }

    @Test
    fun `a review lapse enters relearning and counts a lapse`() {
        val reviewing = state(LearningStatus.REVIEW, repetitions = 3, stability = 5.0, difficulty = 5.0, lastReviewAt = now - 10L * day)
        val state = review(reviewing, Rating.AGAIN)
        assertEquals(LearningStatus.RELEARNING, state.status)
        assertEquals(1, state.lapses)
        assertEquals(now + 10L * minute, state.dueAt)
        assertEquals(0, state.repetitions)
        assertTrue(state.intervalDays < 5.0) // forgetting collapses stability
    }

    @Test
    fun `a cross-day review stays in review and extends the interval`() {
        val reviewing = state(LearningStatus.REVIEW, repetitions = 3, stability = 10.0, difficulty = 6.0, lastReviewAt = now - 20L * day)
        val state = review(reviewing, Rating.GOOD)
        assertEquals(LearningStatus.REVIEW, state.status)
        assertEquals(now + 39L * day, state.dueAt) // round(recall stability 38.92)
        assertEquals(4, state.repetitions)
    }

    @Test
    fun `intervals stay within the app bounds`() {
        val reviewing = state(LearningStatus.REVIEW, repetitions = 0, stability = 4_00_000.0, difficulty = 1.0, lastReviewAt = now - 40L * day)
        val state = review(reviewing, Rating.EASY)
        assertEquals(LearningStatus.REVIEW, state.status)
        assertTrue((state.dueAt - now) <= 36_500L * day)
    }
}
