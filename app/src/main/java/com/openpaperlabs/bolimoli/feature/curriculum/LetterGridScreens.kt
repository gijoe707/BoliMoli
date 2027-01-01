package com.openpaperlabs.bolimoli.feature.curriculum

import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleContainer
import androidx.compose.material3.Surface
import androidx.compose.foundation.shape.GenericShape
import com.openpaperlabs.bolimoli.core.text.TamilTextSegmenter
import com.openpaperlabs.bolimoli.ui.nav.InterfaceDirection
import com.openpaperlabs.bolimoli.ui.nav.LearningDirection
import com.openpaperlabs.bolimoli.ui.nav.LocalCurriculum
import com.openpaperlabs.bolimoli.ui.nav.LocalPackLabels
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
import com.openpaperlabs.bolimoli.ui.theme.BoliUyirmeiContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliUyirmeiLip
import com.openpaperlabs.bolimoli.ui.theme.BoliUyirmeiText
import com.openpaperlabs.bolimoli.ui.theme.BoliVowelContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliVowelLip
import com.openpaperlabs.bolimoli.ui.theme.BoliVowelText
import com.openpaperlabs.bolimoli.ui.theme.KidsLetterTile
import com.openpaperlabs.bolimoli.ui.theme.kidsSky

private const val GRID_COLUMNS = 4

// ---------------------------------------------------------------------------------------------
// Page 1: Vowels (in Tamil: 12 uyir + ஃ aytham)
// ---------------------------------------------------------------------------------------------

/** Vowels on their own page, then the special letters. Each tile opens that letter's own exercise set. */
@Composable
fun VowelsScreen(
    onBack: () -> Unit,
    onOpenUnit: (unitId: String) -> Unit,
    progress: ProgressState = ProgressState(),
    modifier: Modifier = Modifier
) {
    val page = LocalCurriculum.current.vowelsPage
    val (special, vowels) = page.partition { it.kind == UnitKind.SPECIAL }
    val nextUp = nextUnitId(progress, page)
    // Tamil's one special letter has a name of its own; in a pack they are signs such as the anusvara
    val isAytham = special.singleOrNull()?.kind == UnitKind.SPECIAL
    val specialTitle = LocalPackLabels.current.section("special")
    GridPage(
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
        if (isAytham) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                SectionLabel(title = specialTitle, subtitle = stringResource(R.string.ui_aytham))
            }
        }
        items(special, key = { it.id }) { unit ->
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
// Page 2: Consonants - a grid of grids. A tile opens that consonant's own page, or its lesson when
// the consonant has no vowel-sign forms.
// ---------------------------------------------------------------------------------------------

@Composable
fun ConsonantsScreen(
    onBack: () -> Unit,
    onOpenFamily: (familyIndex: Int) -> Unit,
    onOpenUnit: (unitId: String) -> Unit,
    progress: ProgressState = ProgressState(),
    modifier: Modifier = Modifier
) {
    val families = LocalCurriculum.current.families
    val familyProgress = families.map { family -> PathProgress.units(progress, family.units.map { it.id }) }
    val nextFamily = PathProgress.nextUp(familyProgress)
    GridPage(
        modifier = modifier
    ) {
        itemsIndexed(families, key = { _, family -> family.index }) { position, family ->
            if (family.uyirmei.isEmpty()) {
                UnitTile(
                    unit = family.mei,
                    onClick = { onOpenUnit(family.mei.id) },
                    progress = familyProgress[position],
                    bobbing = position == nextFamily
                )
            } else {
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
    val family = LocalCurriculum.current.family(familyIndex)
    if (family == null) {
        // Shouldn't happen (index comes from the consonant grid); fall back instead of crashing.
        LaunchedEffect(Unit) { onBack() }
        return
    }
    val nextUp = nextUnitId(progress, family.units)
    val labels = LocalPackLabels.current
    // Only the Tamil letter carries a pulli; the consonants of the other languages stand for a whole syllable
    val consonantNote = if (family.mei.text.endsWith(TamilTextSegmenter.PULLI)) R.string.ui_consonant_pulli else R.string.ui_menu_consonants

    GridPage(
        modifier = modifier
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            SectionLabel(title = "${family.mei.text}  ·  ${labels.section("consonant")}", subtitle = stringResource(consonantNote))
        }
        item(key = family.mei.id) {
            UnitTile(
                unit = family.mei,
                onClick = { onOpenUnit(family.mei.id) },
                progress = PathProgress.unit(progress, family.mei.id),
                bobbing = family.mei.id == nextUp
            )
        }
        if (family.uyirmei.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                SectionLabel(title = labels.section("syllables"), subtitle = stringResource(R.string.ui_consonant_vowels, family.uyirmei.size))
            }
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
        // The letters start on the side where the learning language starts to read
        LearningDirection {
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
}

@Composable
private fun SectionLabel(title: String, subtitle: String) {
    Column(modifier = Modifier.padding(top = 6.dp)) {
        // The title on a ribbon, so that a new group of letters is seen while scrolling
        Surface(shape = RibbonShape, color = BoliPurpleContainer) {
            Text(
                text = title,
                style = BoliText.tamilTitle,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
            )
        }
        InterfaceDirection {
            Text(
                text = subtitle,
                style = BoliText.caption
            )
        }
    }
}

/** A band with a notch cut into each end. It looks the same from either side, so it needs no right-to-left form. */
private val RibbonShape = GenericShape { size, _ ->
    val notch = size.height / 4f
    lineTo(size.width, 0f)
    lineTo(size.width - notch, size.height / 2f)
    lineTo(size.width, size.height)
    lineTo(0f, size.height)
    lineTo(notch, size.height / 2f)
    close()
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
        UnitKind.VOWEL -> Triple(BoliVowelContainer, BoliVowelText, BoliVowelLip)
        UnitKind.CONSONANT -> Triple(BoliConsonantContainer, BoliConsonantText, BoliConsonantLip)
        UnitKind.SYLLABLE -> Triple(BoliUyirmeiContainer, BoliUyirmeiText, BoliUyirmeiLip)
        UnitKind.SPECIAL -> Triple(BoliAythamContainer, BoliAythamText, BoliAythamLip)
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
        phonics = listOf(leftToRight(family.mei.phonicsSound), "${family.units.size}").filter { it.isNotBlank() }.joinToString(" · "),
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

/** Keeps "/b/" together when it stands in a right-to-left line. */
private fun leftToRight(text: String): String = if (text.isBlank()) text else "\u2066$text\u2069"
