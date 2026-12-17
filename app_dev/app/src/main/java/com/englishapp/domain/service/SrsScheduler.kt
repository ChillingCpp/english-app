package com.englishapp.domain.service

import com.englishapp.domain.model.LearningState
import com.englishapp.domain.model.Rating
import com.englishapp.domain.model.ReviewType

/** One graded answer, reduced to the only input the scheduler needs. */
data class ReviewResult(val rating: Rating)

/**
 * Pure scheduling maths, replaceable by design (Spec §15). Implementations must not touch storage
 * or the clock — [now] is always passed in, which keeps them deterministic and testable.
 */
interface SrsScheduler {

    /** State for a card seen for the first time; due immediately. */
    fun newFor(senseId: Long, reviewType: ReviewType, now: Long): LearningState

    fun nextState(state: LearningState, result: ReviewResult, now: Long): LearningState
}
