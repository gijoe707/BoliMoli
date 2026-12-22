package com.openpaperlabs.bolimoli.feature.curriculum

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.core.curriculum.ConsonantFamily
import com.openpaperlabs.bolimoli.core.curriculum.CurriculumRepository
import com.openpaperlabs.bolimoli.core.curriculum.PhonicsUnit
import com.openpaperlabs.bolimoli.core.curriculum.UnitKind
import com.openpaperlabs.bolimoli.ui.theme.*

private const val GRID_COLUMNS = 4

// ---------------------------------------------------------------------------------------------
// Page 1: Vowels (12 uyir + ஃ aytham)
// ---------------------------------------------------------------------------------------------

/** Vowels on their own page. Each tile opens that letter's own exercise set. */
@Composable
fun VowelsScreen(
    onBack: () -> Unit,
    onOpenUnit: (unitId: String) -> Unit,
    genuineCompletedUnitIds: Set<String> = emptySet(),
    packUnits: List<PhonicsUnit>? = null,
    titleTamil: String = "உயிர் எழுத்துகள்",
    subtitle: String = "Vowels - tap a sound to practise it",
    modifier: Modifier = Modifier
) {
    val vowels = packUnits?.filter { it.kind == UnitKind.UYIR || it.kind == UnitKind.AYTHAM }
        ?: CurriculumRepository.VOWEL_UNITS
    GridPage(
        titleTamil = titleTamil,
        subtitle = subtitle,
        onBack = onBack,
        modifier = modifier
    ) {
        items(vowels, key = { it.id }) { unit ->
            UnitTile(
                unit = unit,
                onClick = { onOpenUnit(unit.id) },
                isGenuinelyCompleted = genuineCompletedUnitIds.contains(unit.id)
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
                    isGenuinelyCompleted = genuineCompletedUnitIds.contains(CurriculumRepository.UNIT_AYTHAM.id)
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
    completedFamilyIndexes: Set<Int> = emptySet(),
    packUnits: List<PhonicsUnit>? = null,
    genuineCompletedUnitIds: Set<String> = emptySet(),
    onOpenPackUnit: (unitId: String) -> Unit = {},
    titleTamil: String = "மெய் எழுத்துகள்",
    modifier: Modifier = Modifier
) {
    val consonants = packUnits?.filter { it.kind == UnitKind.MEI }
    GridPage(
        titleTamil = titleTamil,
        subtitle = "Consonants - tap one to see its lesson",
        onBack = onBack,
        modifier = modifier
    ) {
        if (consonants != null) {
            items(consonants, key = { it.id }) { unit ->
                UnitTile(
                    unit = unit,
                    onClick = { onOpenPackUnit(unit.id) },
                    isGenuinelyCompleted = unit.id in genuineCompletedUnitIds
                )
            }
        } else {
            items(CurriculumRepository.CONSONANT_FAMILIES, key = { it.index }) { family ->
                FamilyTile(
                    family = family,
                    onClick = { onOpenFamily(family.index) },
                    isCompleted = family.index in completedFamilyIndexes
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
    genuineCompletedUnitIds: Set<String> = emptySet(),
    modifier: Modifier = Modifier
) {
    val family = CurriculumRepository.getFamily(familyIndex)
    if (family == null) {
        // Shouldn't happen (index comes from the consonant grid); fall back instead of crashing.
        LaunchedEffect(Unit) { onBack() }
        return
    }

    GridPage(
        titleTamil = "${family.mei.text}  ·  மெய் & உயிர்மெய்",
        subtitle = "Consonant ${family.mei.phonicsSound} - ${family.units.size} sounds",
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
                isGenuinelyCompleted = genuineCompletedUnitIds.contains(family.mei.id)
            )
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            SectionLabel(titleTamil = "உயிர்மெய்", subtitle = "Consonant + each vowel (${family.uyirmei.size})")
        }
        items(family.uyirmei, key = { it.id }) { unit ->
            UnitTile(
                unit = unit,
                onClick = { onOpenUnit(unit.id) },
                isGenuinelyCompleted = genuineCompletedUnitIds.contains(unit.id)
            )
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Shared pieces
// ---------------------------------------------------------------------------------------------

@Composable
private fun GridPage(
    titleTamil: String,
    subtitle: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: androidx.compose.foundation.lazy.grid.LazyGridScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleTamil,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(GRID_COLUMNS),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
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
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1D1B20)
        )
        Text(
            text = subtitle,
            fontSize = 12.sp,
            color = Color(0xFF49454F)
        )
    }
}

/** A single letter. Colour shows the kind: vowel, mei, uyirmei, aytham. */
@Composable
private fun UnitTile(
    unit: PhonicsUnit,
    onClick: () -> Unit,
    isGenuinelyCompleted: Boolean = false,
    modifier: Modifier = Modifier
) {
    val (background, letterColor) = when (unit.kind) {
        UnitKind.UYIR -> BoliVowelContainer to BoliVowelText
        UnitKind.MEI -> BoliConsonantContainer to BoliConsonantText
        UnitKind.UYIRMEI -> BoliUyirmeiContainer to BoliUyirmeiText
        UnitKind.AYTHAM -> BoliAythamContainer to BoliAythamText
    }
    TileCard(
        background = background,
        onClick = onClick,
        modifier = modifier
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = unit.text,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = letterColor
                )
                Text(
                    text = unit.phonicsSound,
                    fontSize = 11.sp,
                    color = Color(0xFF49454F)
                )
            }
            if (isGenuinelyCompleted) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(20.dp),
                    shape = CircleShape,
                    color = Color(0xFF2E7D32)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("✓", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/** A consonant on the consonants page: shows the mei and how many sounds are inside. */
@Composable
private fun FamilyTile(
    family: ConsonantFamily,
    onClick: () -> Unit,
    isCompleted: Boolean = false,
    modifier: Modifier = Modifier
) {
    TileCard(
        background = Color(0xFFD6EEF8),
        onClick = onClick,
        modifier = modifier
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = family.mei.text,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0D3B66)
                )
                Text(
                    text = "${family.mei.phonicsSound} · ${family.units.size}",
                    fontSize = 11.sp,
                    color = Color(0xFF49454F)
                )
            }
            // Every letter inside this consonant is finished
            if (isCompleted) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(20.dp),
                    shape = CircleShape,
                    color = Color(0xFF2E7D32)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("✓", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun TileCard(
    background: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .aspectRatio(1f)
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = background),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            content = content
        )
    }
}
