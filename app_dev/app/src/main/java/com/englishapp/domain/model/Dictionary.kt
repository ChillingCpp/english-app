package com.englishapp.domain.model

/** A lexical headword. `partOfSpeech`/`cefr` are the *word*-level values from `words`. */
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
    val contexts: List<Context>
)

/** A topic label used for deck/topic review (Spec §8). */
data class Context(
    val id: Long,
    val name: String
)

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

/** Cheap aggregates for the home/progress screens; no row materialisation of the dictionary. */
data class QueueSeedCounts(
    val totalWords: Int,
    val totalSenses: Int,
    val totalExamples: Int
)

/** Minimal sense row used when walking the dictionary to fill a session (Spec §18). */
data class SenseRef(
    val senseId: Long,
    val wordId: Long,
    val word: String,
    val meaningVi: String,
    val pos: String?,
    val senseOrder: Int
)

/** One row of `sense_aliases`; [verified] is the WordNet-exact (1) vs. Lesk candidate (0) tier. */
data class SenseAlias(
    val alias: String,
    val kind: String?,
    val verified: Boolean
)
