package com.englishapp.data.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.util.Log
import java.io.File

/**
 * Owns the private, read-only copy of the bundled `vocabulary.sqlite`.
 *
 * The asset cannot be opened directly as a SQLite file, and copying 14 MB on every launch is
 * wasteful, so the copy is keyed on the app's `versionCode`: a new app version (which is also when
 * new dictionary content ships, Spec §20–21) re-installs the file, otherwise the existing copy is
 * reused. `learning.db` is a different file and is never touched here.
 */
class VocabularyDatabase internal constructor(private val db: SQLiteDatabase) {

    fun raw(): SQLiteDatabase = db

    fun close() {
        if (db.isOpen) db.close()
    }

    companion object {
        private const val TAG = "VocabularyDatabase"
        private const val ASSET_NAME = "vocabulary.sqlite"
        private const val DB_FILE = "vocabulary.sqlite"
        private const val PREFS = "vocabulary_db"
        private const val KEY_INSTALLED_VERSION = "installed_version_code"

        @Volatile
        private var instance: VocabularyDatabase? = null

        /** Opens (installing if needed) the shared read-only database. */
        fun get(context: Context, versionCode: Long): VocabularyDatabase =
            instance ?: synchronized(this) {
                instance ?: open(context.applicationContext, versionCode).also { instance = it }
            }

        private fun open(context: Context, versionCode: Long): VocabularyDatabase {
            val target = File(context.filesDir, DB_FILE)
            installIfNeeded(context, target, versionCode)
            val db = SQLiteDatabase.openDatabase(
                target.path,
                null,
                SQLiteDatabase.OPEN_READONLY
            )
            return VocabularyDatabase(db)
        }

        private fun installIfNeeded(context: Context, target: File, versionCode: Long) {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val installed = prefs.getLong(KEY_INSTALLED_VERSION, -1L)
            if (target.exists() && installed == versionCode) return

            // Write to a temp file first so a killed process never leaves a truncated database
            // where a complete one used to be (Spec §7 atomic replace).
            val temp = File(target.parentFile, "$DB_FILE.tmp")
            context.assets.open(ASSET_NAME).use { input ->
                temp.outputStream().use { output -> input.copyTo(output, DEFAULT_BUFFER_SIZE) }
            }
            if (target.exists() && !target.delete()) {
                temp.delete()
                throw IllegalStateException("cannot replace ${target.path}")
            }
            if (!temp.renameTo(target)) {
                temp.delete()
                throw IllegalStateException("cannot install ${target.path}")
            }
            prefs.edit().putLong(KEY_INSTALLED_VERSION, versionCode).apply()
            Log.i(TAG, "installed $DB_FILE for versionCode=$versionCode")
        }
    }
}
