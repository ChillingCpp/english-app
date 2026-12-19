package com.englishapp.ui

/**
 * The dictionary stores part-of-speech codes (`N`, `V`, `A`, …); the app shows their
 * Vietnamese names. Unknown codes are dropped; a list that contains nothing known
 * is shown as "Khác".
 */
object PartOfSpeech {

    private val LABELS = mapOf(
        "N" to "Danh từ",
        "V" to "Động từ",
        "A" to "Tính từ",
        "ADJ" to "Tính từ",
        "D" to "Trạng từ",
        "ADV" to "Trạng từ",
        "E" to "Giới từ",
        "P" to "Đại từ",
        "PRON" to "Đại từ",
        "C" to "Liên từ",
        "O" to "Thán từ",
        "NUM" to "Số từ",
        "M" to "Số từ"
    )

    /** Label for one code (`"V"`) or a comma-joined list (`"A,E,N"`). */
    fun label(codes: String?): String? {
        if (codes.isNullOrBlank()) return null
        val labels = codes.split(",")
            .mapNotNull { LABELS[it.trim().uppercase()] }
            .distinct()
        return if (labels.isEmpty()) "Khác" else labels.joinToString(", ")
    }
}
