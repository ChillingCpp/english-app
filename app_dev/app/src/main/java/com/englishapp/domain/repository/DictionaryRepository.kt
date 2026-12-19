package com.englishapp.domain.repository

import com.englishapp.domain.model.Context
import com.englishapp.domain.model.ContextCount
import com.englishapp.domain.model.Example
import com.englishapp.domain.model.QueueSeedCounts
import com.englishapp.domain.model.SenseAlias
import com.englishapp.domain.model.SenseRef
import com.englishapp.domain.model.SenseRelation
import com.englishapp.domain.model.Word
import com.englishapp.domain.model.WordSummary

/**
 * Read-only access to the bundled `vocabulary.sqlite` (Spec §19, §4).
 *
 * Search is exact/prefix/case-insensitive only — no fuzzy matching in the MVP.
 * Every method queries only the rows it needs; the dictionary is never loaded
 * into memory.
 */
interface DictionaryRepository {

    /** Exact matches first, then prefix matches, de-duplicated, capped at [limit]. */
    suspend fun search(query: String, limit: Int = 30): List<WordSummary>

    /** One word with all senses and context labels, null when absent. */
    suspend fun getWord(word: String): Word?

    /** Examples plus accepted alternative answers, ordered as stored. */
    suspend fun getExamples(senseId: Long): List<Example>

    /** Examples of many senses in one query, grouped by sense id. */
    suspend fun examplesFor(senseIds: List<Long>): Map<Long, List<Example>>

    /** A single topic label, null when absent. */
    suspend fun contextById(id: Long): Context?

    /** All topic labels, alphabetically, for deck selection. */
    suspend fun allContexts(): List<Context>

    /** Topic labels with how many senses each covers, most populated first. */
    suspend fun contextsWithCounts(): List<ContextCount>

    /** Row counts for the dashboard; three scalar queries, nothing materialised. */
    suspend fun counts(): QueueSeedCounts

    /** `db_metadata.dictionary_version`, for the asset update check (Spec §21). */
    suspend fun dictionaryVersion(): String?

    /**
     * A page of senses ordered by headword then `sense_order`, for filling the
     * new-item queue (Spec §18). Paged because the caller — not the repository —
     * knows which senses are tracked in `learning.db`.
     */
    suspend fun firstSenses(limit: Int, offset: Int = 0): List<SenseRef>

    /** Synonyms for one sense, strongest tier first. Empty when the sense has none. */
    suspend fun aliases(senseId: Long): List<SenseAlias>

    /** Synonyms of many senses in one query, grouped by sense id. */
    suspend fun aliasesFor(senseIds: List<Long>): Map<Long, List<SenseAlias>>

    /** One sense by id, null when absent (when materialising a due card). */
    suspend fun senseById(senseId: Long): SenseRef?

    /** Many senses by id, in the order the ids were given. */
    suspend fun sensesByIds(ids: List<Long>): List<SenseRef>

    /** Display-only relations (synonyms/antonyms/derived/related) for one sense. */
    suspend fun relations(senseId: Long): List<SenseRelation>

    /**
     * Senses filed under [contextId] at [cefr] level, in stable dictionary order.
     * This is the word pool a lesson is cut from.
     */
    suspend fun sensesByContextAndLevel(contextId: Long, cefr: String): List<SenseRef>

    /** How many senses sit under each CEFR level for [contextId]. */
    suspend fun levelCountsForContext(contextId: Long): Map<String, Int>
}
