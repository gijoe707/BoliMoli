package com.openpaperlabs.bolimoli.feature.curriculum

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.ui.nav.MenuLabel
import com.openpaperlabs.bolimoli.ui.nav.learningLine
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.core.curriculum.ConsonantFamily
import com.openpaperlabs.bolimoli.core.curriculum.CurriculumRepository
import com.openpaperlabs.bolimoli.core.curriculum.PhonicsUnit
import com.openpaperlabs.bolimoli.core.curriculum.UnitKind
import com.openpaperlabs.bolimoli.core.progress.ItemProgress
import com.openpaperlabs.bolimoli.core.progress.PathProgress
import com.openpaperlabs.bolimoli.core.progress.ProgressState
import com.openpaperlabs.bolimoli.ui.theme.BoliAythamContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliAythamLip
import com.openpaperlabs.bolimoli.ui.theme.BoliAythamText
import com.openpaperlabs.bolimoli.ui.theme.BoliConsonantContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliConsonantLip
import com.openpaperlabs.bolimoli.ui.theme.BoliConsonantText
import com.openpaperlabs.bolimoli.ui.theme.BoliText
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsCard
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliUyirmeiContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliUyirmeiLip
import com.openpaperlabs.bolimoli.ui.theme.BoliUyirmeiText
import com.openpaperlabs.bolimoli.ui.theme.BoliVowelContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliVowelLip
import com.openpaperlabs.bolimoli.ui.theme.BoliVowelText
import com.openpaperlabs.bolimoli.ui.theme.KidsLatin
import com.openpaperlabs.bolimoli.ui.theme.KidsLetterTile
import com.openpaperlabs.bolimoli.ui.theme.KidsTamil
import com.openpaperlabs.bolimoli.ui.theme.kidsSky

private const val GRID_COLUMNS = 4

// ---------------------------------------------------------------------------------------------
// Page 1: Vowels (12 uyir + ஃ aytham)
// ---------------------------------------------------------------------------------------------

