package com.englishapp.data.review

import com.englishapp.domain.model.AnswerOutcome
import com.englishapp.domain.model.AnswerSet
import com.englishapp.domain.model.Example
import com.englishapp.domain.model.QueueConfig
import com.englishapp.domain.model.Rating
import com.englishapp.domain.model.RatingPolicy
import com.englishapp.domain.model.ReviewItem
import com.englishapp.domain.model.ReviewOutcome
import com.englishapp.domain.model.ReviewRecord
import com.englishapp.domain.model.ReviewSubmission
import com.englishapp.domain.model.ReviewType
import com.englishapp.domain.model.SenseAlias
import com.englishapp.domain.model.SenseRef
import com.englishapp.domain.repository.DictionaryRepository
import com.englishapp.domain.repository.LearningRepository
import com.englishapp.domain.service.AnswerEvaluatorService
import com.englishapp.domain.service.ReviewResult
import com.englishapp.domain.service.ReviewService
import com.englishapp.domain.service.SrsScheduler

/**
 * Joins the two databases by plain sense ids (Spec §2) — the dictionary is read-only, the user
 * database is the only thing written.
 *
 * A session targets exactly one [ReviewType], because progress is tracked per (sense, reviewType)
 * and mixing modes in one queue would show the same word twice.
 */
