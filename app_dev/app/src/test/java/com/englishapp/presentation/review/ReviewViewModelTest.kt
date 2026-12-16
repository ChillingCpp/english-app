package com.englishapp.presentation.review

import com.englishapp.domain.model.AnswerSet
import com.englishapp.domain.model.LearningState
import com.englishapp.domain.model.QueueConfig
import com.englishapp.domain.model.Rating
import com.englishapp.domain.model.ReviewItem
import com.englishapp.domain.model.ReviewOutcome
import com.englishapp.domain.model.ReviewSubmission
import com.englishapp.domain.model.ReviewType
import com.englishapp.domain.model.SenseRef
import com.englishapp.domain.service.ReviewService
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

        val submitted = service.submissions.single()
        assertEquals("nghĩa1", submitted.userAnswer)
        assertEquals(1_000L, submitted.firstAttemptTimeMs)
        assertEquals(2_500L, submitted.answeredAt - submitted.presentedAt)
        assertEquals(Rating.GOOD, submitted.selfRating)
        assertTrue(vm.state.value.answered)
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

        val state = vm.state.value
        assertTrue(state.finished)
        assertEquals("", state.input)
        assertNull(state.outcome)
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

        assertEquals(1, service.submissions.size)
        assertEquals(Rating.GOOD, service.submissions.single().selfRating)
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
}
