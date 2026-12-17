package com.englishapp.presentation.word

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.englishapp.domain.model.SenseRelation
import com.englishapp.domain.model.Word
import com.englishapp.domain.repository.DictionaryRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class WordDetailUiState(
    val loading: Boolean = true,
    val word: Word? = null,
    /** senseId -> its display relations. */
    val relations: Map<Long, List<SenseRelation>> = emptyMap(),
    val error: String? = null
)

/** Full entry for one headword: every sense, its contexts and its relations. */
class WordDetailViewModel(
    private val dictionary: DictionaryRepository,
    private val io: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _state = MutableStateFlow(WordDetailUiState())
    val state: StateFlow<WordDetailUiState> = _state.asStateFlow()

    fun load(word: String) {
        viewModelScope.launch {
            _state.value = WordDetailUiState(loading = true)
            val loaded = withContext(io) {
                runCatching {
                    val entry = dictionary.getWord(word)
                    val relations = entry?.senses.orEmpty()
                        .associate { it.id to dictionary.relations(it.id) }
                    entry to relations
                }
            }
            _state.value = loaded.fold(
                onSuccess = { (entry, relations) ->
                    WordDetailUiState(loading = false, word = entry, relations = relations)
                },
                onFailure = { WordDetailUiState(loading = false, error = it.message) }
            )
        }
    }
}
