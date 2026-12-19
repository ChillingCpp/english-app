package com.englishapp.domain.srs

import com.englishapp.domain.model.LearningState
import com.englishapp.domain.model.LearningStatus
import com.englishapp.domain.model.Rating
import com.englishapp.domain.model.ReviewType
import com.englishapp.domain.service.ReviewResult
import com.englishapp.domain.service.SrsScheduler
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.round

/**
 * FSRS-6 scheduler, ported 1:1 from the reference py-fsrs implementation
 * (MIT, open-spaced-repetition/py-fsrs, `fsrs/scheduler.py`). It is a
 * NON-DEFAULT alternative to [Sm2Scheduler]: both implement [SrsScheduler],
 * so one is swapped in wholesale and they never share a card's history.
 *
 * FSRS models memory as (Stability S, Difficulty D). [LearningState] is the
 * shared persisted schema, so the mapping is:
 *   intervalDays <- Stability S  (days to drop to R = 90%)
 *   easeFactor   <- Difficulty D (1..10)
 *   repetitions  <- learning/relearning step index
 *   lastReviewAt <- elapsed for retrievability R(t, S)
 * `dueAt` always holds the real schedule; with the default desiredRetention
 * 0.9, nextInterval(S) == S exactly.
 *
 * Fuzzing (py-fsrs `enable_fuzzing`) is intentionally omitted: determinism is
 * valued here and SM-2 fuzzes nothing.
 */
