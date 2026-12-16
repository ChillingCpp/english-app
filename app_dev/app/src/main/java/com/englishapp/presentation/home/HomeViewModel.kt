package com.englishapp.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.englishapp.domain.model.ContextCount
import com.englishapp.domain.model.ReviewType
import com.englishapp.domain.repository.DictionaryRepository
import com.englishapp.domain.repository.LearningRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class HomeUiState(
    val loading: Boolean = true,
    val totalWords: Int = 0,
    val totalSenses: Int = 0,
    val totalExamples: Int = 0,
    val due: Map<ReviewType, Int> = emptyMap(),
    val tracked: Map<ReviewType, Int> = emptyMap(),
    val dictionaryVersion: String? = null,
    val contexts: List<ContextCount> = emptyList()
) {
    val studied: Int get() = tracked.values.maxOrNull() ?: 0
}

/** Dashboard numbers plus the topic list for the study hierarchy (Spec §4, §8). */
class HomeViewModel(
    private val dictionary: DictionaryRepository,
    private val learning: LearningRepository,
    private val io: CoroutineDispatcher = Dispatchers.IO,
    private val clock: () -> Long = System::currentTimeMillis
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            // First touch of `dictionary` installs the asset copy, never on the main thread.
            val loaded = withContext(io) {
                val counts = dictionary.counts()
                val now = clock()
                HomeUiState(
                    loading = false,
                    totalWords = counts.totalWords,
                    totalSenses = counts.totalSenses,
                    totalExamples = counts.totalExamples,
                    due = ReviewType.entries.associateWith { learning.dueCount(now, it) },
                    tracked = ReviewType.entries.associateWith { learning.trackedSenseIds(it).size },
                    dictionaryVersion = runCatching { dictionary.dictionaryVersion() }.getOrNull(),
                    contexts = dictionary.contextsWithCounts()
                )
            }
            _state.value = loaded
        }
    }
}
