package com.englishapp.presentation.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.englishapp.domain.model.CEFR_LEVELS
import com.englishapp.domain.model.Lesson
import com.englishapp.domain.model.LessonKey
import com.englishapp.domain.model.ReviewType
import com.englishapp.domain.service.StudyService
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class StudyBrowseUiState(
    val loading: Boolean = true,
    val levels: List<Pair<String, Int>> = emptyList(),
    val lessons: List<Lesson> = emptyList(),
    /** Words already studied per lesson index. */
    val studied: Map<Int, Int> = emptyMap(),
    val error: String? = null
)

/**
 * Backs the two hierarchy screens: a context's CEFR levels, then that level's
 * lessons. Lessons are re-derived from the dictionary every time so the same level
 * always shows the same lesson list; the studied counters come from the user database.
 */
class StudyBrowseViewModel(
    private val study: StudyService,
    private val io: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _state = MutableStateFlow(StudyBrowseUiState())
    val state: StateFlow<StudyBrowseUiState> = _state.asStateFlow()

    fun loadLevels(contextId: Long) {
        viewModelScope.launch {
            _state.value = StudyBrowseUiState(loading = true)
            val loaded = withContext(io) {
                runCatching {
                    val counts = study.levelCounts(contextId)
                    CEFR_LEVELS.mapNotNull { level ->
                        val count = counts[level] ?: 0
                        if (count > 0) level to count else null
                    }
                }
            }
            _state.value = loaded.fold(
                onSuccess = { StudyBrowseUiState(loading = false, levels = it) },
                onFailure = { StudyBrowseUiState(loading = false, error = it.message) }
            )
        }
    }

    fun loadLessons(contextId: Long, cefr: String, reviewType: ReviewType) {
        viewModelScope.launch {
            _state.value = StudyBrowseUiState(loading = true)
            val loaded = withContext(io) {
                runCatching {
                    val lessons = study.lessons(contextId, cefr)
                    val progress = study.lessonProgress(contextId, cefr, reviewType)
                    lessons to lessons.associate { lesson ->
                        val done = progress[lesson.index].orEmpty()
                        lesson.index to lesson.senses.count { it.senseId in done }
                    }
                }
            }
            _state.value = loaded.fold(
                onSuccess = { (lessons, studied) ->
                    StudyBrowseUiState(loading = false, lessons = lessons, studied = studied)
                },
                onFailure = { StudyBrowseUiState(loading = false, error = it.message) }
            )
        }
    }

    /** Forgets the progress of one lesson; the caller navigates into it afterwards. */
    suspend fun resetLesson(key: LessonKey) {
        withContext(io) { study.resetLesson(key) }
    }
}
