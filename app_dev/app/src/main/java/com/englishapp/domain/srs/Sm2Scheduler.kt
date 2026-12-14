package com.englishapp.domain.srs

import com.englishapp.domain.model.LearningState
import com.englishapp.domain.model.LearningStatus
import com.englishapp.domain.model.Rating
import com.englishapp.domain.model.ReviewType
import com.englishapp.domain.service.ReviewResult
import com.englishapp.domain.service.SrsScheduler
import kotlin.math.max
import kotlin.math.round

/**
 * Textbook SM-2 (Spec §15) with two documented additions: the 4-way rating scales the interval
 * (HARD 0.8×, EASY 1.3×) because plain SM-2 only varies the ease factor, and a failed card is
 * re-shown after [RELEARN_MINUTES] instead of a full day.
 *
 * Ease update stays the original `EF + 0.1 − (5−q)(0.08 + (5−q)·0.02)` with q = 2/3/4/5.
 */
class Sm2Scheduler : SrsScheduler {

    override fun newFor(senseId: Long, reviewType: ReviewType, now: Long): LearningState =
        LearningState(
            senseId = senseId,
            reviewType = reviewType,
            status = LearningStatus.NEW,
            dueAt = now,
            createdAt = now,
            updatedAt = now
        )

    override fun nextState(state: LearningState, result: ReviewResult, now: Long): LearningState {
        val q = quality(result.rating)
        val ease = adjustEase(state.easeFactor, q)

        if (q < PASS_QUALITY) {
            return state.copy(
                status = LearningStatus.RELEARNING,
                dueAt = now + RELEARN_MINUTES * MINUTE_MS,
                intervalDays = RELEARN_MINUTES / MINUTES_PER_DAY,
                easeFactor = ease,
                repetitions = 0,
                lapses = state.lapses + 1,
                lastReviewAt = now,
                updatedAt = now
            )
        }

        val repetitions = state.repetitions + 1
        val base = when (repetitions) {
            1 -> FIRST_INTERVAL_DAYS
            2 -> SECOND_INTERVAL_DAYS
            else -> state.intervalDays * ease
        }
        val interval = round2(max(base * ratingFactor(result.rating), 1.0))

        return state.copy(
            status = if (repetitions == 1) LearningStatus.LEARNING else LearningStatus.REVIEW,
            intervalDays = interval,
            easeFactor = ease,
            repetitions = repetitions,
            dueAt = now + (interval * DAY_MS).toLong(),
            lastReviewAt = now,
            updatedAt = now
        )
    }

    private fun quality(rating: Rating): Int = when (rating) {
        Rating.AGAIN -> 2
        Rating.HARD -> 3
        Rating.GOOD -> 4
        Rating.EASY -> 5
    }

    private fun ratingFactor(rating: Rating): Double = when (rating) {
        Rating.AGAIN -> HARD_FACTOR
        Rating.HARD -> HARD_FACTOR
        Rating.GOOD -> 1.0
        Rating.EASY -> EASY_FACTOR
    }

    private fun adjustEase(current: Double, q: Int): Double {
        val delta = 0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)
        return round2(max(current + delta, MIN_EASE))
    }

    private fun round2(value: Double): Double = round(value * 100) / 100

    private companion object {
        const val PASS_QUALITY = 3
        const val MIN_EASE = 1.3
        const val FIRST_INTERVAL_DAYS = 1.0
        const val SECOND_INTERVAL_DAYS = 6.0
        const val HARD_FACTOR = 0.8
        const val EASY_FACTOR = 1.3
        const val RELEARN_MINUTES = 10
        const val MINUTE_MS = 60_000L
        const val MINUTES_PER_DAY = 1_440.0
        const val DAY_MS = 86_400_000.0
    }
}
