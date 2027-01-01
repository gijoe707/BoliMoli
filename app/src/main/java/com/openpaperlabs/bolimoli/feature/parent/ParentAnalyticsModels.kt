package com.openpaperlabs.bolimoli.feature.parent

import com.openpaperlabs.bolimoli.core.curriculum.PhonicsUnit

enum class MasteryStatus {
    MASTERED,      // Green (>= 2 stars or completed)
    NEEDS_PRACTICE,// Red (attempted with 1 star / struggled)
    NOT_STARTED    // Grey (unattempted)
}

data class LetterMasteryItem(
    val unitId: String,
    val letter: String,
    val transliteration: String,
    val category: String, // the name of the unit's kind
    /** Share of right answers; null when no answer has been recorded, as for progress saved before they were. */
    val accuracyPercentage: Int?,
    val attemptsCount: Int,
    val status: MasteryStatus
)

data class DailyUsageStat(
    val dayName: String,
    val minutesSpent: Int,
    val isToday: Boolean = false
)

/**
 * One entry per letter of the learning language, built from completed units and earned stars.
 * Letters are marked NEEDS_PRACTICE only if attempted and struggled (1 star).
 * Unattempted letters are marked NOT_STARTED.
 */
fun buildMasteryGrid(
    units: List<PhonicsUnit>,
    completedUnitIds: Set<String>,
    starsByUnit: Map<String, Int> = emptyMap(),
    attemptsByUnit: Map<String, Int> = emptyMap(),
    correctByUnit: Map<String, Int> = emptyMap()
): List<LetterMasteryItem> =
    units.map { unit ->
        val stars = starsByUnit[unit.id]
        val isCompleted = completedUnitIds.contains(unit.id)
        val status = when {
            isCompleted || (stars != null && stars >= 2) -> MasteryStatus.MASTERED
            stars == 1 -> MasteryStatus.NEEDS_PRACTICE
            else -> MasteryStatus.NOT_STARTED
        }
        val attempts = attemptsByUnit[unit.id] ?: 0
        val accuracy = if (attempts > 0) (correctByUnit[unit.id] ?: 0) * 100 / attempts else null
        LetterMasteryItem(
            unitId = unit.id,
            letter = unit.text,
            transliteration = unit.transliteration,
            category = unit.kind.name,
            accuracyPercentage = accuracy,
            attemptsCount = attempts,
            status = status
        )
    }
