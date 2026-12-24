package com.openpaperlabs.bolimoli.core.curriculum

import kotlin.random.Random

/**
 * Which lessons belong together, matching the pages the child opens them from:
 *  - the vowels page: every vowel and special letter
 *  - a consonant's page: the consonant plus its vowel-sign forms
 *  - the consonants page itself, for consonants that have no such forms
 * "Next" and "Random" after a lesson stay inside that group.
 */
object LessonCategories {

    /** The lessons in the same category as [unitId], in teaching order (includes [unitId] itself). */
    fun unitsFor(curriculum: Curriculum, unitId: String): List<PhonicsUnit> {
        if (curriculum.vowelsPage.any { it.id == unitId }) return curriculum.vowelsPage
        val family = curriculum.families.firstOrNull { f -> f.units.any { it.id == unitId } } ?: return emptyList()
        if (family.uyirmei.isNotEmpty()) return family.units
        return curriculum.families.filter { it.uyirmei.isEmpty() }.map { it.mei }
    }

    /** The lesson after [unitId] in its category, or null when it is the last one. */
    fun nextUnitId(curriculum: Curriculum, unitId: String): String? {
        val units = unitsFor(curriculum, unitId)
        val position = units.indexOfFirst { it.id == unitId }
        return if (position in 0 until units.lastIndex) units[position + 1].id else null
    }

    /**
     * A random OTHER lesson from the same category. Lessons the child has not finished yet
     * ([completedUnitIds]) are picked first; if everything is finished, any other lesson is picked.
     * Returns null when the category has no other lesson.
     */
    fun randomUnitId(
        curriculum: Curriculum,
        unitId: String,
        completedUnitIds: Set<String>,
        random: Random = Random.Default
    ): String? {
        val others = unitsFor(curriculum, unitId).filter { it.id != unitId }
        if (others.isEmpty()) return null
        val unfinished = others.filter { it.id !in completedUnitIds }
        return (unfinished.ifEmpty { others }).random(random).id
    }
}
