package com.englishapp.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.englishapp.domain.model.WordSummary
import com.englishapp.domain.repository.DictionaryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SearchUiState(
    val query: String = "",
    val results: List<WordSummary> = emptyList(),
    val loading: Boolean = false,
    val searched: Boolean = false
)

/**
 * Debounced by hand (`delay` + job cancel) because `Flow.debounce` needs an
 * opt-in annotation.
 */
class SearchViewModel(
    private val dictionary: DictionaryRepository,
    private val limit: Int = 50,
    private val io: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _state = MutableStateFlow(SearchUiState())
    val state: StateFlow<SearchUiState> = _state.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(query: String) {
        _state.update { it.copy(query = query) }
        searchJob?.cancel()
        if (query.isBlank()) {
            _state.update { it.copy(results = emptyList(), loading = false, searched = false) }
            return
        }
        searchJob = viewModelScope.launch {
            delay(DEBOUNCE_MS)
            runSearch(query)
        }
    }

    /** Runs the current query immediately, for the keyboard Search action. */
    fun search() {
        val query = _state.value.query
        if (query.isBlank()) return
        searchJob?.cancel()
        searchJob = viewModelScope.launch { runSearch(query) }
    }

    private suspend fun runSearch(query: String) {
        _state.update { it.copy(loading = true) }
        val results = try {
            withContext(io) { dictionary.search(query.trim(), limit) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emptyList()
        }
        _state.update { it.copy(results = results, loading = false, searched = true) }
    }

    private companion object {
        const val DEBOUNCE_MS = 250L
    }
}
