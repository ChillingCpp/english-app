package com.englishapp.domain.service

import com.englishapp.domain.model.QueueConfig
import com.englishapp.domain.model.ReviewItem
import com.englishapp.domain.model.ReviewOutcome
import com.englishapp.domain.model.ReviewSubmission

/**
 * Builds a session and records answers. `submit` is atomic: evaluate → append `review_history` →
 * upsert `learning_state`, so a crash never leaves a graded answer without its SRS update.
 */
interface ReviewService {

    /** Due items first (ordered by `due_at`), then unseen senses, capped by [config]. */
    suspend fun buildQueue(config: QueueConfig = QueueConfig()): List<ReviewItem>

    suspend fun submit(item: ReviewItem, submission: ReviewSubmission): ReviewOutcome
}
