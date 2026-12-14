package com.englishapp.domain.srs

import com.englishapp.domain.model.LearningStatus
import com.englishapp.domain.model.Rating
import com.englishapp.domain.model.ReviewType
import com.englishapp.domain.service.ReviewResult
import org.junit.Assert.assertEquals
import org.junit.Test

class Sm2SchedulerTest {

    private val scheduler = Sm2Scheduler()
    private val now = 1_700_000_000_000L
    private val day = 86_400_000L

    private fun review(state: com.englishapp.domain.model.LearningState, rating: Rating) =
        scheduler.nextState(state, ReviewResult(rating != Rating.AGAIN, rating), now)

    private fun fresh() = scheduler.newFor(7L, ReviewType.VI_EN, now)

    @Test
    fun `new card is due immediately and unreviewed`() {
        val state = fresh()
        assertEquals(LearningStatus.NEW, state.status)
        assertEquals(now, state.dueAt)
        assertEquals(0, state.repetitions)
        assertEquals(2.5, state.easeFactor, 1e-9)
    }

    @Test
    fun `first pass schedules one day out`() {
        val state = review(fresh(), Rating.GOOD)
        assertEquals(LearningStatus.LEARNING, state.status)
        assertEquals(1, state.repetitions)
        assertEquals(1.0, state.intervalDays, 1e-9)
        assertEquals(now + day, state.dueAt)
        assertEquals(now, state.lastReviewAt)
    }

    @Test
    fun `second pass schedules six days out`() {
        val state = review(review(fresh(), Rating.GOOD), Rating.GOOD)
        assertEquals(LearningStatus.REVIEW, state.status)
        assertEquals(2, state.repetitions)
        assertEquals(6.0, state.intervalDays, 1e-9)
    }

    @Test
    fun `third pass multiplies by the ease factor`() {
        var state = review(review(fresh(), Rating.GOOD), Rating.GOOD) // 6 days, ease 2.5
        state = review(state, Rating.GOOD)
        assertEquals(15.0, state.intervalDays, 1e-9)
    }

    @Test
    fun `hard shortens and easy lengthens the interval`() {
        val base = review(review(fresh(), Rating.GOOD), Rating.GOOD)
        assertEquals(11.33, review(base, Rating.HARD).intervalDays, 1e-9) // 6 * 2.36 * 0.8
        assertEquals(20.28, review(base, Rating.EASY).intervalDays, 1e-9) // 6 * 2.6 * 1.3
    }

    @Test
    fun `failure resets repetitions and returns in ten minutes`() {
        var state = review(review(fresh(), Rating.GOOD), Rating.GOOD)
        state = review(state, Rating.AGAIN)
        assertEquals(LearningStatus.RELEARNING, state.status)
        assertEquals(0, state.repetitions)
        assertEquals(1, state.lapses)
        assertEquals(now + 10 * 60_000L, state.dueAt)
        assertEquals(2.18, state.easeFactor, 1e-9)
    }

    @Test
    fun `ease never drops below the floor`() {
        var state = fresh()
        repeat(20) { state = review(state, Rating.AGAIN) }
        assertEquals(1.3, state.easeFactor, 1e-9)
    }

    @Test
    fun `failure keeps the lapsed count growing`() {
        var state = review(fresh(), Rating.GOOD)
        repeat(3) { state = review(state, Rating.AGAIN) }
        assertEquals(3, state.lapses)
    }
}
