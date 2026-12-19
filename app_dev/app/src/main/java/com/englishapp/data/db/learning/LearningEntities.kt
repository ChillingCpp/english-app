package com.englishapp.data.db.learning

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * `learning_state` in `learning.db`. `sense_id` is a plain integer pointing into the read-only
 * `vocabulary.sqlite`; there is no cross-database foreign key (Spec §7).
 */
@Entity(
    tableName = "learning_state",
    indices = [
        Index(value = ["sense_id", "review_type"], unique = true, name = "learning_state_sense_type_idx"),
        Index(value = ["due_at"], name = "learning_state_due_idx")
    ]
)
data class LearningStateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "sense_id") val senseId: Long,
    @ColumnInfo(name = "review_type") val reviewType: String,
    val status: String = "new",
    @ColumnInfo(name = "due_at") val dueAt: Long,
    @ColumnInfo(name = "interval_days") val intervalDays: Double = 0.0,
    @ColumnInfo(name = "ease_factor") val easeFactor: Double = 2.5,
    val repetitions: Int = 0,
    val lapses: Int = 0,
    @ColumnInfo(name = "last_review_at") val lastReviewAt: Long? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long
)

/** `review_history` in `learning.db` — append-only (Spec §17). */
@Entity(
    tableName = "review_history",
    indices = [Index(value = ["sense_id", "answered_at"], name = "review_history_sense_idx")]
)
data class ReviewHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "sense_id") val senseId: Long,
    @ColumnInfo(name = "example_id") val exampleId: Long? = null,
    @ColumnInfo(name = "review_type") val reviewType: String,
    @ColumnInfo(name = "presented_at") val presentedAt: Long,
    @ColumnInfo(name = "answered_at") val answeredAt: Long,
    @ColumnInfo(name = "retrieval_time_ms") val retrievalTimeMs: Long? = null,
    @ColumnInfo(name = "first_attempt_time_ms") val firstAttemptTimeMs: Long? = null,
    @ColumnInfo(name = "user_answer") val userAnswer: String? = null,
    @ColumnInfo(name = "normalized_answer") val normalizedAnswer: String? = null,
    @ColumnInfo(name = "is_correct") val isCorrect: Int,
    @ColumnInfo(name = "matched_answer") val matchedAnswer: String? = null,
    @ColumnInfo(name = "attempt_count") val attemptCount: Int = 1,
    @ColumnInfo(name = "valid_retrieval_count") val validRetrievalCount: Int? = null
)

/**
 * `lesson_progress` in `learning.db` — one row per word already studied inside a lesson.
 *
 * A word can be studied in several lessons (different topics, levels or modes), so the
 * lesson identity is part of the key.
 */
@Entity(
    tableName = "lesson_progress",
    primaryKeys = ["context_id", "cefr", "lesson_index", "review_type", "sense_id"]
)
data class LessonProgressEntity(
    @ColumnInfo(name = "context_id") val contextId: Long,
    val cefr: String,
    @ColumnInfo(name = "lesson_index") val lessonIndex: Int,
    @ColumnInfo(name = "review_type") val reviewType: String,
    @ColumnInfo(name = "sense_id") val senseId: Long,
    @ColumnInfo(name = "studied_at") val studiedAt: Long
)
