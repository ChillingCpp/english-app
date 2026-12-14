package com.englishapp.data.evaluation

import com.englishapp.domain.model.AnswerOutcome
import com.englishapp.domain.model.AnswerSet
import com.englishapp.domain.model.MatchSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultAnswerEvaluatorTest {

    private val evaluator = DefaultAnswerEvaluator()
    private val lenient = DefaultAnswerEvaluator(acceptCandidateSynonyms = true)

    @Test
    fun `normalize lowercases trims and collapses whitespace`() {
        assertEquals("hello world", evaluator.normalize("   Hello    World  "))
        assertEquals("a b", evaluator.normalize("a\t\nb"))
    }

    @Test
    fun `normalize keeps diacritics`() {
        assertEquals("tiếng việt", evaluator.normalize("  Tiếng   Việt "))
    }

    @Test
    fun `normalize composes to NFC`() {
        // "e" + combining acute -> precomposed "é"
        assertEquals("\u00e9", evaluator.normalize("e\u0301"))
    }

    @Test
    fun `primary match wins`() {
        val out = evaluator.evaluate(AnswerSet("Achieve"), "  achieve ")
        assertEquals(AnswerOutcome.Correct("Achieve", MatchSource.PRIMARY), out)
    }

    @Test
    fun `accepted answer matches`() {
        val out = evaluator.evaluate(
            AnswerSet(primary = "color", accepted = listOf("colour")),
            "Colour"
        )
        assertEquals(AnswerOutcome.Correct("colour", MatchSource.ACCEPTED), out)
    }

    @Test
    fun `synonyms are ignored when allowSynonyms is false`() {
        val set = AnswerSet(primary = "large", synonyms = listOf("big"))
        assertTrue(evaluator.evaluate(set, "big", allowSynonyms = false) is AnswerOutcome.Incorrect)
        assertEquals(
            AnswerOutcome.Correct("big", MatchSource.SYNONYM),
            evaluator.evaluate(set, "big", allowSynonyms = true)
        )
    }

    @Test
    fun `candidate synonyms only match when explicitly enabled`() {
        val set = AnswerSet(primary = "large", candidateSynonyms = listOf("prominent"))
        assertTrue(evaluator.evaluate(set, "prominent") is AnswerOutcome.Incorrect)
        assertEquals(
            AnswerOutcome.Correct("prominent", MatchSource.CANDIDATE_SYNONYM),
            lenient.evaluate(set, "prominent")
        )
    }

    @Test
    fun `partial and near misses are rejected`() {
        val set = AnswerSet(primary = "achievement")
        assertTrue(evaluator.evaluate(set, "achieve") is AnswerOutcome.Incorrect)
        assertTrue(evaluator.evaluate(set, "achievementt") is AnswerOutcome.Incorrect)
        assertTrue(evaluator.evaluate(set, "") is AnswerOutcome.Incorrect)
        assertTrue(evaluator.evaluate(set, "   ") is AnswerOutcome.Incorrect)
    }
}
