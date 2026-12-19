package com.englishapp.domain.model

/**
 * One grammar point (A1–C2). It is also the SRS unit: its [id] is stored as `sense_id` with
 * `review_type = grammar`, so grammar progress never collides with vocabulary senses.
 */
data class GrammarPoint(
    val id: Long,
    val slug: String,
    val titleEn: String,
    val titleVi: String,
    val cefr: String,
    val sortOrder: Int,
    val intro: String? = null,
    val exampleSentence: String? = null,
    val exampleVi: String? = null
)

/** Section a [GrammarItem] belongs to on the detail screen. */
enum class GrammarItemKind(val wire: String) {
    EXPLANATION("explanation"),
    STRUCTURE("structure"),
    NOTE("note"),
    MISTAKE("mistake"),
    VI_MISTAKE("vi_mistake"),
    RELATED("related");

    companion object {
        fun fromWire(value: String): GrammarItemKind =
            entries.firstOrNull { it.wire == value.lowercase() }
                ?: throw IllegalArgumentException("unknown grammar item kind: $value")
    }
}

/** A line inside one of the detail sections (explanation, structure, note, mistake, relation). */
data class GrammarItem(
    val id: Long,
    val pointId: Long,
    val kind: GrammarItemKind,
    val position: Int,
    val textEn: String? = null,
    val textVi: String? = null,
    val relatedSlug: String? = null
)

/** Exercise interaction types observed on the reference UX (see docs/grammar-feature.md §7). */
enum class GrammarExerciseType(val wire: String) {
    MCQ("mcq"),
    FILL_BLANK("fill_blank"),
    SPOT_ERROR("spot_error"),
    MATCH("match"),
    TYPE_ANSWER("type_answer"),
    ORDER("order"),
    GAP_SELECT("gap_select");

    companion object {
        fun fromWire(value: String): GrammarExerciseType =
            entries.firstOrNull { it.wire == value.lowercase() }
                ?: throw IllegalArgumentException("unknown grammar exercise type: $value")
    }
}

/** One practice exercise. [optionsJson] is passed through verbatim for the UI to parse. */
data class GrammarExercise(
    val id: Long,
    val pointId: Long,
    val type: GrammarExerciseType,
    val position: Int,
    val prompt: String? = null,
    val promptVi: String? = null,
    val optionsJson: String? = null,
    val answer: String? = null
)
