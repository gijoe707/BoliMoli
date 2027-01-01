package com.openpaperlabs.bolimoli.feature.curriculum

import com.openpaperlabs.bolimoli.ui.theme.BoliDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.progress.StickerBook
import com.openpaperlabs.bolimoli.ui.theme.BoliText
import com.openpaperlabs.bolimoli.ui.theme.KidsButton

/** The stickers collected so far, and this week's chest. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StickerDialog(
    stickers: List<String>,
    chestReady: Boolean,
    chestOpened: Boolean,
    onOpenChest: () -> Unit,
    onDismiss: () -> Unit
) {
    BoliDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.ui_stickers, stickers.size), style = BoliText.heading) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    stickers.forEach { WordIllustration(it, Modifier.size(56.dp)) }
                }
                Text(
                    stringResource(R.string.ui_stickers_hint, StickerBook.LESSONS_PER_STICKER),
                    style = BoliText.caption
                )
                when {
                    chestReady -> KidsButton(
                        label = stringResource(R.string.ui_chest_open),
                        onClick = onOpenChest,
                        modifier = Modifier.fillMaxWidth().testTag("sticker_chest")
                    )
                    chestOpened -> Text(stringResource(R.string.ui_chest_done), style = BoliText.caption)
                    else -> Text(stringResource(R.string.ui_chest_hint, StickerBook.CHEST_DAYS), style = BoliText.caption)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.ui_close)) } }
    )
}