/** Vowels on their own page. Each tile opens that letter's own exercise set. */
@Composable
fun VowelsScreen(
    onBack: () -> Unit,
    onOpenUnit: (unitId: String) -> Unit,
    progress: ProgressState = ProgressState(),
    packUnits: List<PhonicsUnit>? = null,
    titleTamil: String = "உயிர் எழுத்துகள்",
    subtitle: String = "Vowels - tap a sound to practise it",
    modifier: Modifier = Modifier
) {
    val vowels = packUnits?.filter { it.kind == UnitKind.UYIR || it.kind == UnitKind.AYTHAM }
        ?: CurriculumRepository.VOWEL_UNITS
    val nextUp = nextUnitId(progress, if (packUnits == null) vowels + CurriculumRepository.UNIT_AYTHAM else vowels)
    GridPage(
        titleTamil = learningLine(MenuLabel.VOWELS),
        subtitle = stringResource(R.string.ui_menu_vowels),
        onBack = onBack,
        modifier = modifier
    ) {
        items(vowels, key = { it.id }) { unit ->
            UnitTile(
                unit = unit,
                onClick = { onOpenUnit(unit.id) },
                progress = PathProgress.unit(progress, unit.id),
                bobbing = unit.id == nextUp
            )
        }
        if (packUnits == null) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                SectionLabel(titleTamil = "ஆய்த எழுத்து", subtitle = "Aytham - special letter")
            }
            item(key = CurriculumRepository.UNIT_AYTHAM.id) {
                UnitTile(
                    unit = CurriculumRepository.UNIT_AYTHAM,
                    onClick = { onOpenUnit(CurriculumRepository.UNIT_AYTHAM.id) },
                    progress = PathProgress.unit(progress, CurriculumRepository.UNIT_AYTHAM.id),
                    bobbing = CurriculumRepository.UNIT_AYTHAM.id == nextUp
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Page 2: Consonants (18) - a grid of grids. Each tile opens that consonant's own page.
// ---------------------------------------------------------------------------------------------

@Composable
fun ConsonantsScreen(
    onBack: () -> Unit,
    onOpenFamily: (familyIndex: Int) -> Unit,
    packUnits: List<PhonicsUnit>? = null,
    progress: ProgressState = ProgressState(),
    onOpenPackUnit: (unitId: String) -> Unit = {},
    titleTamil: String = "மெய் எழுத்துகள்",
    modifier: Modifier = Modifier
) {
    val consonants = packUnits?.filter { it.kind == UnitKind.MEI }
    val families = CurriculumRepository.CONSONANT_FAMILIES
    val familyProgress = families.map { family -> PathProgress.units(progress, family.units.map { it.id }) }
    val nextUnit = consonants?.let { nextUnitId(progress, it) }
    val nextFamily = PathProgress.nextUp(familyProgress)
    GridPage(
        titleTamil = learningLine(MenuLabel.CONSONANTS),
        subtitle = stringResource(R.string.ui_menu_consonants),
        onBack = onBack,
        modifier = modifier
    ) {
        if (consonants != null) {
            items(consonants, key = { it.id }) { unit ->
                UnitTile(
                    unit = unit,
                    onClick = { onOpenPackUnit(unit.id) },
                    progress = PathProgress.unit(progress, unit.id),
                    bobbing = unit.id == nextUnit
                )
            }
        } else {
            itemsIndexed(families, key = { _, family -> family.index }) { position, family ->
                FamilyTile(
                    family = family,
                    onClick = { onOpenFamily(family.index) },
                    progress = familyProgress[position],
                    bobbing = position == nextFamily
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Page 3: One consonant expanded: க் then க, கா, கி, கீ, கு, கூ, கெ, கே, கை, கொ, கோ, கௌ
// ---------------------------------------------------------------------------------------------

@Composable
fun ConsonantFamilyScreen(
    familyIndex: Int,
    onBack: () -> Unit,
    onOpenUnit: (unitId: String) -> Unit,
    progress: ProgressState = ProgressState(),
    modifier: Modifier = Modifier
) {
    val family = CurriculumRepository.getFamily(familyIndex)
    if (family == null) {
        // Shouldn't happen (index comes from the consonant grid); fall back instead of crashing.
        LaunchedEffect(Unit) { onBack() }
        return
    }
    val ordered = listOf(family.mei) + family.uyirmei
    val nextUp = nextUnitId(progress, ordered)

    GridPage(
        titleTamil = "${family.mei.text}  ·  ${learningLine(MenuLabel.CONSONANTS)}",
        subtitle = stringResource(R.string.ui_menu_consonants),
        onBack = onBack,
        modifier = modifier
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            SectionLabel(titleTamil = "மெய்", subtitle = "Consonant with pulli")
        }
        item(key = family.mei.id) {
            UnitTile(
                unit = family.mei,
                onClick = { onOpenUnit(family.mei.id) },
                progress = PathProgress.unit(progress, family.mei.id),
                bobbing = family.mei.id == nextUp
            )
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            SectionLabel(titleTamil = "உயிர்மெய்", subtitle = "Consonant + each vowel (${family.uyirmei.size})")
        }
        items(family.uyirmei, key = { it.id }) { unit ->
            UnitTile(
                unit = unit,
                onClick = { onOpenUnit(unit.id) },
                progress = PathProgress.unit(progress, unit.id),
                bobbing = unit.id == nextUp
            )
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Shared pieces
// ---------------------------------------------------------------------------------------------

private fun nextUnitId(progress: ProgressState, units: List<PhonicsUnit>): String? =
    PathProgress.nextUp(units.map { PathProgress.unit(progress, it.id) })?.let { units[it].id }

@Composable
private fun GridPage(
    titleTamil: String,
    subtitle: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: androidx.compose.foundation.lazy.grid.LazyGridScope.() -> Unit
) {
    val wide = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= 600
    Column(
        modifier = modifier
            .fillMaxSize()
            .kidsSky()
            .padding(16.dp)
    ) {
        KidsCard(modifier = Modifier.fillMaxWidth()) {
            Text(text = titleTamil, style = BoliText.tamilDisplay)
            Text(text = subtitle, style = BoliText.caption)
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(if (wide) 6 else GRID_COLUMNS),
            // Room for the marks on the rim of the first and last row
            contentPadding = PaddingValues(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
            content = content
        )
    }
}

@Composable
private fun SectionLabel(titleTamil: String, subtitle: String) {
    Column(modifier = Modifier.padding(top = 6.dp)) {
        Text(
            text = titleTamil,
            fontFamily = KidsTamil,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = BoliTextPrimaryLight
        )
        Text(
            text = subtitle,
            fontFamily = KidsLatin,
            fontSize = 15.sp,
            color = BoliTextSecondaryLight
        )
    }
}

@Composable
private fun UnitTile(
    unit: PhonicsUnit,
    onClick: () -> Unit,
    progress: ItemProgress,
    bobbing: Boolean = false,
    modifier: Modifier = Modifier
) {
    val (background, letterColor, lip) = when (unit.kind) {
        UnitKind.UYIR -> Triple(BoliVowelContainer, BoliVowelText, BoliVowelLip)
        UnitKind.MEI -> Triple(BoliConsonantContainer, BoliConsonantText, BoliConsonantLip)
        UnitKind.UYIRMEI -> Triple(BoliUyirmeiContainer, BoliUyirmeiText, BoliUyirmeiLip)
        UnitKind.AYTHAM -> Triple(BoliAythamContainer, BoliAythamText, BoliAythamLip)
    }
    KidsLetterTile(
        letter = unit.text,
        phonics = unit.phonicsSound,
        face = background,
        ink = letterColor,
        lip = lip,
        completed = progress.done,
        stars = progress.stars,
        bobbing = bobbing,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
private fun FamilyTile(
    family: ConsonantFamily,
    onClick: () -> Unit,
    progress: ItemProgress,
    bobbing: Boolean = false,
    modifier: Modifier = Modifier
) {
    KidsLetterTile(
        letter = family.mei.text,
        phonics = "${family.mei.phonicsSound} · ${family.units.size}",
        face = BoliConsonantContainer,
        ink = BoliConsonantText,
        lip = BoliConsonantLip,
        completed = progress.done,
        stars = progress.stars,
        bobbing = bobbing,
        onClick = onClick,
        modifier = modifier
    )
}
