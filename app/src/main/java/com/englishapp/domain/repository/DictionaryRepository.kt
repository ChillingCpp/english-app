package com.englishapp.domain.repository

import com.englishapp.domain.model.Context
import com.englishapp.domain.model.Example
import com.englishapp.domain.model.QueueSeedCounts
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
}
