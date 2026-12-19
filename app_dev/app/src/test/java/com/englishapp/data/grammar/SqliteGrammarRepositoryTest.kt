package com.englishapp.data.grammar

import com.englishapp.data.db.GrammarDatabase
import com.englishapp.domain.model.GrammarExerciseType
import com.englishapp.domain.model.GrammarItemKind
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Verifies the shipped `grammar.sqlite` through the real asset pipeline. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class SqliteGrammarRepositoryTest {

    @Test
    fun `seed build has three A1 points in learning order`() = runTest {
        assertEquals(3, repo.totalPoints())
        val points = repo.points()
        assertEquals(listOf("subject-pronouns", "verb-to-be", "articles-a-an"), points.map { it.slug })
        assertEquals(listOf("A1", "A1", "A1"), points.map { it.cefr })
        assertEquals(listOf(1, 2, 3), points.map { it.sortOrder })
    }

    @Test
    fun `cefr filter narrows the list`() = runTest {
        assertEquals(3, repo.points("A1").size)
        assertTrue(repo.points("B2").isEmpty())
    }

    @Test
    fun `point lookup by slug and id`() = runTest {
        val point = requireNotNull(repo.pointBySlug("verb-to-be"))
        assertEquals("The verb 'to be': am, is, are", point.titleEn)
        assertEquals("Động từ to be: am, is, are", point.titleVi)
        assertEquals("We are in the same class.", point.exampleSentence)
        assertEquals(point, repo.pointById(point.id))
        assertNull(repo.pointBySlug("no-such-point"))
    }

    @Test
    fun `items are ordered by position and keep their kinds`() = runTest {
        val point = requireNotNull(repo.pointBySlug("subject-pronouns"))
        val items = repo.items(point.id)
        assertTrue(items.size >= 6)
        assertEquals(items.map { it.position }, items.indices.map { it + 1 })
        assertTrue(items.any { it.kind == GrammarItemKind.STRUCTURE })
        assertTrue(items.any { it.kind == GrammarItemKind.VI_MISTAKE })
        assertEquals("verb-to-be", items.single { it.kind == GrammarItemKind.RELATED }.relatedSlug)
    }

    @Test
    fun `exercises keep their type and raw options json`() = runTest {
        val point = requireNotNull(repo.pointBySlug("verb-to-be"))
        val exercises = repo.exercises(point.id)
        assertEquals(6, exercises.size)
        assertEquals(exercises.map { it.position }, exercises.indices.map { it + 1 })
        assertTrue(exercises.any { it.type == GrammarExerciseType.MCQ })
        assertTrue(exercises.any { it.type == GrammarExerciseType.ORDER })
        val mcq = exercises.single { it.type == GrammarExerciseType.MCQ }
        assertNotNull(mcq.optionsJson)
        assertTrue(mcq.optionsJson!!.contains("\"correct\": true"))
        assertEquals("is", mcq.answer)
    }

    private companion object {
        private var database: GrammarDatabase? = null
        private var repository: SqliteGrammarRepository? = null

        private val repo: SqliteGrammarRepository
            get() = repository ?: synchronized(this) {
                repository ?: run {
                    val context = RuntimeEnvironment.getApplication()
                    val db = GrammarDatabase.get(context, versionCode = 1L)
                    database = db
                    SqliteGrammarRepository(db).also { repository = it }
                }
            }
    }
}
