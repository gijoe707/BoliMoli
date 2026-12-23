package com.openpaperlabs.bolimoli.feature.licenses

import com.openpaperlabs.bolimoli.ui.theme.BoliBackgroundLight
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.R

/** One entry on the licenses page. [rawResId] is the license text file in res/raw. */
data class LicenseItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val rawResId: Int
)

/** Add new licenses here; the first one is shown first. */
val APP_LICENSES: List<LicenseItem> = listOf(
    LicenseItem(
        id = "music",
        title = "Happy Commercial (Piano)",
        subtitle = "Background music · MaxKoMusic · CC BY-SA 3.0",
        rawResId = R.raw.music_license
    ),
    LicenseItem(
        id = "nunito",
        title = "Nunito",
        subtitle = "Latin UI type · SIL Open Font License",
        rawResId = R.raw.ofl_nunito
    ),
    LicenseItem(
        id = "noto-sans-tamil",
        title = "Noto Sans Tamil",
        subtitle = "Learning letters · SIL Open Font License",
        rawResId = R.raw.ofl_noto_sans_tamil
    ),
    LicenseItem(
        id = "baloo-thambi-2",
        title = "Baloo Thambi 2",
        subtitle = "Tamil display type · SIL Open Font License",
        rawResId = R.raw.ofl_baloo_thambi_2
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
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "உரிமங்கள்",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = BoliPurple
                )
                Text(
                    text = "Licenses - tap an item to read it",
                    fontSize = 13.sp,
                    color = BoliTextSecondaryLight
                )
            }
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
            "License text could not be loaded."
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = license.title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = BoliTextPrimaryLight
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = license.subtitle,
                        fontSize = 13.sp,
                        color = BoliTextSecondaryLight
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (expanded) "Hide license" else "Show license",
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
