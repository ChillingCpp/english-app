package com.englishapp.data.db.learning

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * The mutable user-data database. Kept strictly separate from the read-only `vocabulary.sqlite`:
 * that one is an app asset replaced whole on every content update, this one must survive updates
 * (Spec §2, §7).
 */
@Database(
    entities = [LearningStateEntity::class, ReviewHistoryEntity::class],
    version = 1,
    exportSchema = true
)
abstract class LearningDatabase : RoomDatabase() {

    abstract fun learningStateDao(): LearningStateDao

    abstract fun reviewHistoryDao(): ReviewHistoryDao

    companion object {
        private const val DB_NAME = "learning.db"

        @Volatile
        private var instance: LearningDatabase? = null

        fun get(context: Context): LearningDatabase =
            instance ?: synchronized(this) {
                instance ?: build(context).also { instance = it }
            }

        private fun build(context: Context): LearningDatabase =
            Room.databaseBuilder(context.applicationContext, LearningDatabase::class.java, DB_NAME)
                .build()

        /** Test seam: build a database with an explicit name (a real file, not in-memory). */
        internal fun openForTest(context: Context, name: String): LearningDatabase =
            Room.databaseBuilder(context, LearningDatabase::class.java, name).build()
    }
}
