package com.englishapp.data.db.learning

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

    @Query("SELECT DISTINCT sense_id FROM learning_state")
    suspend fun trackedSenseIds(): List<Long>

    @Query("SELECT sense_id FROM learning_state WHERE review_type = :reviewType")
    suspend fun senseIdsForType(reviewType: String): List<Long>

    @Query("SELECT COUNT(*) FROM learning_state WHERE due_at <= :now AND review_type = :reviewType")
    suspend fun dueCountForType(now: Long, reviewType: String): Int
}

@Dao
interface ReviewHistoryDao {

    @Insert
    suspend fun append(record: ReviewHistoryEntity): Long

    @Query("SELECT COUNT(*) FROM review_history WHERE sense_id = :senseId")
    suspend fun countFor(senseId: Long): Int

    @Query("SELECT COUNT(*) FROM review_history WHERE sense_id = :senseId AND is_correct = 1")
    suspend fun correctCountFor(senseId: Long): Int

    @Query("SELECT * FROM review_history WHERE sense_id = :senseId ORDER BY answered_at DESC, id DESC LIMIT :limit")
    suspend fun recentFor(senseId: Long, limit: Int): List<ReviewHistoryEntity>
}
