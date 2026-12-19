package com.englishapp.domain.repository

import com.englishapp.domain.model.GrammarExercise
import com.englishapp.domain.model.GrammarItem
import com.englishapp.domain.model.GrammarPoint

/** Read-only access to the bundled `grammar.sqlite`. */
interface GrammarRepository {
    /** Points in learning order, optionally narrowed to one CEFR level (null = all). */
    suspend fun points(cefr: String? = null): List<GrammarPoint>

    suspend fun pointBySlug(slug: String): GrammarPoint?

    suspend fun pointById(id: Long): GrammarPoint?

    suspend fun items(pointId: Long): List<GrammarItem>

    suspend fun exercises(pointId: Long): List<GrammarExercise>

    suspend fun totalPoints(): Int
}
