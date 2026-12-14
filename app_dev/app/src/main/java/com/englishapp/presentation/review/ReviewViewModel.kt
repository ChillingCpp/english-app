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
    val position: Int get() = (index + 1).coerceAtMost(total)
    val answered: Boolean get() = outcome != null

    /** 0f..1f for the progress bar; an empty session counts as complete. */
    val progress: Float get() = if (total == 0) 1f else index.toFloat() / total
}

/**
 * Owns one session: builds the queue, measures how long the answer took and submits it.
 *
 * Only the *scheduling* timestamp lives in the service; every user-facing timestamp is measured
 * here because the ViewModel is what knows when the card appeared and when typing started.
 */
class ReviewViewModel(
    private val service: ReviewService,
    private val clock: () -> Long = System::currentTimeMillis,
    private val dueLimit: Int = 20,
    private val newLimit: Int = 10,
    private val io: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _state = MutableStateFlow(ReviewUiState())
    val state: StateFlow<ReviewUiState> = _state.asStateFlow()

    private var started = false

    fun start(reviewType: ReviewType) {
        if (started) return
        started = true
        _state.update { it.copy(loading = true) }
        viewModelScope.launch {
            try {
                val items = withContext(io) {
                    service.buildQueue(QueueConfig(reviewType, dueLimit, newLimit))
                }
                val now = clock()
                _state.update {
                    it.copy(
                        loading = false,
                        items = items,
                        index = 0,
                        presentedAt = now,
                        finished = items.isEmpty()
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(loading = false, finished = true, error = e.message ?: "Không tải được thẻ")
                }
            }
        }
    }

    /** Typed modes only. */
    fun onInputChange(text: String) {
        _state.update {
            if (it.answered) it
            else it.copy(input = text, firstAttemptAt = if (it.firstAttemptAt == 0L) clock() else it.firstAttemptAt)
        }
    }

    /** Flashcard only: show the answer before the learner grades themselves. */
    fun reveal() {
        _state.update { if (it.answered) it else it.copy(revealed = true) }
    }

    /** Typed modes: grade the input. */
    fun submit() {
        val state = _state.value
        val item = state.current ?: return
        if (state.answered || state.loading) return
        submit(item, state, selfRating = null)
    }

    /** Flashcard: grade the self-report. */
    fun rate(rating: Rating) {
        val state = _state.value
        val item = state.current ?: return
        if (state.answered || state.loading) return
        submit(item, state, selfRating = rating)
    }

    fun next() {
        val state = _state.value
        if (!state.answered) return
        val nextIndex = state.index + 1
        _state.update {
            it.copy(
                index = nextIndex,
                presentedAt = clock(),
                firstAttemptAt = 0,
                input = "",
                revealed = false,
                outcome = null,
                finished = nextIndex >= it.items.size
            )
        }
    }

    private fun submit(item: ReviewItem, state: ReviewUiState, selfRating: Rating?) {
        _state.update { it.copy(loading = true) }
        viewModelScope.launch {
            val answeredAt = clock()
            val firstAttemptMs = state.firstAttemptAt
                .takeIf { it > 0 && it >= state.presentedAt }
                ?.minus(state.presentedAt)
            try {
                val outcome = service.submit(
                    item,
                    ReviewSubmission(
                        presentedAt = state.presentedAt,
                        answeredAt = answeredAt,
                        userAnswer = state.input.takeUnless { selfRating != null },
                        attemptCount = 1,
                        firstAttemptTimeMs = firstAttemptMs,
                        selfRating = selfRating
                    )
                )
                _state.update { it.copy(loading = false, outcome = outcome) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(loading = false, error = e.message ?: "Không lưu được câu trả lời")
                }
            }
        }
    }
}
