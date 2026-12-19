package com.englishapp.presentation.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.englishapp.domain.model.AnswerOutcome
import com.englishapp.domain.model.LessonKey
import com.englishapp.domain.model.LessonSession
import com.englishapp.domain.model.QueueConfig
import com.englishapp.domain.model.Rating
import com.englishapp.domain.model.ReviewItem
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
    val feedback: AnswerOutcome? = null,
    val checking: Boolean = false,
    val selectedRating: Rating? = null,
    val committing: Boolean = false,
    val finished: Boolean = false,
    val error: String? = null,
    val lessonTotal: Int = 0,
    val lessonCompleted: Int = 0
) {
    val current: ReviewItem? get() = items.getOrNull(index)
    val total: Int get() = items.size
    val position: Int get() = if (items.isEmpty()) 0 else index + 1
    val progress: Float get() = if (items.isEmpty()) 0f else index.toFloat() / items.size

    /** Progress inside the lesson (words already studied / lesson size); 0 outside lessons. */
    val lessonProgress: Float
        get() = if (lessonTotal == 0) 0f else lessonCompleted.toFloat() / lessonTotal
    val isLesson: Boolean get() = lessonTotal > 0
}

/**
 * Drives one study session. A session is either a review batch (due + new) or a
 * lesson cut from the dictionary — both end up as a plain list of [ReviewItem].
 *
 * Grading is always the learner's own choice of the four SM-2 ratings: the typed
 * modes only reveal the expected answer, and nothing is persisted until a rating
 * is picked. That keeps the schedule honest (Spec §13–14, SuperTask #8).
 *
 * In the typed modes the typed answer is also checked when the answer is revealed, so the
 * learner immediately sees whether the answer was right; the rating still decides the schedule.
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
    private var lessonKey: LessonKey? = null

    /** Review batch: due cards first, then unseen senses. */
    fun start(reviewType: ReviewType) = begin {
        Session(service.buildQueue(QueueConfig(reviewType, dueLimit, newLimit)))
    }

    /** Lesson: resumes where the learner left off, the service keeps the words still to study. */
    fun startLesson(key: LessonKey) {
        val service = study
        if (service == null) {
            _state.update { it.copy(loading = false, error = "Thiếu dịch vụ bài học") }
            return
        }
        lessonKey = key
        begin { service.startLesson(key).asSession() }
    }

    /** Clears the lesson progress and starts the lesson again from the first word. */
    fun restartLesson() {
        val key = lessonKey ?: return
        val service = study ?: return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            withContext(io) { runCatching { service.resetLesson(key); service.startLesson(key) } }
                .onSuccess { present(it.asSession()) }
                .onFailure { e -> _state.update { it.copy(loading = false, error = e.message) } }
        }
    }

    /** Runs [load] once, so recomposition can never rebuild the same session. */
    private fun begin(load: suspend () -> Session) {
        if (started) return
        started = true
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            withContext(io) { runCatching { load() } }
                .onSuccess { present(it) }
                .onFailure { e -> _state.update { it.copy(loading = false, error = e.message) } }
        }
    }

    private fun present(session: Session) {
        _state.value = ReviewUiState(
            loading = false,
            items = session.cards,
            index = 0,
            presentedAt = clock(),
            finished = session.cards.isEmpty(),
            lessonTotal = session.lessonTotal,
            lessonCompleted = session.lessonCompleted
        )
    }

    fun onInputChange(text: String) {
        _state.update { s ->
            if (s.revealed || s.committing) s
            else s.copy(input = text, firstAttemptAt = if (s.firstAttemptAt == 0L) clock() else s.firstAttemptAt)
        }
    }

    /** Typed modes: show the expected answer and check the typed answer against it. */
    fun reveal() {
        val state = _state.value
        val item = state.current ?: return
        val answer = state.input.trim()
        if (item.reviewType == ReviewType.FLASHCARD || answer.isEmpty()) {
            _state.update {
                if (it.current == null) it
                else it.copy(revealed = true, feedback = null, checking = false)
            }
            return
        }
        _state.update {
            if (it.current == null) it
            else it.copy(revealed = true, feedback = null, checking = true)
        }
        viewModelScope.launch {
            val result = withContext(io) { runCatching { service.evaluate(item, answer) } }
            result.onSuccess { outcome -> _state.update { it.copy(checking = false, feedback = outcome) } }
                .onFailure { e -> _state.update { it.copy(checking = false, error = e.message) } }
        }
    }

    /** Self-report flashcard: learner says they knew it, then picks a rating. */
    fun submit() = reveal()

    /** Selects a rating without saving it; the learner can still change their choice. */
    fun rate(rating: Rating) {
        _state.update { state ->
            if (state.current == null || state.committing) state
            else state.copy(selectedRating = rating)
        }
    }

    /** Saves the currently selected rating and advances only after the save succeeds. */
    fun next() {
        val state = _state.value
        val item = state.current ?: return
        val rating = state.selectedRating ?: return
        if (state.committing) return

        val now = clock()
        val retrievalMs = state.firstAttemptAt.takeIf { it > 0 }?.let { (now - it).coerceAtLeast(0) }
        val submission = ReviewSubmission(
            presentedAt = state.presentedAt,
            answeredAt = now,
            userAnswer = state.input.ifBlank { null },
            attemptCount = 1,
            firstAttemptTimeMs = retrievalMs,
            selfRating = rating,
            lessonKey = lessonKey
        )
        _state.update { it.copy(committing = true, error = null) }
        viewModelScope.launch {
            val result = withContext(io) { runCatching { service.submit(item, submission) } }
            result.onSuccess {
                _state.update { current ->
                    current.advance(
                        clock = clock,
                        lessonCompleted = if (lessonKey == null) current.lessonCompleted
                        else (current.lessonCompleted + 1).coerceAtMost(current.lessonTotal)
                    )
                }
            }.onFailure { e ->
                _state.update { it.copy(committing = false, error = e.message) }
            }
        }
    }

    private fun ReviewUiState.advance(clock: () -> Long, lessonCompleted: Int = this.lessonCompleted): ReviewUiState {
        val nextIndex = index + 1
        val common = copy(
            index = nextIndex,
            presentedAt = if (nextIndex < items.size) clock() else presentedAt,
            firstAttemptAt = 0,
            input = "",
            revealed = false,
            feedback = null,
            checking = false,
            selectedRating = null,
            committing = false,
            lessonCompleted = lessonCompleted
        )
        return if (nextIndex >= items.size) common.copy(finished = true) else common
    }

    /** The cards of one session plus the lesson counters (0 outside lessons). */
    private data class Session(
        val cards: List<ReviewItem>,
        val lessonTotal: Int = 0,
        val lessonCompleted: Int = 0
    )

    private fun LessonSession.asSession() = Session(cards, totalCount, completedCount)
}
