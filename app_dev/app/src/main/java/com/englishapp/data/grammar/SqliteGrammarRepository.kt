package com.englishapp.data.grammar

import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import com.englishapp.data.db.GrammarDatabase
import com.englishapp.domain.model.GrammarExercise
import com.englishapp.domain.model.GrammarExerciseType
import com.englishapp.domain.model.GrammarItem
import com.englishapp.domain.model.GrammarItemKind
import com.englishapp.domain.model.GrammarPoint
import com.englishapp.domain.repository.GrammarRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** SQLite-backed [GrammarRepository] over the read-only `grammar.sqlite` copy. */
class SqliteGrammarRepository(
    private val database: GrammarDatabase,
    private val io: CoroutineDispatcher = Dispatchers.IO
) : GrammarRepository {

    private val db: SQLiteDatabase get() = database.raw()

    override suspend fun points(cefr: String?): List<GrammarPoint> = withContext(io) {
        val sql = buildString {
            append("SELECT $POINT_COLUMNS FROM grammar_points")
            if (cefr != null) append(" WHERE cefr = ? COLLATE NOCASE")
            append(" ORDER BY CASE cefr WHEN 'A1' THEN 1 WHEN 'A2' THEN 2 WHEN 'B1' THEN 3 ")
            append("WHEN 'B2' THEN 4 WHEN 'C1' THEN 5 WHEN 'C2' THEN 6 ELSE 7 END, sort_order, id")
        }
        val args = if (cefr != null) arrayOf(cefr) else null
        db.rawQuery(sql, args).use { c -> c.collectPoints() }
    }

    override suspend fun pointBySlug(slug: String): GrammarPoint? = withContext(io) {
        db.rawQuery(
            "SELECT $POINT_COLUMNS FROM grammar_points WHERE slug = ? LIMIT 1",
            arrayOf(slug.trim())
        ).use { c -> c.collectPoints().firstOrNull() }
    }

    override suspend fun pointById(id: Long): GrammarPoint? = withContext(io) {
        db.rawQuery(
            "SELECT $POINT_COLUMNS FROM grammar_points WHERE id = ? LIMIT 1",
            arrayOf(id.toString())
        ).use { c -> c.collectPoints().firstOrNull() }
    }

    override suspend fun items(pointId: Long): List<GrammarItem> = withContext(io) {
        db.rawQuery(
            "SELECT id, point_id, kind, position, text_en, text_vi, related_slug " +
                "FROM grammar_items WHERE point_id = ? ORDER BY position, id",
            arrayOf(pointId.toString())
        ).use { c ->
            buildList {
                while (c.moveToNext()) {
                    add(
                        GrammarItem(
                            id = c.getLong(0),
                            pointId = c.getLong(1),
                            kind = GrammarItemKind.fromWire(c.getString(2)),
                            position = c.getInt(3),
                            textEn = c.getStringOrNull(4),
                            textVi = c.getStringOrNull(5),
                            relatedSlug = c.getStringOrNull(6)
                        )
                    )
                }
            }
        }
    }

    override suspend fun exercises(pointId: Long): List<GrammarExercise> = withContext(io) {
        db.rawQuery(
            "SELECT id, point_id, exercise_type, position, prompt, prompt_vi, options_json, answer " +
                "FROM grammar_exercises WHERE point_id = ? ORDER BY position, id",
            arrayOf(pointId.toString())
        ).use { c ->
            buildList {
                while (c.moveToNext()) {
                    add(
                        GrammarExercise(
                            id = c.getLong(0),
                            pointId = c.getLong(1),
                            type = GrammarExerciseType.fromWire(c.getString(2)),
                            position = c.getInt(3),
                            prompt = c.getStringOrNull(4),
                            promptVi = c.getStringOrNull(5),
                            optionsJson = c.getStringOrNull(6),
                            answer = c.getStringOrNull(7)
                        )
                    )
                }
            }
        }
    }

    override suspend fun totalPoints(): Int = withContext(io) {
        db.rawQuery("SELECT COUNT(*) FROM grammar_points", null).use { c ->
            if (c.moveToFirst()) c.getInt(0) else 0
        }
    }

    // -------------------------------------------------------------- mappers ----

    private fun Cursor.collectPoints(): List<GrammarPoint> = buildList {
        while (moveToNext()) {
            add(
                GrammarPoint(
                    id = getLong(0),
                    slug = getString(1),
                    titleEn = getString(2),
                    titleVi = getString(3),
                    cefr = getString(4),
                    sortOrder = getInt(5),
                    intro = getStringOrNull(6),
                    exampleSentence = getStringOrNull(7),
                    exampleVi = getStringOrNull(8)
                )
            )
        }
    }

    private fun Cursor.getStringOrNull(index: Int): String? =
        if (isNull(index)) null else getString(index)

    private companion object {
        const val POINT_COLUMNS =
            "id, slug, title_en, title_vi, cefr, sort_order, intro, example_sentence, example_vi"
    }
}
