package com.englishapp.data.dictionary

import com.englishapp.data.db.VocabularyDatabase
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

/**
 * Verifies the shipped `vocabulary.sqlite` through the real asset pipeline (Spec §9, "Dictionary
 * repo" row): exact/prefix/case-insensitive search and the example + accepted_answers join.
 *
 * The expected numbers below are the 2026-12-14 build (4,966 words / 24,057 senses / 42,818
 * examples). They are asserted so a silent content regression fails the build instead of shipping.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class SqliteDictionaryRepositoryTest {

    @Test
    fun `counts match the shipped build`() = runTest {
        val counts = repo.counts()
        assertEquals(4_966, counts.totalWords)
        assertEquals(24_057, counts.totalSenses)
        assertEquals(42_818, counts.totalExamples)
    }

    @Test
    fun `dictionary version is read from db_metadata`() = runTest {
        assertEquals("2", repo.dictionaryVersion())
    }

    @Test
    fun `search finds an exact word first`() = runTest {
        val hits = repo.search("achieve", limit = 10)
        assertTrue(hits.isNotEmpty())
        assertEquals("achieve", hits.first().word)
        assertEquals(2, hits.first().senseCount)
    }

    @Test
    fun `search is case insensitive`() = runTest {
        val lower = repo.search("august", limit = 5)
        val upper = repo.search("August", limit = 5)
        assertTrue(lower.isNotEmpty())
        assertEquals(lower.map { it.word }, upper.map { it.word })
        assertEquals("August", lower.first().word) // stored casing wins
    }

    @Test
    fun `search prefix returns every match and keeps the exact word first`() = runTest {
        val hits = repo.search("achi", limit = 50)
        val words = hits.map { it.word }
        assertTrue(words.contains("achieve"))
        assertTrue(words.contains("achievement"))
        assertEquals("achieve", words.first()) // exact "achi" absent -> alphabetical within prefix
    }

    @Test
    fun `search escapes LIKE wildcards`() = runTest {
        assertTrue(repo.search("%", limit = 10).isEmpty())
        assertTrue(repo.search("_", limit = 10).isEmpty())
    }

    @Test
    fun `search returns empty for an unknown query`() = runTest {
        assertTrue(repo.search("zzzqqq", limit = 10).isEmpty())
        assertTrue(repo.search("   ", limit = 10).isEmpty())
    }

    @Test
    fun `getWord loads senses with their contexts`() = runTest {
        val word = repo.getWord("bank")
        assertNotNull(word)
        requireNotNull(word)
        assertEquals("bank", word.word)
        assertTrue(word.senses.isNotEmpty())
        // senses are ordered by sense_order
        assertEquals(word.senses.sortedBy { it.senseOrder }.map { it.id }, word.senses.map { it.id })
        assertTrue(word.senses.all { it.meaningVi.isNotBlank() })
        assertTrue(word.senses.any { it.contexts.isNotEmpty() })
    }

    @Test
    fun `getWord is case insensitive and tolerates surrounding spaces`() = runTest {
        val direct = repo.getWord("bank")
        val spaced = repo.getWord("  BANK ")
        assertEquals(direct?.id, spaced?.id)
    }

    @Test
    fun `getWord returns null for a word outside the dictionary`() = runTest {
        assertNull(repo.getWord("definitelynotaword"))
    }

    @Test
    fun `getExamples joins accepted answers onto the owning example`() = runTest {
        val word = requireNotNull(repo.getWord("achieve"))
        val examples = repo.getExamples(word.senses.first().id)
        assertTrue(examples.isNotEmpty())
        examples.forEach {
            assertEquals(word.senses.first().id, it.senseId)
            assertTrue(it.sentence.isNotBlank())
            assertTrue(it.blankSentence.contains("___"))
            assertTrue(it.answer.isNotBlank())
            // accepted answers never duplicate the primary answer
            assertTrue(it.acceptedAnswers.none { a -> a == it.answer })
        }
    }

    @Test
    fun `getExamples returns empty for an absent sense`() = runTest {
        assertTrue(repo.getExamples(99_999_999L).isEmpty())
    }

    @Test
    fun `contextById and allContexts read the topic labels`() = runTest {
        val all = repo.allContexts()
        assertEquals(158, all.size)
        assertEquals(all.map { it.name }.sorted(), all.map { it.name })
        val first = all.first()
        assertEquals(first, repo.contextById(first.id))
        assertNull(repo.contextById(99_999_999L))
    }

    companion object {
        @Volatile
        private var database: VocabularyDatabase? = null
        @Volatile
        private var repository: SqliteDictionaryRepository? = null

        // Robolectric installs the Android environment per test, so the DB cannot be opened from
        // @BeforeClass; open lazily on first use instead.
        private val repo: SqliteDictionaryRepository
            get() = repository ?: synchronized(this) {
                repository ?: run {
                    val context = RuntimeEnvironment.getApplication()
                    val db = VocabularyDatabase.get(context, versionCode = 1L)
                    database = db
                    SqliteDictionaryRepository(db).also { repository = it }
                }
            }
    }
}
