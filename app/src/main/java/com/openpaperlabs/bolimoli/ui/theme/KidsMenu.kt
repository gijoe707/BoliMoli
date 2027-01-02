package com.openpaperlabs.bolimoli.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.openpaperlabs.bolimoli.R

private val MenuIconSize = 48.dp
private val MenuIconInset = 10.dp

/** Marks what needs BoliMoli Plus. Show it only while the family is on the free version. */
@Composable
fun KidsLockIcon(tint: Color = BoliTextSecondaryLight, modifier: Modifier = Modifier) {
    Icon(Icons.Rounded.Lock, stringResource(R.string.ui_plus_part), modifier.size(20.dp), tint)
}

/** A place to go, drawn like a stop on the home map: a white bubble with its picture on a round disc. */
@Composable
fun KidsMenuCard(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    locked: Boolean = false
) {
    KidsDepth(
        container = Color.White,
        lip = StageLip,
        onClick = onClick,
        shape = RoundedCornerShape(MenuIconSize / 2 + MenuIconInset),
        minHeight = MenuIconSize + 20.dp,
        fillWidth = true,
        contentPadding = PaddingValues(MenuIconInset),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                Modifier.size(MenuIconSize).background(BoliPurple, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, Modifier.size(28.dp), Color.White)
            }
            Text(title, style = BoliText.heading, color = BoliTextPrimaryLight, modifier = Modifier.weight(1f))
            if (locked) KidsLockIcon(modifier = Modifier.padding(end = 10.dp))
        }
    }
}

/** For what a screen offers beside its one main action, which stays a solid [KidsButton]. */
@Composable
fun KidsSecondaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    locked: Boolean = false
) {
    KidsButton(
        label = label,
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        container = Color.White,
        lip = StageLip,
        contentColor = BoliPurple,
        leading = if (locked) ({ KidsLockIcon() }) else null
    )
}
