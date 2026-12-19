package com.englishapp.data.dictionary

import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import com.englishapp.data.db.VocabularyDatabase
import com.englishapp.domain.model.Context
import com.englishapp.domain.model.ContextCount
import com.englishapp.domain.model.Example
import com.englishapp.domain.model.QueueSeedCounts
import com.englishapp.domain.model.Sense
import com.englishapp.domain.model.SenseAlias
import com.englishapp.domain.model.SenseRef
import com.englishapp.domain.model.SenseRelation
import com.englishapp.domain.model.Word
import com.englishapp.domain.model.WordSummary
import com.englishapp.domain.repository.DictionaryRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * SQLite-backed [DictionaryRepository] over the read-only `vocabulary.sqlite` copy.
 *
 * Search runs two bounded queries — exact then prefix — and merges them, so a
 * common prefix never materialises the dictionary (Spec §4). Case-insensitivity
 * comes from `COLLATE NOCASE`, which is ASCII-only in SQLite; headwords are ASCII,
 * so that is sufficient.
 */
class SqliteDictionaryRepository(
    private val database: VocabularyDatabase,
    private val io: CoroutineDispatcher = Dispatchers.IO
) : DictionaryRepository {

    private val db: SQLiteDatabase get() = database.raw()

    override suspend fun search(query: String, limit: Int): List<WordSummary> = withContext(io) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()

        val exact = db.rawQuery(
            "$SEARCH_SELECT WHERE w.word = ? COLLATE NOCASE $SEARCH_ORDER LIMIT ?",
            arrayOf(trimmed, limit.toString())
        )
        val prefix = db.rawQuery(
            "$SEARCH_SELECT WHERE w.word LIKE ? ESCAPE '\\' AND w.word <> ? COLLATE NOCASE " +
                "$SEARCH_ORDER LIMIT ?",
            arrayOf(escapeLike(trimmed) + "%", trimmed, limit.toString())
        )

        val ordered = LinkedHashMap<String, WordSummary>()
        exact.collect(toSummary).forEach { ordered[it.word] = it }
        prefix.collect(toSummary).forEach { ordered.putIfAbsent(it.word, it) }
        ordered.values.take(limit)
    }

    override suspend fun getWord(word: String): Word? = withContext(io) {
        val head = db.rawQuery(
            "SELECT id, word, pronunciation, cefr, part_of_speech, word_source FROM words " +
                "WHERE word = ? COLLATE NOCASE LIMIT 1",
            arrayOf(word.trim())
        ).firstOrNull {
            Head(
                it.getLong(0), it.getString(1), it.getString(2),
                it.getString(3), it.getString(4), it.getString(5)
            )
        } ?: return@withContext null

        val senses = db.rawQuery(
            "SELECT id, word_id, meaning_vi, pos, sense_order, cefr FROM senses " +
                "WHERE word_id = ? ORDER BY sense_order, id",
            arrayOf(head.id.toString())
        ).collect {
            Sense(
                it.getLong(0), it.getLong(1), it.getString(2), it.getString(3),
                it.getInt(4), it.getString(5), emptyList()
            )
        }
        if (senses.isEmpty()) return@withContext null

        val contexts = contextsFor(senses.map { it.id })
        Word(
            id = head.id,
            word = head.word,
            pronunciation = head.pronunciation,
            cefr = head.cefr,
            partOfSpeech = head.partOfSpeech,
            wordSource = head.wordSource,
            senses = senses.map { it.copy(contexts = contexts[it.id].orEmpty()) }
        )
    }

    override suspend fun getExamples(senseId: Long): List<Example> = withContext(io) {
        val rows = db.rawQuery(
            "SELECT id, sense_id, sentence, blank_sentence, answer FROM examples " +
                "WHERE sense_id = ? ORDER BY id",
            arrayOf(senseId.toString())
        ).collect(toExampleRow)
        examplesById(rows).values.toList()
    }

    override suspend fun examplesFor(senseIds: List<Long>): Map<Long, List<Example>> = withContext(io) {
        if (senseIds.isEmpty()) return@withContext emptyMap()
        val rows = db.rawQuery(
            "SELECT id, sense_id, sentence, blank_sentence, answer FROM examples " +
                "WHERE sense_id IN (${placeholders(senseIds)}) ORDER BY id",
            senseIds.map(Long::toString).toTypedArray()
        ).collect(toExampleRow)
        val byId = examplesById(rows)
        rows.groupBy { it.senseId }.mapValues { (_, group) -> group.mapNotNull { byId[it.id] } }
    }

    override suspend fun contextById(id: Long): Context? = withContext(io) {
        db.rawQuery("SELECT id, name FROM contexts WHERE id = ?", arrayOf(id.toString()))
            .firstOrNull { Context(it.getLong(0), it.getString(1)) }
    }

    override suspend fun allContexts(): List<Context> = withContext(io) {
        db.rawQuery("SELECT id, name FROM contexts ORDER BY name", null)
            .collect { Context(it.getLong(0), it.getString(1)) }
    }

    override suspend fun contextsWithCounts(): List<ContextCount> = withContext(io) {
        db.rawQuery(
            "SELECT c.id, c.name, COUNT(sc.sense_id) FROM contexts c " +
                "JOIN sense_contexts sc ON sc.context_id = c.id " +
                "GROUP BY c.id, c.name ORDER BY COUNT(sc.sense_id) DESC, c.name",
            null
        ).collect { ContextCount(it.getLong(0), it.getString(1), it.getInt(2)) }
    }

    override suspend fun counts(): QueueSeedCounts = withContext(io) {
        QueueSeedCounts(
            totalWords = scalar("SELECT COUNT(*) FROM words"),
            totalSenses = scalar("SELECT COUNT(*) FROM senses"),
            totalExamples = scalar("SELECT COUNT(*) FROM examples")
        )
    }

    override suspend fun dictionaryVersion(): String? = withContext(io) {
        db.rawQuery("SELECT value FROM db_metadata WHERE key = 'dictionary_version' LIMIT 1", null)
            .firstOrNull { it.getString(0) }
    }

    override suspend fun firstSenses(limit: Int, offset: Int): List<SenseRef> = withContext(io) {
        if (limit <= 0) return@withContext emptyList()
        db.rawQuery(
            "$SENSE_SELECT ORDER BY w.word, s.sense_order, s.id LIMIT ? OFFSET ?",
            arrayOf(limit.toString(), offset.toString())
        ).collect(toSenseRef)
    }

    override suspend fun aliases(senseId: Long): List<SenseAlias> = withContext(io) {
        db.rawQuery(
            "SELECT alias, kind, verified FROM sense_aliases WHERE sense_id = ? " +
                "ORDER BY verified DESC, alias",
            arrayOf(senseId.toString())
        ).collect { SenseAlias(it.getString(0), it.getString(1), it.getInt(2) == 1) }
    }

    override suspend fun aliasesFor(senseIds: List<Long>): Map<Long, List<SenseAlias>> = withContext(io) {
        if (senseIds.isEmpty()) return@withContext emptyMap()
        val grouped = HashMap<Long, MutableList<SenseAlias>>()
        db.rawQuery(
            "SELECT sense_id, alias, kind, verified FROM sense_aliases " +
                "WHERE sense_id IN (${placeholders(senseIds)}) ORDER BY verified DESC, alias",
            senseIds.map(Long::toString).toTypedArray()
        ).collect {
            grouped.getOrPut(it.getLong(0)) { mutableListOf() }
                .add(SenseAlias(it.getString(1), it.getString(2), it.getInt(3) == 1))
        }
        grouped
    }

    override suspend fun senseById(senseId: Long): SenseRef? = withContext(io) {
        db.rawQuery(
            "$SENSE_SELECT WHERE s.id = ?",
            arrayOf(senseId.toString())
        ).firstOrNull(toSenseRef)
    }

    override suspend fun sensesByIds(ids: List<Long>): List<SenseRef> = withContext(io) {
        if (ids.isEmpty()) return@withContext emptyList()
        db.rawQuery(
            "$SENSE_SELECT WHERE s.id IN (${placeholders(ids)})",
            ids.map(Long::toString).toTypedArray()
        ).collect(toSenseRef)
    }

    override suspend fun relations(senseId: Long): List<SenseRelation> = withContext(io) {
        db.rawQuery(
            "SELECT related_word, relation_type FROM sense_relations WHERE sense_id = ? " +
                "ORDER BY relation_type, related_word",
            arrayOf(senseId.toString())
        ).collect { SenseRelation(it.getString(0), it.getString(1)) }
    }

    override suspend fun sensesByContextAndLevel(contextId: Long, cefr: String): List<SenseRef> =
        withContext(io) {
            db.rawQuery(
                "$SENSE_SELECT JOIN sense_contexts sc ON sc.sense_id = s.id " +
                    "WHERE sc.context_id = ? AND s.cefr = ? " +
                    "ORDER BY w.word, s.sense_order, s.id",
                arrayOf(contextId.toString(), cefr)
            ).collect(toSenseRef)
        }

    override suspend fun levelCountsForContext(contextId: Long): Map<String, Int> = withContext(io) {
        db.rawQuery(
            "SELECT s.cefr, COUNT(*) FROM senses s " +
                "JOIN sense_contexts sc ON sc.sense_id = s.id " +
                "WHERE sc.context_id = ? AND s.cefr IS NOT NULL GROUP BY s.cefr",
            arrayOf(contextId.toString())
        ).collect { it.getString(0) to it.getInt(1) }.toMap()
    }

    // --------------------------------------------------------------- helpers ----

    /** One query for every sense's contexts, grouped in memory to avoid N+1. */
    private fun contextsFor(senseIds: List<Long>): Map<Long, List<Context>> {
        if (senseIds.isEmpty()) return emptyMap()
        val sql = "SELECT sc.sense_id, c.id, c.name FROM sense_contexts sc " +
            "JOIN contexts c ON c.id = sc.context_id " +
            "WHERE sc.sense_id IN (${placeholders(senseIds)}) ORDER BY c.name"
        val grouped = HashMap<Long, MutableList<Context>>()
        db.rawQuery(sql, senseIds.map(Long::toString).toTypedArray()).collect {
            grouped.getOrPut(it.getLong(0)) { mutableListOf() }.add(Context(it.getLong(1), it.getString(2)))
        }
        return grouped
    }

    private fun acceptedAnswersFor(exampleIds: List<Long>): Map<Long, List<String>> {
        if (exampleIds.isEmpty()) return emptyMap()
        val sql = "SELECT example_id, answer FROM accepted_answers " +
            "WHERE example_id IN (${placeholders(exampleIds)}) ORDER BY id"
        val grouped = HashMap<Long, MutableList<String>>()
        db.rawQuery(sql, exampleIds.map(Long::toString).toTypedArray()).collect {
            grouped.getOrPut(it.getLong(0)) { mutableListOf() }.add(it.getString(1))
        }
        return grouped
    }

    /** Examples plus their accepted answers, keyed by example id (one extra query for all). */
    private fun examplesById(rows: List<ExampleRow>): Map<Long, Example> {
        if (rows.isEmpty()) return emptyMap()
        val accepted = acceptedAnswersFor(rows.map { it.id })
        return rows.associate { row ->
            row.id to Example(
                row.id, row.senseId, row.sentence, row.blankSentence, row.answer,
                accepted[row.id].orEmpty()
            )
        }
    }

    private fun placeholders(ids: List<Long>): String = ids.joinToString(",") { "?" }

    private fun scalar(sql: String): Int = db.rawQuery(sql, null).firstOrNull { it.getInt(0) } ?: 0

    /** `LIKE` treats `%` and `_` as wildcards; a typed query must not become a pattern. */
    private fun escapeLike(input: String): String =
        input.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")

    private data class Head(
        val id: Long,
        val word: String,
        val pronunciation: String?,
        val cefr: String?,
        val partOfSpeech: String?,
        val wordSource: String?
    )

    private data class ExampleRow(
        val id: Long,
        val senseId: Long,
        val sentence: String,
        val blankSentence: String,
        val answer: String
    )

    private companion object {
        const val SEARCH_SELECT = """
            SELECT w.id, w.word, w.pronunciation, w.cefr, w.part_of_speech,
                   (SELECT COUNT(*) FROM senses s WHERE s.word_id = w.id),
                   (SELECT s.meaning_vi FROM senses s WHERE s.word_id = w.id
                    ORDER BY s.sense_order, s.id LIMIT 1)
            FROM words w
        """
        const val SEARCH_ORDER = "ORDER BY w.word"

        /** Column list every [SenseRef] query reuses, so a new query cannot drift. */
        const val SENSE_SELECT = "SELECT s.id, s.word_id, w.word, s.meaning_vi, s.pos, " +
            "s.sense_order, s.cefr FROM senses s JOIN words w ON w.id = s.word_id"

        val toSummary: (Cursor) -> WordSummary = {
            WordSummary(
                it.getLong(0),
                it.getString(1),
                it.getString(2),
                it.getString(3),
                it.getString(4),
                it.getInt(5),
                it.getString(6).orEmpty()
            )
        }

        val toSenseRef: (Cursor) -> SenseRef = {
            SenseRef(
                it.getLong(0), it.getLong(1), it.getString(2), it.getString(3),
                it.getString(4), it.getInt(5), it.getString(6)
            )
        }

        val toExampleRow: (Cursor) -> ExampleRow = {
            ExampleRow(it.getLong(0), it.getLong(1), it.getString(2), it.getString(3), it.getString(4))
        }
    }
}

private inline fun <T> Cursor.collect(mapper: (Cursor) -> T): List<T> = use { cursor ->
    val out = ArrayList<T>(cursor.count)
    while (cursor.moveToNext()) out.add(mapper(cursor))
    out
}

private inline fun <T> Cursor.firstOrNull(mapper: (Cursor) -> T): T? = use { cursor ->
    if (cursor.moveToNext()) mapper(cursor) else null
}
