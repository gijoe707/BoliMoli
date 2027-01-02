package com.openpaperlabs.bolimoli.feature.licenses

import androidx.compose.ui.res.stringResource
import com.openpaperlabs.bolimoli.ui.theme.BoliBackgroundLight
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.KidsCard
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.R

/**
 * One entry on the licenses page. [rawResId] is the license text file in res/raw.
 * [title] is a proper name; an entry described in words has [titleRes] instead, so it is translated.
 * [subtitle] holds only names, which read the same in every language.
 */
data class LicenseItem(
    val id: String,
    val subtitle: String,
    val rawResId: Int,
    val title: String = "",
    val titleRes: Int? = null,
    val subtitlePrefixRes: Int? = null
)

/** Add new licenses here; the first one is shown first. */
val APP_LICENSES: List<LicenseItem> = listOf(
    LicenseItem(
        id = "music",
        title = "Happy Commercial (Piano)",
        subtitle = "MaxKoMusic · CC BY-SA 3.0",
        subtitlePrefixRes = R.string.ui_background_music,
        rawResId = R.raw.music_license
    ),
    LicenseItem(
        id = "ocr",
        title = "Tesseract OCR",
        subtitle = "Apache 2.0 · Leptonica BSD",
        rawResId = R.raw.ocr_licenses
    ),
    LicenseItem(
        id = "nunito",
        title = "Nunito",
        subtitle = "SIL Open Font License",
        rawResId = R.raw.ofl_nunito
    ),
    LicenseItem(
        id = "noto-sans-tamil",
        title = "Noto Sans Tamil",
        subtitle = "SIL Open Font License",
        rawResId = R.raw.ofl_noto_sans_tamil
    ),
    LicenseItem(
        id = "baloo-thambi-2",
        title = "Baloo Thambi 2",
        subtitle = "SIL Open Font License",
        rawResId = R.raw.ofl_baloo_thambi_2
    ),
    LicenseItem(
        id = "speech",
        titleRes = R.string.ui_lic_speech,
        subtitle = "AI4Bharat IndicConformer · sherpa-onnx · ONNX Runtime",
        rawResId = R.raw.speech_licenses
    ),
    LicenseItem(
        id = "word-lists",
        titleRes = R.string.ui_lic_words,
        subtitle = "Wikipedia · CC BY-SA 4.0",
        rawResId = R.raw.wordlist_license
    ),
    LicenseItem(
        id = "libraries",
        titleRes = R.string.ui_lic_libraries,
        subtitle = "AndroidX · Jetpack Compose · Kotlin · Apache 2.0",
        rawResId = R.raw.android_libraries_license
    )
)

@Composable
fun LicensesScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    licenses: List<LicenseItem> = APP_LICENSES
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BoliBackgroundLight)
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = stringResource(R.string.ui_licence_tap),
                fontSize = 14.sp,
                color = BoliTextSecondaryLight
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(licenses, key = { it.id }) { license ->
                LicenseCard(license)
            }
        }
    }
}

@Composable
private fun LicenseCard(license: LicenseItem) {
    val context = LocalContext.current
    var expanded by rememberSaveable(license.id) { mutableStateOf(false) }
    val text = remember(license.rawResId) {
        try {
            context.resources.openRawResource(license.rawResId)
                .bufferedReader()
                .use { it.readText() }
                .trim()
        } catch (e: Exception) {
            context.getString(R.string.ui_licence_error)
        }
    }

    KidsCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = license.titleRes?.let { stringResource(it) } ?: license.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = BoliTextPrimaryLight
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = license.subtitlePrefixRes
                            ?.let { stringResource(it) + " · " + license.subtitle }
                            ?: license.subtitle,
                        fontSize = 14.sp,
                        color = BoliTextSecondaryLight
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = stringResource(if (expanded) R.string.ui_collapse else R.string.ui_expand),
                    tint = BoliPurple
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                SelectionContainer {
                    Text(
                        text = text,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = BoliTextPrimaryLight
                    )
                }
            }
        }
    }
}
