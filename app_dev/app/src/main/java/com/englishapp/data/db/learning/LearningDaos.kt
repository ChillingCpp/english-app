package com.englishapp.data.db.learning

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface LearningStateDao {

    @Query("SELECT * FROM learning_state WHERE sense_id = :senseId AND review_type = :reviewType")
    suspend fun get(senseId: Long, reviewType: String): LearningStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(state: LearningStateEntity): Long

    @Query("SELECT COUNT(*) FROM learning_state WHERE due_at <= :now")
    suspend fun dueCount(now: Long): Int

    @Query("SELECT COUNT(*) FROM learning_state")
    suspend fun trackedCount(): Int

    /** Due cards first, earliest deadline first (Spec §13 ordering). */
    @Query("SELECT sense_id FROM learning_state WHERE due_at <= :now AND review_type = :reviewType ORDER BY due_at LIMIT :limit")
    suspend fun dueSenseIds(now: Long, reviewType: String, limit: Int): List<Long>

    @Query("SELECT sense_id FROM learning_state WHERE review_type = :reviewType")
    suspend fun senseIdsForType(reviewType: String): List<Long>

    @Query("SELECT COUNT(*) FROM learning_state WHERE due_at <= :now AND review_type = :reviewType")
    suspend fun dueCountForType(now: Long, reviewType: String): Int
}

@Dao
interface ReviewHistoryDao {

    @Insert
    suspend fun append(record: ReviewHistoryEntity): Long

    @Query("SELECT * FROM review_history WHERE sense_id = :senseId ORDER BY answered_at DESC, id DESC LIMIT :limit")
    suspend fun recentFor(senseId: Long, limit: Int): List<ReviewHistoryEntity>
}

/** Words already studied inside the lessons of one (context, level, mode). */
@Dao
interface LessonProgressDao {

    @Query(
        "SELECT lesson_index, sense_id FROM lesson_progress " +
            "WHERE context_id = :contextId AND cefr = :cefr AND review_type = :reviewType"
    )
    suspend fun studiedRows(contextId: Long, cefr: String, reviewType: String): List<LessonProgressRow>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun mark(entity: LessonProgressEntity)

    @Query(
        "DELETE FROM lesson_progress WHERE context_id = :contextId AND cefr = :cefr " +
            "AND lesson_index = :lessonIndex AND review_type = :reviewType"
    )
    suspend fun clear(contextId: Long, cefr: String, lessonIndex: Int, reviewType: String)
}

/** Projection used by [LessonProgressDao.studiedRows]. */
data class LessonProgressRow(
    @ColumnInfo(name = "lesson_index") val lessonIndex: Int,
    @ColumnInfo(name = "sense_id") val senseId: Long
)
