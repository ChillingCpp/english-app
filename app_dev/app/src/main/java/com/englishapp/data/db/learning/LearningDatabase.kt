package com.englishapp.data.db.learning

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * The mutable user-data database. Kept strictly separate from the read-only `vocabulary.sqlite`:
 * that one is an app asset replaced whole on every content update, this one must survive updates
 * (Spec §2, §7).
 */
@Database(
    entities = [LearningStateEntity::class, ReviewHistoryEntity::class, LessonProgressEntity::class],
    version = 2,
    exportSchema = true
)
abstract class LearningDatabase : RoomDatabase() {

    abstract fun learningStateDao(): LearningStateDao

    abstract fun reviewHistoryDao(): ReviewHistoryDao

    abstract fun lessonProgressDao(): LessonProgressDao

    companion object {
        private const val DB_NAME = "learning.db"

        /** v1 → v2 adds the `lesson_progress` table (resumable lessons). */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `lesson_progress` (" +
                        "`context_id` INTEGER NOT NULL, " +
                        "`cefr` TEXT NOT NULL, " +
                        "`lesson_index` INTEGER NOT NULL, " +
                        "`review_type` TEXT NOT NULL, " +
                        "`sense_id` INTEGER NOT NULL, " +
                        "`studied_at` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`context_id`, `cefr`, `lesson_index`, `review_type`, `sense_id`))"
                )
            }
        }

        @Volatile
        private var instance: LearningDatabase? = null

        fun get(context: Context): LearningDatabase =
            instance ?: synchronized(this) {
                instance ?: build(context).also { instance = it }
            }

        private fun build(context: Context): LearningDatabase =
            Room.databaseBuilder(context.applicationContext, LearningDatabase::class.java, DB_NAME)
                .addMigrations(MIGRATION_1_2)
                .build()

        /** Test seam: build a database with an explicit name (a real file, not in-memory). */
        internal fun openForTest(context: Context, name: String): LearningDatabase =
            Room.databaseBuilder(context, LearningDatabase::class.java, name)
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
