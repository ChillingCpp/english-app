package com.englishapp.domain.model

/** A lexical headword. `partOfSpeech`/`cefr` are *word*-level values from `words`. */
data class Word(
    val id: Long,
    val word: String,
    val pronunciation: String?,
    val cefr: String?,
    val partOfSpeech: String?,
    val wordSource: String?,
    val senses: List<Sense>
)

/** One distinct meaning of a [Word]. Learning state is tracked per sense (Spec §7). */
data class Sense(
    val id: Long,
    val wordId: Long,
    val meaningVi: String,
    val pos: String?,
    val senseOrder: Int,
    val cefr: String?,
    val contexts: List<Context>
)

/** A topic label for a deck/topic review (Spec §8). */
data class Context(
    val id: Long,
    val name: String
)

/** A topic label with the number of senses filed under it, for the study hierarchy. */
data class ContextCount(
    val id: Long,
    val name: String,
    val senseCount: Int
)

/**
 * One row of `sense_relations`. Display only — these are never used to grade an
 * answer, because the source relations are word-level and not verified per sense.
 */
data class SenseRelation(
    val relatedWord: String,
    val relationType: String
) {
    /** Vietnamese label for [relationType] as shipped by the pipeline. */
    val label: String
        get() = when (relationType) {
            "s" -> "Đồng nghĩa"
            "a" -> "Trái nghĩa"
            "d" -> "Từ phái sinh"
            "r" -> "Liên quan"
            else -> relationType
        }
}

/** One sentence with its fill-in-the-blank variant and validated answer set (Spec §9). */
data class Example(
    val id: Long,
    val senseId: Long,
    val sentence: String,
    val blankSentence: String,
    val answer: String,
    val acceptedAnswers: List<String>
)

/** Lightweight search hit; avoids loading senses for every result (Spec §4). */
data class WordSummary(
    val id: Long,
    val word: String,
    val pronunciation: String?,
    val cefr: String?,
    val partOfSpeech: String?,
    val senseCount: Int,
    val firstMeaningVi: String
)

/** Cheap aggregates for the home/progress screens; no row materialisation. */
data class QueueSeedCounts(
    val totalWords: Int,
    val totalSenses: Int,
    val totalExamples: Int
)

/** Minimal sense row when walking the dictionary to fill a session (Spec §18). */
data class SenseRef(
    val senseId: Long,
    val wordId: Long,
    val word: String,
    val meaningVi: String,
    val pos: String?,
    val senseOrder: Int,
    val cefr: String? = null
)

/**
 * A study unit: a fixed slice of the word pool for one context + CEFR level.
 * Lessons are derived, not stored — [index] is the position in the level's
 * ordered sense list, so re-entering the level always rebuilds the same lessons.
 */
data class Lesson(
    val index: Int,
    val senses: List<SenseRef>
) {
    val number: Int get() = index + 1
    val wordCount: Int get() = senses.size
    val title: String get() = "Bài $number · $wordCount từ"
}

/** CEFR levels, easiest first — the drill-down order under a context. */
val CEFR_LEVELS: List<String> = listOf("A1", "A2", "B1", "B2", "C1", "C2")

/** Senses per lesson (Spec: at most 30 words per lesson). */
const val LESSON_SIZE: Int = 30

/** Cuts an ordered sense list into lessons of at most [LESSON_SIZE]. */
fun lessonsFrom(senses: List<SenseRef>): List<Lesson> =
    senses.chunked(LESSON_SIZE).mapIndexed { index, chunk -> Lesson(index, chunk) }

/** One row of `sense_aliases`; [verified] is WordNet-exact (1) vs. Lesk candidate (0). */
data class SenseAlias(
    val alias: String,
    val kind: String?,
    val verified: Boolean
)