class FsrsScheduler(
    private val parameters: DoubleArray = DEFAULT_PARAMETERS,
    private val desiredRetention: Double = 0.9,
    private val maximumInterval: Int = 36500,
) : SrsScheduler {

    private val decay: Double = -parameters[20]
    private val factor: Double = 0.9.pow(1.0 / decay) - 1.0

    private val learningStepsMinutes = doubleArrayOf(1.0, 10.0)
    private val relearningStepsMinutes = doubleArrayOf(10.0)

    override fun newFor(senseId: Long, reviewType: ReviewType, now: Long): LearningState =
        LearningState(
            senseId = senseId,
            reviewType = reviewType,
            status = LearningStatus.NEW,
            dueAt = now,
            createdAt = now,
            updatedAt = now,
        )

    override fun nextState(state: LearningState, result: ReviewResult, now: Long): LearningState {
        val g = grade(result.rating)
        val first = state.lastReviewAt == null

        // New stability and difficulty for this rating.
        val s: Double
        val d: Double
        if (first) {
            s = clampStability(parameters[g - 1])
            d = clampDifficulty(parameters[4] - exp(parameters[5] * (g - 1)) + 1.0)
        } else {
            val elapsedDays = maxOf(0.0, (now - state.lastReviewAt) / DAY_MS)
            s = if (elapsedDays < 1.0) shortTermStability(state.intervalDays, g)
            else nextStability(state.easeFactor, state.intervalDays, retrievability(elapsedDays, state.intervalDays), g)
            d = nextDifficulty(state.easeFactor, g)
        }

        return when (state.status) {
            LearningStatus.NEW, LearningStatus.LEARNING ->
                learningNext(state, s, d, g, learningStepsMinutes, now)
            LearningStatus.RELEARNING ->
                learningNext(state, s, d, g, relearningStepsMinutes, now)
            LearningStatus.REVIEW -> reviewNext(state, s, d, g, now)
        }
    }

    private fun reviewNext(state: LearningState, s: Double, d: Double, g: Int, now: Long): LearningState {
        if (g == 1) { // lapse -> relearning
            return state.copy(
                status = LearningStatus.RELEARNING,
                dueAt = now + minutes(relearningStepsMinutes[0]),
                intervalDays = s,
                easeFactor = d,
                repetitions = 0,
                lapses = state.lapses + 1,
                lastReviewAt = now,
                updatedAt = now,
            )
        }
        return state.copy(
            status = LearningStatus.REVIEW,
            dueAt = now + days(nextInterval(s).toDouble()),
            intervalDays = s,
            easeFactor = d,
            repetitions = state.repetitions + 1,
            lastReviewAt = now,
            updatedAt = now,
        )
    }

    private fun learningNext(
        state: LearningState,
        s: Double,
        d: Double,
        g: Int,
        steps: DoubleArray,
        now: Long,
    ): LearningState {
        val base = if (state.status == LearningStatus.NEW) LearningStatus.LEARNING else state.status
        val current = state.repetitions
        val status: LearningStatus
        val dueAt: Long
        val step: Int

        when (g) {
            1 -> {
                status = base
                step = 0
                dueAt = now + minutes(steps[0])
            }
            2 -> {
                status = base
                step = current
                val mins = when {
                    current == 0 && steps.size == 1 -> steps[0] * 1.5
                    current == 0 && steps.size >= 2 -> (steps[0] + steps[1]) / 2.0
                    else -> steps[current]
                }
                dueAt = now + minutes(mins)
            }
            3 -> {
                if (current + 1 >= steps.size) { // passed the last learning step -> graduate
                    status = LearningStatus.REVIEW
                    step = 0
                    dueAt = now + days(nextInterval(s).toDouble())
                } else {
                    status = base
                    step = current + 1
                    dueAt = now + minutes(steps[current + 1])
                }
            }
            else -> { // easy always graduates
                status = LearningStatus.REVIEW
                step = 0
                dueAt = now + days(nextInterval(s).toDouble())
            }
        }

        return state.copy(
            status = status,
            dueAt = dueAt,
            intervalDays = s,
            easeFactor = d,
            repetitions = step,
            lastReviewAt = now,
            updatedAt = now,
        )
    }

    private fun retrievability(elapsedDays: Double, s: Double): Double =
        (1.0 + factor * elapsedDays / s).pow(decay)

    private fun nextInterval(s: Double): Int {
        var ivl = round((s / factor) * (desiredRetention.pow(1.0 / decay) - 1.0))
        if (ivl < 1.0) ivl = 1.0
        if (ivl > maximumInterval) ivl = maximumInterval.toDouble()
        return ivl.toInt()
    }

    private fun shortTermStability(s: Double, g: Int): Double {
        var increase = exp(parameters[17] * (g - 3 + parameters[18])) * s.pow(-parameters[19])
        if (g in 2..4) increase = maxOf(increase, 1.0) // success never lowers stability
        return clampStability(s * increase)
    }

    private fun nextStability(d: Double, s: Double, r: Double, g: Int): Double =
        clampStability(if (g == 1) nextForget(d, s, r) else nextRecall(d, s, r, g))

    private fun nextForget(d: Double, s: Double, r: Double): Double {
        val longTerm = parameters[11] * d.pow(-parameters[12]) *
            ((s + 1.0).pow(parameters[13]) - 1.0) * exp((1 - r) * parameters[14])
        val shortTerm = s / exp(parameters[17] * parameters[18])
        return min(longTerm, shortTerm)
    }

    private fun nextRecall(d: Double, s: Double, r: Double, g: Int): Double {
        val hardPenalty = if (g == 2) parameters[15] else 1.0
        val easyBonus = if (g == 4) parameters[16] else 1.0
        return s * (1.0 + exp(parameters[8]) * (11 - d) * s.pow(-parameters[9]) *
            (exp((1 - r) * parameters[10]) - 1.0) * hardPenalty * easyBonus)
    }

    private fun nextDifficulty(d: Double, g: Int): Double {
        val arg1 = parameters[4] - exp(parameters[5] * 3.0) + 1.0 // D0(Easy), unclamped target
        val delta = -parameters[6] * (g - 3.0)
        val arg2 = d + (10.0 - d) * delta / 9.0
        return clampDifficulty(parameters[7] * arg1 + (1.0 - parameters[7]) * arg2)
    }

    private fun grade(rating: Rating): Int = when (rating) {
        Rating.AGAIN -> 1
        Rating.HARD -> 2
        Rating.GOOD -> 3
        Rating.EASY -> 4
    }

    private fun clampStability(s: Double): Double = maxOf(s, MIN_STABILITY)

    private fun clampDifficulty(d: Double): Double = min(maxOf(d, MIN_DIFFICULTY), MAX_DIFFICULTY)

    private fun minutes(m: Double): Long = (m * 60_000L).toLong()

    private fun days(d: Double): Long = (d * DAY_MS).toLong()

    companion object {
        private const val MIN_STABILITY = 0.001
        private const val MIN_DIFFICULTY = 1.0
        private const val MAX_DIFFICULTY = 10.0
        private const val DAY_MS = 86_400_000.0

        private val DEFAULT_PARAMETERS = doubleArrayOf(
            0.212, 1.2931, 2.3065, 8.2956, 6.4133, 0.8334, 3.0194, 0.001,
            1.8722, 0.1666, 0.796, 1.4835, 0.0614, 0.2629, 1.6483, 0.6014,
            1.8729, 0.5425, 0.0912, 0.0658, 0.1542,
        )
    }
}