class DefaultReviewService(
    private val dictionary: DictionaryRepository,
    private val learning: LearningRepository,
    private val evaluator: AnswerEvaluatorService,
    private val scheduler: SrsScheduler,
    private val clock: () -> Long = System::currentTimeMillis
) : ReviewService {

    override suspend fun buildQueue(config: QueueConfig): List<ReviewItem> {
        // Grammar cards come from GrammarRepository (ids are grammar point ids, not dictionary
        // sense ids), so the dictionary-driven queue must never mix them in.
        if (config.reviewType == ReviewType.GRAMMAR) return emptyList()
        val now = clock()
        val items = ArrayList<ReviewItem>(config.dueLimit + config.newLimit)
        val queued = HashSet<Long>()

        val dueIds = learning.dueSenseIds(now, config.reviewType, config.dueLimit)
        if (dueIds.isNotEmpty()) {
            val refs = dictionary.sensesByIds(dueIds).associateBy { it.senseId }
            val due = dueIds.mapNotNull { refs[it] }
            queued += due.map { it.senseId }
            items += itemsFor(due, config.reviewType, isNew = false)
        }

        if (config.newLimit > 0) {
            val tracked = learning.trackedSenseIds(config.reviewType)
            var newCount = 0
            var offset = 0
            while (newCount < config.newLimit) {
                val page = dictionary.firstSenses(PAGE_SIZE, offset)
                if (page.isEmpty()) break
                val candidates = page.filter { it.senseId !in tracked && queued.add(it.senseId) }
                for (card in itemsFor(candidates, config.reviewType, isNew = true)) {
                    if (newCount >= config.newLimit) break
                    items += card
                    newCount++
                }
                offset += PAGE_SIZE
            }
        }
        return items
    }

    override suspend fun submit(
        item: ReviewItem,
        submission: ReviewSubmission
    ): ReviewOutcome {
        val now = clock()
        val retrievalMs = submission.firstAttemptTimeMs
            ?: (submission.answeredAt - submission.presentedAt).takeIf { it >= 0 }

        val isCorrect: Boolean
        val matchedAnswer: String?
        val rating: Rating

        if (item.reviewType == ReviewType.FLASHCARD || item.reviewType == ReviewType.GRAMMAR) {
            // Self-report: there is nothing to grade, the learner names the button. Grammar
            // exercises are graded by the practice screen and then submitted as a self-rating.
            rating = submission.selfRating ?: Rating.GOOD
            isCorrect = rating != Rating.AGAIN
            matchedAnswer = null
        } else {
            val outcome = evaluate(item, submission.userAnswer.orEmpty())
            isCorrect = outcome is AnswerOutcome.Correct
            matchedAnswer = (outcome as? AnswerOutcome.Correct)?.matchedAnswer
            rating = submission.selfRating ?: RatingPolicy.fromTiming(isCorrect, retrievalMs)
        }

        val result = ReviewResult(rating)
        val normalized = submission.userAnswer?.let(evaluator::normalize)

        return learning.transaction {
            val existing = learning.state(item.senseId, item.reviewType)
                ?: scheduler.newFor(item.senseId, item.reviewType, now)
            val next = scheduler.nextState(existing, result, now)
            val historyId = learning.record(
                ReviewRecord(
                    senseId = item.senseId,
                    exampleId = item.exampleId,
                    reviewType = item.reviewType,
                    presentedAt = submission.presentedAt,
                    answeredAt = submission.answeredAt,
                    retrievalTimeMs = retrievalMs,
                    firstAttemptTimeMs = submission.firstAttemptTimeMs,
                    userAnswer = submission.userAnswer,
                    normalizedAnswer = normalized,
                    isCorrect = isCorrect,
                    matchedAnswer = matchedAnswer,
                    attemptCount = submission.attemptCount,
                    validRetrievalCount = if (isCorrect) 1 else 0
                )
            )
            learning.save(next)
            // Lesson progress moves in the same transaction as the grade, so a card can never be
            // counted twice or be missing from the lesson progress.
            submission.lessonKey?.let { learning.markLessonStudied(it, item.senseId, now) }
            ReviewOutcome(isCorrect, matchedAnswer, rating, next, historyId)
        }
    }

    /** Grades a typed answer without recording anything — used for the "đúng/sai" feedback. */
    override suspend fun evaluate(item: ReviewItem, userAnswer: String): AnswerOutcome =
        evaluator.evaluate(
            expected = item.answer,
            userAnswer = userAnswer,
            allowSynonyms = item.reviewType == ReviewType.VI_EN
        )

    // -------------------------------------------------------------- helpers ----

    override suspend fun itemFor(
        senseId: Long,
        reviewType: ReviewType,
        isNew: Boolean,
        ref: SenseRef?
    ): ReviewItem? {
        if (reviewType == ReviewType.GRAMMAR) return null
        val sense = ref ?: dictionary.senseById(senseId) ?: return null
        val ids = listOf(sense.senseId)
        val examples = dictionary.examplesFor(ids)[sense.senseId].orEmpty()
        val aliases = if (reviewType == ReviewType.VI_EN) {
            dictionary.aliasesFor(ids)[sense.senseId].orEmpty()
        } else {
            emptyList()
        }
        return card(sense, reviewType, isNew, examples, aliases)
    }

    /** Cards for a whole batch of senses — one query per table instead of one per sense. */
    override suspend fun itemsFor(
        senses: List<SenseRef>,
        reviewType: ReviewType,
        isNew: Boolean
    ): List<ReviewItem> {
        if (senses.isEmpty() || reviewType == ReviewType.GRAMMAR) return emptyList()
        val ids = senses.map { it.senseId }
        val examples = dictionary.examplesFor(ids)
        val aliases = if (reviewType == ReviewType.VI_EN) dictionary.aliasesFor(ids) else emptyMap()
        return senses.mapNotNull { sense ->
            card(
                sense = sense,
                reviewType = reviewType,
                isNew = isNew,
                examples = examples[sense.senseId].orEmpty(),
                aliases = aliases[sense.senseId].orEmpty()
            )
        }
    }

    /**
     * Builds one card. Returns null when the mode cannot be built — CONTEXT_EN needs a cloze
     * sentence, everything else always works.
     */
    private fun card(
        sense: SenseRef,
        reviewType: ReviewType,
        isNew: Boolean,
        examples: List<Example>,
        aliases: List<SenseAlias>
    ): ReviewItem? {
        val cloze = examples.firstOrNull { it.blankSentence.isNotBlank() }
        val shown = when (reviewType) {
            ReviewType.CONTEXT_EN -> cloze ?: return null // no cloze sentence means no card
            else -> examples.firstOrNull { it.sentence.isNotBlank() } ?: cloze
        }

        val answer = when (reviewType) {
            ReviewType.FLASHCARD -> AnswerSet(primary = sense.meaningVi)

            ReviewType.EN_VI -> AnswerSet(
                primary = sense.meaningVi,
                accepted = meaningAlternatives(sense.meaningVi)
            )

            ReviewType.VI_EN -> AnswerSet(
                primary = sense.word,
                synonyms = aliases.filter { it.verified }.map { it.alias },
                candidateSynonyms = aliases.filterNot { it.verified }.map { it.alias }
            )

            ReviewType.CONTEXT_EN -> AnswerSet(
                primary = shown!!.answer,
                accepted = shown.acceptedAnswers
            )

            ReviewType.GRAMMAR -> return null // built by the grammar feature, not the dictionary
        }

        val prompt = when (reviewType) {
            ReviewType.FLASHCARD, ReviewType.EN_VI -> sense.word
            ReviewType.VI_EN -> sense.meaningVi
            ReviewType.CONTEXT_EN -> shown!!.blankSentence
            ReviewType.GRAMMAR -> return null
        }

        return ReviewItem(
            senseId = sense.senseId,
            wordId = sense.wordId,
            word = sense.word,
            meaningVi = sense.meaningVi,
            reviewType = reviewType,
            isNew = isNew,
            promptText = prompt,
            answer = answer,
            // Only a cloze card was actually built from an example; the other modes merely show
            // one on the answer panel.
            exampleId = if (reviewType == ReviewType.CONTEXT_EN) shown?.id else null,
            partOfSpeech = sense.pos,
            exampleSentence = shown?.sentence
        )
    }

    /**
     * `meaning_vi` is a comma-joined gloss (`"Thuộc, của, ở."`), so requiring the whole string would
     * make EN→VI unwinnable. Each segment is offered as an alternate answer; the full gloss stays
     * primary and is still the string shown on the card.
     */
    private fun meaningAlternatives(meaningVi: String): List<String> =
        meaningVi.split(SEGMENT_SEPARATOR)
            .map { it.trim().trimEnd('.', ';', ',') }
            .filter { it.isNotEmpty() && it != meaningVi }

    private companion object {
        const val PAGE_SIZE = 200
        val SEGMENT_SEPARATOR = Regex("[,;/]")
    }
}
