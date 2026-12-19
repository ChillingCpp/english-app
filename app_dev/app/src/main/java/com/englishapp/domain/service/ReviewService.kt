package com.englishapp.domain.service

import com.englishapp.domain.model.AnswerOutcome
import com.englishapp.domain.model.QueueConfig
import com.englishapp.domain.model.ReviewItem
import com.englishapp.domain.model.ReviewOutcome
import com.englishapp.domain.model.ReviewSubmission
import com.englishapp.domain.model.ReviewType
import com.englishapp.domain.model.SenseRef

/**
 * Builds a session and records answers. `submit` is atomic: evaluate, append to
 * `review_history` *and* upsert `learning_state`, so a crash never leaves a graded
 * answer without its SRS update.
 */
interface ReviewService {

    /** Due items first (ordered by `due_at`), then unseen senses, capped by [config]. */
    suspend fun buildQueue(config: QueueConfig = QueueConfig()): List<ReviewItem>

    suspend fun submit(item: ReviewItem, submission: ReviewSubmission): ReviewOutcome

    /**
     * Materialises one card for a sense, or null when the mode cannot be built
     * (CONTEXT_EN requires a usable cloze sentence). [ref] lets a caller that
     * already holds the sense row skip the lookup.
     */
    suspend fun itemFor(
        senseId: Long,
        reviewType: ReviewType,
        isNew: Boolean = true,
        ref: SenseRef? = null
    ): ReviewItem?

    /**
     * Materialises many cards with a single set of dictionary queries — the batched
     * counterpart of [itemFor], used when a whole lesson is loaded at once.
     */
    suspend fun itemsFor(
        senses: List<SenseRef>,
        reviewType: ReviewType,
        isNew: Boolean = true
    ): List<ReviewItem>

    /**
     * Grades a typed answer without recording anything. Used to tell the learner
     * right away whether their answer was correct.
     */
    suspend fun evaluate(item: ReviewItem, userAnswer: String): AnswerOutcome
}
