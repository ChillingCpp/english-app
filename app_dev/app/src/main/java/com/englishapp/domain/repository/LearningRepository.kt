package com.englishapp.domain.repository

import com.englishapp.domain.model.LearningState
import com.englishapp.domain.model.LessonKey
import com.englishapp.domain.model.ReviewRecord
import com.englishapp.domain.model.ReviewType

/**
 * Persistence for the user-data database only. No dictionary content is read here; the two
 * databases are joined in the service layer by plain sense ids (Spec §2).
 */
interface LearningRepository {

    /** `null` means the pair is still "new" — rows are created lazily on first review. */
    suspend fun state(senseId: Long, reviewType: ReviewType): LearningState?

    suspend fun save(state: LearningState)

    /** Append-only: never updates or deletes previous rows (Spec §17). */
    suspend fun record(record: ReviewRecord): Long

    suspend fun dueCount(now: Long): Int

    /** Due cards for one mode; the home screen shows these next to each study button. */
    suspend fun dueCount(now: Long, reviewType: ReviewType): Int

    suspend fun trackedCount(): Int

    /** Due sense ids for one review type, earliest deadline first, capped at [limit]. */
    suspend fun dueSenseIds(now: Long, reviewType: ReviewType, limit: Int): List<Long>

    /** Sense ids already having a row for [reviewType]; used to skip them when seeding new cards. */
    suspend fun trackedSenseIds(reviewType: ReviewType): Set<Long>

    suspend fun history(senseId: Long, limit: Int = 50): List<ReviewRecord>

    /** Studied sense ids per lesson index for one (context, level, mode). */
    suspend fun lessonProgress(
        contextId: Long,
        cefr: String,
        reviewType: ReviewType
    ): Map<Int, Set<Long>>

    /** Marks one word of a lesson as studied (idempotent). */
    suspend fun markLessonStudied(key: LessonKey, senseId: Long, studiedAt: Long)

    /** Forgets the progress of one lesson. */
    suspend fun clearLessonProgress(key: LessonKey)

    /** Runs [block] in one database transaction — grading must not half-commit (Spec §38). */
    suspend fun <T> transaction(block: suspend () -> T): T
}
