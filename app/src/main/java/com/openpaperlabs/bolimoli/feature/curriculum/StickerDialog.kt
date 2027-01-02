package com.openpaperlabs.bolimoli.feature.curriculum

import com.openpaperlabs.bolimoli.core.premium.Premium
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
import androidx.annotation.StringRes
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.openpaperlabs.bolimoli.core.profile.AvatarItems
import com.openpaperlabs.bolimoli.ui.theme.AvatarBadge
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import androidx.compose.material3.FilterChip
import com.openpaperlabs.bolimoli.core.settings.AppSettings
import com.openpaperlabs.bolimoli.ui.theme.SkyTheme
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.progress.StickerBook
import com.openpaperlabs.bolimoli.ui.theme.BoliText
import com.openpaperlabs.bolimoli.ui.theme.KidsButton

@StringRes
private fun itemName(item: String): Int = when (item) {
    "bow" -> R.string.ui_wear_bow
    "flower" -> R.string.ui_wear_flower
    "cap" -> R.string.ui_wear_cap
    "glasses" -> R.string.ui_wear_glasses
    "crown" -> R.string.ui_wear_crown
    else -> R.string.ui_wear_none
}

@StringRes
private fun skyName(sky: SkyTheme): Int = when (sky) {
    SkyTheme.CLEAR -> R.string.ui_sky_clear
    SkyTheme.MONSOON -> R.string.ui_sky_monsoon
    SkyTheme.LANTERNS -> R.string.ui_sky_lanterns
    SkyTheme.HARVEST -> R.string.ui_sky_harvest
}

/** The stickers collected so far, and this week's chest. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StickerDialog(
    stickers: List<String>,
    chestReady: Boolean,
    chestOpened: Boolean,
    onOpenChest: () -> Unit,
    onDismiss: () -> Unit,
    avatar: String? = null,
    wornItem: String = AvatarItems.NONE,
    onWearItem: (String) -> Unit = {},
    goalLines: List<String> = emptyList()
) {
    BoliDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.ui_stickers, stickers.size), style = BoliText.heading) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                goalLines.forEach { Text(it, style = BoliText.heading) }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    stickers.forEach { WordIllustration(it, Modifier.size(56.dp)) }
                }
                if (avatar != null) {
                    Text(stringResource(R.string.ui_dress_up), style = BoliText.heading)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (listOf(AvatarItems.NONE to 0) + AvatarItems.ALL).forEach { (item, needed) ->
                            val open = AvatarItems.unlocked(item, stickers.size)
                            val worn = item == wornItem
                            val name = stringResource(itemName(item))
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(3.dp, if (worn) BoliPurple else Color.Transparent, RoundedCornerShape(16.dp))
                                    .selectable(selected = worn, enabled = open) { onWearItem(item) }
                                    .semantics { contentDescription = name }
                                    .padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AvatarBadge(avatar, 56.dp, Modifier.alpha(if (open) 1f else 0.35f), item)
                                if (!open) Text(stringResource(R.string.ui_wear_locked, needed), style = BoliText.caption)
                            }
                        }
                    }
                }
                if (Premium.isPlus) {
                    Text(stringResource(R.string.ui_sky), style = BoliText.heading)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SkyTheme.entries.forEach { sky ->
                            val open = stickers.size >= sky.stickers
                            FilterChip(
                                selected = AppSettings.sky == sky.id,
                                enabled = open,
                                onClick = { AppSettings.chooseSky(sky.id) },
                                label = {
                                    Text(stringResource(skyName(sky)) + if (open) "" else " (${sky.stickers})")
                                }
                            )
                        }
                    }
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
