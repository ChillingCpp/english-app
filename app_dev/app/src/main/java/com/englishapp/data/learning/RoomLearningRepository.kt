package com.englishapp.data.learning

import androidx.room.withTransaction
import com.englishapp.data.db.learning.LearningDatabase
import com.englishapp.data.db.learning.LearningStateEntity
import com.englishapp.data.db.learning.LessonProgressEntity
import com.englishapp.data.db.learning.ReviewHistoryEntity
import com.englishapp.domain.model.LearningState
import com.englishapp.domain.model.LearningStatus
import com.englishapp.domain.model.LessonKey
import com.englishapp.domain.model.ReviewRecord
import com.englishapp.domain.model.ReviewType
import com.englishapp.domain.repository.LearningRepository

/**
 * No dispatcher is injected here on purpose: suspend DAO calls already run on Room's query
 * executor, and `withTransaction` binds its block to the transaction's own context. Wrapping a
 * DAO call in `withContext(io)` would move it off that context and break transaction atomicity.
 */
class RoomLearningRepository(
    private val database: LearningDatabase
) : LearningRepository {

    private val states = database.learningStateDao()
    private val history = database.reviewHistoryDao()
    private val progress = database.lessonProgressDao()

    override suspend fun state(senseId: Long, reviewType: ReviewType): LearningState? =
        states.get(senseId, reviewType.wire)?.toModel()

    override suspend fun save(state: LearningState) {
        states.upsert(state.toEntity())
    }

    override suspend fun record(record: ReviewRecord): Long = history.append(record.toEntity())

    override suspend fun dueCount(now: Long): Int = states.dueCount(now)

    override suspend fun dueCount(now: Long, reviewType: ReviewType): Int =
        states.dueCountForType(now, reviewType.wire)

    override suspend fun trackedCount(): Int = states.trackedCount()

    override suspend fun dueSenseIds(now: Long, reviewType: ReviewType, limit: Int): List<Long> =
        states.dueSenseIds(now, reviewType.wire, limit)

    override suspend fun trackedSenseIds(reviewType: ReviewType): Set<Long> =
        states.senseIdsForType(reviewType.wire).toSet()

    override suspend fun history(senseId: Long, limit: Int): List<ReviewRecord> =
        history.recentFor(senseId, limit).map { it.toModel() }

    override suspend fun lessonProgress(
        contextId: Long,
        cefr: String,
        reviewType: ReviewType
    ): Map<Int, Set<Long>> =
        progress.studiedRows(contextId, cefr, reviewType.wire)
            .groupBy { it.lessonIndex }
            .mapValues { (_, rows) -> rows.map { it.senseId }.toSet() }

    override suspend fun markLessonStudied(key: LessonKey, senseId: Long, studiedAt: Long) {
        progress.mark(
            LessonProgressEntity(
                contextId = key.contextId,
                cefr = key.cefr,
                lessonIndex = key.lessonIndex,
                reviewType = key.reviewType.wire,
                senseId = senseId,
                studiedAt = studiedAt
            )
        )
    }

    override suspend fun clearLessonProgress(key: LessonKey) {
        progress.clear(key.contextId, key.cefr, key.lessonIndex, key.reviewType.wire)
    }

    override suspend fun <T> transaction(block: suspend () -> T): T =
        database.withTransaction { block() }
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
