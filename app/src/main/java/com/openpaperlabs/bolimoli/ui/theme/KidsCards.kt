package com.openpaperlabs.bolimoli.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun KidsCard(
    modifier: Modifier = Modifier,
    container: Color = Color.White,
    lip: Color = StageLip,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    KidsCardBox(
        modifier = modifier,
        container = container,
        lip = lip,
        contentPadding = contentPadding
    ) {
        Column(Modifier.fillMaxWidth(), content = content)
    }
}

/** Same chrome as [KidsCard], for a layout that places children with [BoxScope.align]. */
@Composable
fun KidsCardBox(
    modifier: Modifier = Modifier,
    container: Color = Color.White,
    lip: Color = StageLip,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    KidsDepth(
        container = container,
        lip = lip,
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        lipThickness = 6.dp,
        minHeight = 0.dp,
        contentPadding = contentPadding,
        content = content
    )
}

@Composable
fun KidsStage(
    modifier: Modifier = Modifier,
    expand: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    KidsStageBox(modifier = modifier, expand = expand) {
        Column(
            modifier = if (expand) Modifier.fillMaxSize() else Modifier.fillMaxWidth(),
            content = content
        )
    }
}

/** Same chrome as [KidsStage], for a layout that places children with [BoxScope.align]. */
@Composable
fun KidsStageBox(
    modifier: Modifier = Modifier,
    expand: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    KidsDepth(
        container = Color.White,
        lip = StageLip,
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        lipThickness = 6.dp,
        minHeight = 0.dp,
        expand = expand,
        contentPadding = PaddingValues(20.dp),
        content = content
    )
}

@Composable
fun KidsProgressTrack(
    progress: Float,
    modifier: Modifier = Modifier,
    fill: Color = BoliPurple,
    track: Color = BoliTrack
) {
    val clamped = progress.coerceIn(0f, 1f)
    val trackColor = if (track == Color.White) BoliTrack else track
    val shape = RoundedCornerShape(percent = 50)
    Box(
        modifier
            .fillMaxWidth()
            .height(16.dp)
            .clip(shape)
            .background(trackColor)
    ) {
        Box(
            Modifier
                .fillMaxWidth(clamped.coerceAtLeast(0.06f))
                .height(16.dp)
                .clip(shape)
                .background(fill)
                .drawBehind { drawGloss(shape) }
        )
    }
}

/** A text box must stay readable on the sky, so it has its own white background and a dark edge. */
@Composable
fun kidsFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    errorContainerColor = Color.White,
    focusedTextColor = BoliTextPrimaryLight,
    unfocusedTextColor = BoliTextPrimaryLight,
    focusedPlaceholderColor = BoliTextSecondaryLight,
    unfocusedPlaceholderColor = BoliTextSecondaryLight,
    focusedLabelColor = BoliPurple,
    unfocusedLabelColor = BoliTextSecondaryLight,
    focusedBorderColor = BoliPurple,
    unfocusedBorderColor = BoliFieldBorder,
    cursorColor = BoliPurple
)
