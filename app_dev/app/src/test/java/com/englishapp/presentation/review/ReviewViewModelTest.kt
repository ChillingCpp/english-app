package com.englishapp.presentation.review

import com.englishapp.domain.model.AnswerOutcome
import com.englishapp.domain.model.AnswerSet
import com.englishapp.domain.model.LearningState
import com.englishapp.domain.model.Lesson
import com.englishapp.domain.model.LessonKey
import com.englishapp.domain.model.LessonSession
import com.englishapp.domain.model.MatchSource
import com.englishapp.domain.model.QueueConfig
import com.englishapp.domain.model.Rating
import com.englishapp.domain.model.ReviewItem
import com.englishapp.domain.model.ReviewOutcome
import com.englishapp.domain.model.ReviewSubmission
import com.englishapp.domain.model.ReviewType
import com.englishapp.domain.model.SenseRef
import com.englishapp.domain.service.ReviewService
import com.englishapp.domain.service.StudyService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ReviewViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private var now = 1_000_000L

    private fun item(id: Long, type: ReviewType) = ReviewItem(
        senseId = id,
        wordId = id,
        word = "word$id",
        meaningVi = "nghĩa$id",
        reviewType = type,
        isNew = false,
        promptText = "word$id",
        answer = AnswerSet(primary = "nghĩa$id")
    )

    private fun viewModel(service: ReviewService) =
        ReviewViewModel(service, clock = { now }, dueLimit = 5, newLimit = 5, io = dispatcher)

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `start builds the queue and stamps the card`() = runTest(dispatcher) {
        val service = FakeService(listOf(item(1, ReviewType.EN_VI), item(2, ReviewType.EN_VI)))
        val vm = viewModel(service)

        vm.start(ReviewType.EN_VI)
        advanceUntilIdle()

        val state = vm.state.value
        assertFalse(state.loading)
        assertEquals(2, state.total)
        assertEquals(1_000_000L, state.presentedAt)
        assertEquals(ReviewType.EN_VI, service.lastConfig!!.reviewType)
        assertFalse(state.finished)
    }

    @Test
    fun `typed submit reveals and the learner's rating is what gets persisted`() = runTest(dispatcher) {
        val service = FakeService(listOf(item(1, ReviewType.EN_VI)))
        val vm = viewModel(service)
        vm.start(ReviewType.EN_VI)
        advanceUntilIdle()

        now = 1_001_500
        vm.onInputChange("ngh")
        now = 1_002_500
        vm.onInputChange("nghĩa1")
        vm.submit()
        advanceUntilIdle()

        // Nothing is graded until a rating is picked (SuperTask #8).
        assertTrue(service.submissions.isEmpty())
        assertTrue(vm.state.value.revealed)

        vm.rate(Rating.GOOD)
        advanceUntilIdle()
        assertTrue(service.submissions.isEmpty())
        assertEquals(Rating.GOOD, vm.state.value.selectedRating)
        vm.next()
        advanceUntilIdle()

        val submitted = service.submissions.single()
        assertEquals("nghĩa1", submitted.userAnswer)
        assertEquals(1_000L, submitted.firstAttemptTimeMs)
        assertEquals(2_500L, submitted.answeredAt - submitted.presentedAt)
        assertEquals(Rating.GOOD, submitted.selfRating)
        assertTrue(vm.state.value.finished)
    }

    @Test
    fun `next clears the answer and finishes on the last card`() = runTest(dispatcher) {
        val service = FakeService(listOf(item(1, ReviewType.EN_VI)))
        val vm = viewModel(service)
        vm.start(ReviewType.EN_VI)
        advanceUntilIdle()

        vm.onInputChange("nghĩa1")
        vm.rate(Rating.EASY)
        advanceUntilIdle()
        vm.next()
        advanceUntilIdle()

        val state = vm.state.value
        assertTrue(state.finished)
        assertEquals("", state.input)
        assertEquals(1f, state.progress)
        assertNull(state.current)
    }

    @Test
    fun `flashcard reveals then sends a self rating without user text`() = runTest(dispatcher) {
        val service = FakeService(listOf(item(1, ReviewType.FLASHCARD)))
        val vm = viewModel(service)
        vm.start(ReviewType.FLASHCARD)
        advanceUntilIdle()

        assertFalse(vm.state.value.revealed)
        vm.reveal()
        assertTrue(vm.state.value.revealed)

        vm.rate(Rating.EASY)
        advanceUntilIdle()
        vm.next()
        advanceUntilIdle()

        val submitted = service.submissions.single()
        assertEquals(Rating.EASY, submitted.selfRating)
        assertNull(submitted.userAnswer)
    }

    @Test
    fun `double rate only records once`() = runTest(dispatcher) {
        val service = FakeService(listOf(item(1, ReviewType.EN_VI)))
        val vm = viewModel(service)
        vm.start(ReviewType.EN_VI)
        advanceUntilIdle()

        vm.onInputChange("nghĩa1")
        vm.rate(Rating.GOOD)
        advanceUntilIdle()
        vm.rate(Rating.EASY)
        advanceUntilIdle()

        // Choosing a rating saves nothing, and the last choice wins.
        assertTrue(service.submissions.isEmpty())
        assertEquals(Rating.EASY, vm.state.value.selectedRating)

        vm.next()
        advanceUntilIdle()
        vm.next()
        advanceUntilIdle()

        assertEquals(1, service.submissions.size)
        assertEquals(Rating.EASY, service.submissions.single().selfRating)
    }

    @Test
    fun `the rating can be changed until the learner presses next`() = runTest(dispatcher) {
        val service = FakeService(listOf(item(1, ReviewType.EN_VI)))
        val vm = viewModel(service)
        vm.start(ReviewType.EN_VI)
        advanceUntilIdle()

        vm.reveal()
        vm.rate(Rating.AGAIN)
        assertEquals(Rating.AGAIN, vm.state.value.selectedRating)
        vm.rate(Rating.HARD)
        assertEquals(Rating.HARD, vm.state.value.selectedRating)
        vm.rate(Rating.EASY)
        assertEquals(Rating.EASY, vm.state.value.selectedRating)

        vm.next()
        advanceUntilIdle()

        assertEquals(Rating.EASY, service.submissions.single().selfRating)
        assertNull(vm.state.value.selectedRating)
    }

    @Test
    fun `next without a rating records nothing and stays on the same card`() = runTest(dispatcher) {
        val service = FakeService(listOf(item(1, ReviewType.EN_VI), item(2, ReviewType.EN_VI)))
        val vm = viewModel(service)
        vm.start(ReviewType.EN_VI)
        advanceUntilIdle()

        vm.next()
        advanceUntilIdle()

        assertTrue(service.submissions.isEmpty())
        assertEquals(0, vm.state.value.index)
    }

    @Test
    fun `an empty queue finishes immediately`() = runTest(dispatcher) {
        val vm = viewModel(FakeService(emptyList()))
        vm.start(ReviewType.VI_EN)
        advanceUntilIdle()

        val state = vm.state.value
        assertTrue(state.finished)
        assertTrue(state.items.isEmpty())
        assertNull(state.current)
    }

    @Test
    fun `start is idempotent so recomposition cannot rebuild the session`() = runTest(dispatcher) {
        val service = FakeService(listOf(item(1, ReviewType.EN_VI)))
        val vm = viewModel(service)

        vm.start(ReviewType.EN_VI)
        advanceUntilIdle()
        vm.start(ReviewType.EN_VI)
        advanceTimeBy(1)
        advanceUntilIdle()

        assertEquals(1, service.builds)
    }

    @Test
    fun `reveal tells the learner whether the typed answer is correct`() = runTest(dispatcher) {
        val service = FakeService(listOf(item(1, ReviewType.EN_VI), item(2, ReviewType.EN_VI)))
        val vm = viewModel(service)
        vm.start(ReviewType.EN_VI)
        advanceUntilIdle()

        vm.onInputChange("sai rồi")
        vm.submit()
        advanceUntilIdle()

        assertTrue(vm.state.value.revealed)
        assertEquals(AnswerOutcome.Incorrect, vm.state.value.feedback)

        vm.rate(Rating.AGAIN)
        vm.next()
        advanceUntilIdle()
        vm.onInputChange("nghĩa2")
        vm.submit()
        advanceUntilIdle()

        assertEquals(
            AnswerOutcome.Correct("nghĩa2", MatchSource.PRIMARY),
            vm.state.value.feedback
        )
    }

    @Test
    fun `a flashcard is revealed without grading a typed answer`() = runTest(dispatcher) {
        val vm = viewModel(FakeService(listOf(item(1, ReviewType.FLASHCARD))))
        vm.start(ReviewType.FLASHCARD)
        advanceUntilIdle()

        vm.reveal()
        advanceUntilIdle()

        assertTrue(vm.state.value.revealed)
        assertNull(vm.state.value.feedback)
    }

    @Test
    fun `a lesson counts studied words and a restart clears the lesson`() = runTest(dispatcher) {
        val service = FakeService(emptyList())
        val study = FakeStudy(listOf(item(1, ReviewType.VI_EN)))
        val vm = ReviewViewModel(
            service,
            clock = { now },
            dueLimit = 5,
            newLimit = 5,
            io = dispatcher,
            study = study
        )
        val key = LessonKey(1L, "A1", 0, ReviewType.VI_EN)

        vm.startLesson(key)
        advanceUntilIdle()

        assertTrue(vm.state.value.isLesson)
        assertEquals(1, vm.state.value.lessonTotal)
        assertEquals(0, vm.state.value.lessonCompleted)

        vm.rate(Rating.GOOD)
        advanceUntilIdle()
        vm.next()
        advanceUntilIdle()

        assertEquals(key, service.submissions.single().lessonKey)
        assertEquals(1, vm.state.value.lessonCompleted)
        assertEquals(1f, vm.state.value.lessonProgress, 0.001f)

        vm.restartLesson()
        advanceUntilIdle()

        assertEquals(1, study.resets)
        assertEquals(2, study.starts)
        assertEquals(0, vm.state.value.lessonCompleted)
    }

    private class FakeService(private val items: List<ReviewItem>) : ReviewService {
        val submissions = mutableListOf<ReviewSubmission>()
        var lastConfig: QueueConfig? = null
        var builds = 0

        override suspend fun buildQueue(config: QueueConfig): List<ReviewItem> {
            builds++
            lastConfig = config
            return items
        }

        override suspend fun itemFor(
            senseId: Long,
            reviewType: ReviewType,
            isNew: Boolean,
            ref: SenseRef?
        ): ReviewItem? = items.firstOrNull { it.senseId == senseId }

        override suspend fun itemsFor(
            senses: List<SenseRef>,
            reviewType: ReviewType,
            isNew: Boolean
        ): List<ReviewItem> = senses.mapNotNull { ref -> items.firstOrNull { it.senseId == ref.senseId } }

        override suspend fun evaluate(item: ReviewItem, userAnswer: String): AnswerOutcome =
            if (userAnswer.trim().equals(item.answer.primary, ignoreCase = true)) {
                AnswerOutcome.Correct(item.answer.primary, MatchSource.PRIMARY)
            } else {
                AnswerOutcome.Incorrect
            }

        override suspend fun submit(
            item: ReviewItem,
            submission: ReviewSubmission
        ): ReviewOutcome {
            submissions += submission
            return ReviewOutcome(
                isCorrect = true,
                matchedAnswer = null,
                rating = submission.selfRating ?: Rating.GOOD,
                state = LearningState(
                    senseId = item.senseId,
                    reviewType = item.reviewType,
                    dueAt = submission.answeredAt,
                    createdAt = submission.answeredAt,
                    updatedAt = submission.answeredAt
                ),
                historyId = submissions.size.toLong()
            )
        }
    }

    /** Lesson source for the lesson flow: hands out cards and counts restarts. */
    private class FakeStudy(private val cards: List<ReviewItem>) : StudyService {
        var starts = 0
        var resets = 0

        override suspend fun lessons(contextId: Long, cefr: String): List<Lesson> = emptyList()

        override suspend fun levelCounts(contextId: Long): Map<String, Int> = emptyMap()

        override suspend fun startLesson(key: LessonKey): LessonSession {
            starts++
            return LessonSession(key, cards, totalCount = cards.size, completedCount = 0)
        }

        override suspend fun lessonProgress(
            contextId: Long,
            cefr: String,
            reviewType: ReviewType
        ): Map<Int, Set<Long>> = emptyMap()

        override suspend fun resetLesson(key: LessonKey) {
            resets++
        }
    }
}
