package com.englishapp.presentation.search

import com.englishapp.domain.model.Context
import com.englishapp.domain.model.ContextCount
import com.englishapp.domain.model.SenseRelation
import com.englishapp.domain.model.Example
import com.englishapp.domain.model.QueueSeedCounts
import com.englishapp.domain.model.SenseAlias
import com.englishapp.domain.model.SenseRef
import com.englishapp.domain.model.Word
import com.englishapp.domain.model.WordSummary
import com.englishapp.domain.repository.DictionaryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun hit(word: String) = WordSummary(
        id = word.hashCode().toLong(),
        word = word,
        pronunciation = null,
        cefr = "B1",
        partOfSpeech = "N",
        senseCount = 1,
        firstMeaningVi = "nghĩa"
    )

    @Test
    fun `only the last keystroke within the debounce window searches`() = runTest(dispatcher) {
        val dictionary = FakeDictionary()
        val vm = SearchViewModel(dictionary, io = dispatcher)

        vm.onQueryChange("a")
        vm.onQueryChange("ap")
        vm.onQueryChange("app")
        advanceUntilIdle()

        assertEquals(listOf("app"), dictionary.queries)
        assertEquals(1, vm.state.value.results.size)
        assertTrue(vm.state.value.searched)
        assertFalse(vm.state.value.loading)
    }

    @Test
    fun `a blank query clears results without touching the repository`() = runTest(dispatcher) {
        val dictionary = FakeDictionary()
        val vm = SearchViewModel(dictionary, io = dispatcher)

        vm.onQueryChange("app")
        advanceUntilIdle()
        vm.onQueryChange("   ")
        advanceUntilIdle()

        assertEquals(listOf("app"), dictionary.queries)
        assertTrue(vm.state.value.results.isEmpty())
        assertFalse(vm.state.value.searched)
    }

    @Test
    fun `query is trimmed before it reaches the repository`() = runTest(dispatcher) {
        val dictionary = FakeDictionary()
        val vm = SearchViewModel(dictionary, io = dispatcher)

        vm.onQueryChange("  river  ")
        advanceUntilIdle()

        assertEquals(listOf("river"), dictionary.queries)
    }

    private inner class FakeDictionary : DictionaryRepository {
        val queries = mutableListOf<String>()

        override suspend fun search(query: String, limit: Int): List<WordSummary> {
            queries += query
            return listOf(hit(query))
        }

        override suspend fun getWord(word: String): Word? = null
        override suspend fun getExamples(senseId: Long): List<Example> = emptyList()
        override suspend fun examplesFor(senseIds: List<Long>): Map<Long, List<Example>> = emptyMap()
        override suspend fun aliasesFor(senseIds: List<Long>): Map<Long, List<SenseAlias>> = emptyMap()
        override suspend fun sensesByIds(ids: List<Long>): List<SenseRef> = emptyList()
        override suspend fun contextById(id: Long): Context? = null
        override suspend fun allContexts(): List<Context> = emptyList()
        override suspend fun counts() = QueueSeedCounts(0, 0, 0)
        override suspend fun dictionaryVersion(): String? = "2"
        override suspend fun firstSenses(limit: Int, offset: Int): List<SenseRef> = emptyList()
        override suspend fun aliases(senseId: Long): List<SenseAlias> = emptyList()
        override suspend fun senseById(senseId: Long): SenseRef? = null

        override suspend fun relations(senseId: Long): List<SenseRelation> = emptyList()

        override suspend fun contextsWithCounts(): List<ContextCount> = emptyList()

        override suspend fun sensesByContextAndLevel(
            contextId: Long,
            cefr: String
        ): List<SenseRef> = emptyList()

        override suspend fun levelCountsForContext(contextId: Long): Map<String, Int> =
            emptyMap()
    }
}
