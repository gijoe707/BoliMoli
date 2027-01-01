package com.openpaperlabs.bolimoli.ui.theme

import com.openpaperlabs.bolimoli.core.settings.AppSettings
import com.openpaperlabs.bolimoli.ui.nav.needsInterfaceLine
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.drawscope.DrawScope

/** Most the gloss may lighten a face. White labels on [BoliPurple] stay above 4.5:1 up to about 0.15. */
internal const val GLOSS_ALPHA = 0.12f

/** Goes behind the content, so it never washes out a label. */
internal fun DrawScope.drawGloss(shape: Shape, rim: Color = Color.White.copy(alpha = 0.55f)) {
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color.White.copy(alpha = GLOSS_ALPHA),
            0.45f to Color.Transparent
        )
    )
    val outline = shape.createOutline(size, layoutDirection, this)
    drawOutline(
        outline = outline,
        color = rim,
        style = Stroke(width = 2.dp.toPx())
    )
}

/**
 * Chunky control. One shape is used for the lip and the face, so corners match.
 * Width comes from [modifier]. The face lifts by [lipThickness] and slides down on press.
 * The gloss is drawn after the clip, so it cannot paint a rectangle past the corners.
 *
 * [content] is a [BoxScope]. Put a single child in it. Two siblings draw on top of each other.
 * Use [KidsCard] or [KidsStage] when the content is a vertical stack of text.
 */
@Composable
fun KidsDepth(
    container: Color,
    lip: Color,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    lipThickness: Dp = 8.dp,
    minHeight: Dp = 56.dp,
    circleSize: Dp? = null,
    square: Boolean = false,
    expand: Boolean = false,
    fillWidth: Boolean = false,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val canPress = enabled && onClick != null
    val motion = boliMotionEnabled()
    val travel = if (lipThickness < 6.dp) lipThickness else 6.dp
    val press by animateDpAsState(
        targetValue = if (pressed && canPress) travel else 0.dp,
        animationSpec = if (motion) spring(dampingRatio = 0.55f, stiffness = 500f) else snap(),
        label = "kidsPress"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed && canPress && motion) 0.98f else 1f,
        animationSpec = if (motion) spring(dampingRatio = 0.55f, stiffness = 500f) else snap(),
        label = "kidsScale"
    )
    val haptic = LocalHapticFeedback.current
    LaunchedEffect(pressed) {
        if (pressed && canPress && AppSettings.haptics) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }
    val faceColor = if (enabled) container else DisabledFace
    val edge = if (enabled) lip else DisabledLip
    // A white button on a white card needs an edge all the way round, not only the lip below
    val rim = if (onClick != null && faceColor.luminance() > 0.7f) edge else Color.White.copy(alpha = 0.55f)
    val drawnShape = if (circleSize != null) CircleShape else shape
    val fillsParent = circleSize != null || square || expand
    val clickMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interaction,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
    } else {
        Modifier
    }

    Box(
        modifier
            .then(if (circleSize != null) Modifier.size(circleSize) else Modifier)
            .then(if (square) Modifier.aspectRatio(1f) else Modifier)
            .then(if (expand) Modifier.fillMaxSize() else Modifier)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .then(clickMod),
        // A width given by the caller also reaches the face, so the face always covers its lip
        propagateMinConstraints = true
    ) {
        Box(Modifier.matchParentSize().clip(drawnShape).background(edge))
        Box(
            Modifier
                .then(
                    when {
                        fillsParent -> Modifier.matchParentSize()
                        fillWidth -> Modifier.fillMaxWidth()
                        else -> Modifier
                    }
                )
                .padding(bottom = lipThickness)
                .then(
                    if (!fillsParent) Modifier.defaultMinSize(minHeight = minHeight) else Modifier
                )
                .offset(y = press)
                .clip(drawnShape)
                .background(faceColor)
                .drawBehind { drawGloss(drawnShape, rim) }
                .padding(contentPadding),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}

@Composable
fun KidsButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    container: Color = BoliPurple,
    lip: Color = BoliPurpleLip,
    contentColor: Color = Color.White,
    enabled: Boolean = true,
    fillWidth: Boolean = false,
    /** [label] again in the interface language. */
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null
) {
    val secondLine = subtitle?.takeIf { needsInterfaceLine() }
    KidsDepth(
        container = container,
        lip = lip,
        modifier = modifier.defaultMinSize(minHeight = if (secondLine != null) 76.dp else 64.dp),
        enabled = enabled,
        fillWidth = fillWidth,
        onClick = onClick,
        minHeight = if (secondLine != null) 68.dp else 56.dp
    ) {
        if (secondLine == null) {
            Row(
                modifier = Modifier.align(Alignment.Center),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (leading != null) {
                    leading()
                    Box(Modifier.size(8.dp))
                }
                Text(
                    text = label,
                    color = if (enabled) contentColor else DisabledInk,
                    style = BoliText.button,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Column(
                modifier = Modifier.align(Alignment.Center).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = label,
                    color = if (enabled) contentColor else DisabledInk,
                    // Its own direction, so that "!" ends an Urdu line on the left
                    style = BoliText.button.copy(
                        fontFamily = KidsTamil, fontSize = 16.sp, lineHeight = 24.sp, textDirection = TextDirection.Content
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = secondLine,
                    color = if (enabled) contentColor else DisabledInk,
                    style = BoliText.caption,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun KidsIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    container: Color = Color.White,
    lip: Color = StageLip,
    iconTint: Color = BoliPurple,
    size: Dp = 64.dp
) {
    KidsDepth(
        container = container,
        lip = lip,
        circleSize = size,
        lipThickness = 8.dp,
        onClick = onClick,
        modifier = modifier.semantics { this.contentDescription = contentDescription },
        contentPadding = PaddingValues(0.dp)
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(28.dp))
    }
}

@Composable
fun KidsChip(
    emoji: String,
    label: String,
    container: Color,
    lip: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null
) {
    KidsDepth(
        container = container,
        lip = lip,
        modifier = modifier,
        shape = RoundedCornerShape(percent = 50),
        lipThickness = 5.dp,
        minHeight = 36.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (leading != null) {
                leading()
            } else if (emoji.isNotEmpty()) {
                Text(emoji, fontSize = 16.sp)
            }
            Box(Modifier.size(6.dp))
            Text(
                text = label,
                color = contentColor,
                fontFamily = KidsLatin,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}
