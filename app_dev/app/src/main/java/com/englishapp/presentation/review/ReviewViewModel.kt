package com.englishapp.presentation.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.englishapp.domain.model.QueueConfig
import com.englishapp.domain.model.Rating
import com.englishapp.domain.model.ReviewItem
import com.englishapp.domain.model.ReviewOutcome
import com.englishapp.domain.model.ReviewSubmission
import com.englishapp.domain.model.ReviewType
import com.englishapp.domain.service.ReviewService
import com.englishapp.domain.service.StudyService
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ReviewUiState(
    val loading: Boolean = true,
    val items: List<ReviewItem> = emptyList(),
    val index: Int = 0,
    val presentedAt: Long = 0,
    val firstAttemptAt: Long = 0,
    val input: String = "",
    val revealed: Boolean = false,
    val outcome: ReviewOutcome? = null,
    val finished: Boolean = false,
    val error: String? = null
) {
    val current: ReviewItem? get() = items.getOrNull(index)
    val total: Int get() = items.size
    val position: Int get() = if (items.isEmpty()) 0 else index + 1
    val answered: Boolean get() = outcome != null
    val progress: Float get() = if (items.isEmpty()) 0f else index.toFloat() / items.size
}

/**
 * Drives one study session. A session is either a review batch (due + new) or a
 * lesson cut from the dictionary — both end up as a plain list of [ReviewItem].
 *
 * Grading is always the learner's own choice of the four SM-2 ratings: the typed
 * modes only reveal the expected answer, and nothing is persisted until a rating
 * is picked. That keeps the schedule honest (Spec §13–14, SuperTask #8).
 */
class ReviewViewModel(
    private val service: ReviewService,
    private val clock: () -> Long = System::currentTimeMillis,
    private val dueLimit: Int = 40,
    private val newLimit: Int = 10,
    private val io: CoroutineDispatcher = Dispatchers.IO,
    private val study: StudyService? = null
) : ViewModel() {

    private val _state = MutableStateFlow(ReviewUiState())
    val state: StateFlow<ReviewUiState> = _state.asStateFlow()

    private var started = false

    /** Review batch: due cards first, then unseen senses. */
    fun start(reviewType: ReviewType) {
        if (started) return
        started = true
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val items = withContext(io) {
                runCatching { service.buildQueue(QueueConfig(reviewType, dueLimit, newLimit)) }
            }
            items.onSuccess { present(it) }
                .onFailure { _state.update { s -> s.copy(loading = false, error = it.message) } }
        }
    }

    /** Lesson: the words are already chosen and already shuffled by the service. */
    fun startLesson(contextId: Long, cefr: String, lessonIndex: Int, reviewType: ReviewType) {
        if (started) return
        started = true
        val studyService = study
        if (studyService == null) {
            _state.update { it.copy(loading = false, error = "Thiếu dịch vụ bài học") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val items = withContext(io) {
                runCatching {
                    studyService.startLesson(contextId, cefr, lessonIndex, reviewType)
                }
            }
            items.onSuccess { present(it) }
                .onFailure { _state.update { s -> s.copy(loading = false, error = it.message) } }
        }
    }

    private fun present(items: List<ReviewItem>) {
        _state.value = ReviewUiState(
            loading = false,
            items = items,
            index = 0,
            presentedAt = clock(),
            finished = items.isEmpty()
        )
    }

    fun onInputChange(text: String) {
        _state.update { s ->
            if (s.revealed || s.answered) s
            else s.copy(input = text, firstAttemptAt = if (s.firstAttemptAt == 0L) clock() else s.firstAttemptAt)
        }
    }

    /** Typed modes: show the expected answer without grading it. */
    fun reveal() {
        _state.update { if (it.current == null) it else it.copy(revealed = true) }
    }

    /** Self-report flashcard: learner says they knew it, then picks a rating. */
    fun submit() = reveal()

    /** Persists the answer with the rating the learner chose, then shows the outcome. */
    fun rate(rating: Rating) {
        val state = _state.value
        val item = state.current ?: return
        if (state.outcome != null) return
        val now = clock()
        val retrievalMs = state.firstAttemptAt.takeIf { it > 0 }?.let { (now - it).coerceAtLeast(0) }
        val submission = ReviewSubmission(
            presentedAt = state.presentedAt,
            answeredAt = now,
            userAnswer = state.input.ifBlank { null },
            attemptCount = 1,
            firstAttemptTimeMs = retrievalMs,
            selfRating = rating
        )
        viewModelScope.launch {
            val result = withContext(io) { runCatching { service.submit(item, submission) } }
            result.onSuccess { outcome -> _state.update { it.copy(outcome = outcome, revealed = true) } }
                .onFailure { _state.update { s -> s.copy(error = it.message) } }
        }
    }

    fun next() {
        _state.update { s ->
            val nextIndex = s.index + 1
            if (nextIndex >= s.items.size) {
                s.copy(index = nextIndex, finished = true, input = "", revealed = false, outcome = null)
            } else {
                s.copy(
                    index = nextIndex,
                    presentedAt = clock(),
                    firstAttemptAt = 0,
                    input = "",
                    revealed = false,
                    outcome = null
                )
            }
        }
    }
}
