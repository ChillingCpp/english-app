package com.englishapp.data.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.util.Log
import java.io.File

/**
 * Owns the private, read-only copy of the bundled `grammar.sqlite`. Same install strategy as
 * [VocabularyDatabase]: copy keyed on `versionCode`, atomic temp-file rename.
 */
class GrammarDatabase internal constructor(private val db: SQLiteDatabase) {

    fun raw(): SQLiteDatabase = db

    fun close() {
        if (db.isOpen) db.close()
    }

    companion object {
        private const val TAG = "GrammarDatabase"
        private const val ASSET_NAME = "grammar.sqlite"
        private const val DB_FILE = "grammar.sqlite"
        private const val PREFS = "grammar_db"
        private const val KEY_INSTALLED_VERSION = "installed_version_code"

        @Volatile
        private var instance: GrammarDatabase? = null

        fun get(context: Context, versionCode: Long): GrammarDatabase =
            instance ?: synchronized(this) {
                instance ?: open(context.applicationContext, versionCode).also { instance = it }
            }

        private fun open(context: Context, versionCode: Long): GrammarDatabase {
            val target = File(context.filesDir, DB_FILE)
            installIfNeeded(context, target, versionCode)
            val db = SQLiteDatabase.openDatabase(
                target.path,
                null,
                SQLiteDatabase.OPEN_READONLY
            )
            return GrammarDatabase(db)
        }

        private fun installIfNeeded(context: Context, target: File, versionCode: Long) {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val installed = prefs.getLong(KEY_INSTALLED_VERSION, -1L)
            if (target.exists() && installed == versionCode) return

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
