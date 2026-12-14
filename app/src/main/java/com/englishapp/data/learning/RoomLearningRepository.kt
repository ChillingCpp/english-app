package com.englishapp.data.learning

import com.englishapp.data.db.learning.LearningDatabase
import com.englishapp.data.db.learning.LearningStateEntity
import com.englishapp.data.db.learning.ReviewHistoryEntity
import com.englishapp.domain.model.LearningState
import com.englishapp.domain.model.LearningStatus
import com.englishapp.domain.model.ReviewRecord
import com.englishapp.domain.model.ReviewType
import com.englishapp.domain.repository.LearningRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RoomLearningRepository(
    private val database: LearningDatabase,
    private val io: CoroutineDispatcher = Dispatchers.IO
) : LearningRepository {

    private val states = database.learningStateDao()
    private val history = database.reviewHistoryDao()

    override suspend fun state(senseId: Long, reviewType: ReviewType): LearningState? =
        withContext(io) { states.get(senseId, reviewType.wire)?.toModel() }

    override suspend fun save(state: LearningState) {
        withContext(io) { states.upsert(state.toEntity()) }
    }

    override suspend fun record(record: ReviewRecord): Long =
        withContext(io) { history.append(record.toEntity()) }

    override suspend fun dueCount(now: Long): Int = withContext(io) { states.dueCount(now) }

    override suspend fun trackedCount(): Int = withContext(io) { states.trackedCount() }

    override suspend fun dueSenseIds(now: Long, reviewType: ReviewType, limit: Int): List<Long> =
        withContext(io) { states.dueSenseIds(now, reviewType.wire, limit) }

    override suspend fun history(senseId: Long, limit: Int): List<ReviewRecord> =
        withContext(io) { history.recentFor(senseId, limit).map { it.toModel() } }
}

private fun LearningStateEntity.toModel() = LearningState(
    id = id,
    senseId = senseId,
    reviewType = ReviewType.fromWire(reviewType),
    status = LearningStatus.fromWire(status),
    dueAt = dueAt,
    intervalDays = intervalDays,
    easeFactor = easeFactor,
    repetitions = repetitions,
    lapses = lapses,
    lastReviewAt = lastReviewAt,
    createdAt = createdAt,
    updatedAt = updatedAt
)

private fun LearningState.toEntity() = LearningStateEntity(
    id = id,
    senseId = senseId,
    reviewType = reviewType.wire,
    status = status.wire,
    dueAt = dueAt,
    intervalDays = intervalDays,
    easeFactor = easeFactor,
    repetitions = repetitions,
    lapses = lapses,
    lastReviewAt = lastReviewAt,
    createdAt = createdAt,
    updatedAt = updatedAt
)

private fun ReviewHistoryEntity.toModel() = ReviewRecord(
    id = id,
    senseId = senseId,
    exampleId = exampleId,
    reviewType = ReviewType.fromWire(reviewType),
    presentedAt = presentedAt,
    answeredAt = answeredAt,
    retrievalTimeMs = retrievalTimeMs,
    firstAttemptTimeMs = firstAttemptTimeMs,
    userAnswer = userAnswer,
    normalizedAnswer = normalizedAnswer,
    isCorrect = isCorrect != 0,
    matchedAnswer = matchedAnswer,
    attemptCount = attemptCount,
    validRetrievalCount = validRetrievalCount
)

private fun ReviewRecord.toEntity() = ReviewHistoryEntity(
    id = id,
    senseId = senseId,
    exampleId = exampleId,
    reviewType = reviewType.wire,
    presentedAt = presentedAt,
    answeredAt = answeredAt,
    retrievalTimeMs = retrievalTimeMs,
    firstAttemptTimeMs = firstAttemptTimeMs,
    userAnswer = userAnswer,
    normalizedAnswer = normalizedAnswer,
    isCorrect = if (isCorrect) 1 else 0,
    matchedAnswer = matchedAnswer,
    attemptCount = attemptCount,
    validRetrievalCount = validRetrievalCount
)
