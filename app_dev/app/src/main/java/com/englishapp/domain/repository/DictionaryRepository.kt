package com.englishapp.domain.repository

import com.englishapp.domain.model.Context
import com.englishapp.domain.model.Example
import com.englishapp.domain.model.QueueSeedCounts
import com.englishapp.domain.model.SenseAlias
import com.englishapp.domain.model.SenseRef
import com.englishapp.domain.model.Word
import com.englishapp.domain.model.WordSummary

/**
 * Read-only access to the bundled `vocabulary.sqlite` (Spec §19, §4).
 *
 * Search is exact/prefix/case-insensitive only — no fuzzy matching in the MVP. Every method
 * queries only the rows it needs; the dictionary is never loaded into memory.
 */
interface DictionaryRepository {

    /** Exact matches first, then prefix matches, de-duplicated, capped at [limit]. */
    suspend fun search(query: String, limit: Int = 30): List<WordSummary>

    /** A word with all of its senses and their context labels, or null when absent. */
    suspend fun getWord(word: String): Word?

    /** Examples plus their accepted alternative answers, ordered as stored. */
    suspend fun getExamples(senseId: Long): List<Example>

    /** A single topic label, or null when absent. */
    suspend fun contextById(id: Long): Context?

    /** All topic labels, alphabetically — used for deck selection. */
    suspend fun allContexts(): List<Context>

    /** Row counts for the dashboard; three scalar queries, nothing materialised. */
    suspend fun counts(): QueueSeedCounts

    /** `db_metadata.dictionary_version`, used by the asset update check (Spec §21). */
    suspend fun dictionaryVersion(): String?

    /**
     * A page of senses ordered by headword then `sense_order`, for filling a new-item queue
     * (Spec §18). Paged because the caller — not this repository — knows which senses are
     * already tracked in `learning.db`; nothing is materialised beyond the page.
     */
    suspend fun firstSenses(limit: Int, offset: Int = 0): List<SenseRef>

    /** Synonyms of one sense, strongest tier first. Empty when the sense has none. */
    suspend fun aliases(senseId: Long): List<SenseAlias>

    /** One sense by id, or null when absent — used when materialising a due card. */
    suspend fun senseById(senseId: Long): SenseRef?
}
