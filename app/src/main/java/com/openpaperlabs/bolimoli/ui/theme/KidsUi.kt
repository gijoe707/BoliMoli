package com.openpaperlabs.bolimoli.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import android.provider.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlinx.coroutines.delay

@Composable
fun boliMotionEnabled(): Boolean {
    val context = LocalContext.current
    val scale = Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f
    )
    return scale > 0f
}

@Composable
fun Modifier.kidsSky(): Modifier {
    if (LocalSceneHosted.current) return this
    return background(Brush.verticalGradient(listOf(SkyTop, SkyMid, SkyBottom)))
}

@Composable
fun KidsEnter(content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val density = LocalDensity.current
    val slidePx = with(density) { 12.dp.roundToPx() }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(280)) + slideInVertically(tween(280)) { slidePx }
    ) {
        content()
    }
}

@Composable
fun Modifier.kidsBob(enabled: Boolean, reach: Dp = 4.dp): Modifier {
    if (!enabled || !boliMotionEnabled()) return this
    val transition = rememberInfiniteTransition(label = "bob")
    val y by transition.animateFloat(
        initialValue = -reach.value,
        targetValue = reach.value,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bobY"
    )
    return this.offset { IntOffset(0, y.dp.roundToPx()) }
}

@Composable
fun Modifier.kidsShake(trigger: Int): Modifier {
    val shift = remember { Animatable(0f) }
    LaunchedEffect(trigger) {
        if (trigger == 0) return@LaunchedEffect
        listOf(6f, -6f, 5f, -3f, 0f).forEach { target ->
            shift.animateTo(target, tween(45))
        }
    }
    val density = LocalDensity.current.density
    return graphicsLayer { translationX = shift.value * density }
}

private fun DrawScope.drawGloss(shape: Shape) {
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.38f),
            0.45f to Color.Transparent
        )
    )
    val outline = shape.createOutline(size, layoutDirection, this)
    drawOutline(
        outline = outline,
        color = Color.White.copy(alpha = 0.55f),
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
        if (pressed && canPress && motion) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }
    val faceColor = if (enabled) container else DisabledFace
    val edge = if (enabled) lip else DisabledLip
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
            .then(clickMod)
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
                .drawWithContent {
                    drawContent()
                    drawGloss(drawnShape)
                }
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
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null
) {
    KidsDepth(
        container = container,
        lip = lip,
        modifier = modifier.defaultMinSize(minHeight = if (subtitle != null) 76.dp else 64.dp),
        enabled = enabled,
        fillWidth = fillWidth,
        onClick = onClick,
        minHeight = if (subtitle != null) 68.dp else 56.dp
    ) {
        if (subtitle == null) {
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
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = if (enabled) contentColor else DisabledInk,
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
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
                .drawWithContent {
                    drawContent()
                    drawGloss(shape)
                }
        )
    }
}

enum class KidsAnswer { Idle, Correct, Wrong }

@Composable
fun KidsChoiceTile(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtext: String? = null,
    state: KidsAnswer = KidsAnswer.Idle,
    shakeTrigger: Int = 0,
    letterFace: Boolean = true
) {
    val container = when (state) {
        KidsAnswer.Idle -> Color.White
        KidsAnswer.Correct -> BoliSuccessContainer
        KidsAnswer.Wrong -> TryAgainContainer
    }
    val lip = when (state) {
        KidsAnswer.Idle -> StageLip
        KidsAnswer.Correct -> SuccessLip
        KidsAnswer.Wrong -> TryAgainLip
    }
    val ink = when (state) {
        KidsAnswer.Wrong -> TryAgainInk
        else -> BoliTextPrimaryLight
    }
    KidsDepth(
        container = container,
        lip = lip,
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 72.dp)
            .kidsShake(shakeTrigger),
        minHeight = 64.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (state == KidsAnswer.Correct) {
                CheckIcon(tint = SuccessLip, modifier = Modifier.size(22.dp))
                Box(Modifier.size(8.dp))
            } else if (state == KidsAnswer.Wrong) {
                RetryIcon(tint = TryAgainInk, modifier = Modifier.size(22.dp))
                Box(Modifier.size(8.dp))
            }
            Text(
                text = label,
                fontSize = if (letterFace) 28.sp else 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = if (letterFace) KidsTamil else KidsLatin,
                color = ink,
                maxLines = 2,
                modifier = Modifier.weight(1f)
            )
            if (!subtext.isNullOrBlank()) {
                Text(
                    text = subtext,
                    fontSize = 16.sp,
                    fontFamily = KidsLatin,
                    color = BoliTextSecondaryLight
                )
            }
        }
    }
}

@Composable
fun KidsLetterTile(
    letter: String,
    phonics: String,
    face: Color,
    ink: Color,
    lip: Color,
    completed: Boolean,
    stars: Int,
    bobbing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier.kidsBob(bobbing)) {
        KidsDepth(
            container = face,
            lip = lip,
            onClick = onClick,
            shape = RoundedCornerShape(24.dp),
            square = true,
            modifier = Modifier.fillMaxWidth(),
            minHeight = 0.dp,
            contentPadding = PaddingValues(6.dp)
        ) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .fillMaxWidth()
                        .drawBehind {
                            drawCircle(Color.White.copy(alpha = 0.7f), radius = size.height * 0.62f)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = letter,
                        style = BoliText.learningTile,
                        color = ink,
                        maxLines = 1,
                        softWrap = false,
                        textAlign = TextAlign.Center
                    )
                }
                Text(
                    text = phonics,
                    fontSize = 13.sp,
                    fontFamily = KidsTamil,
                    color = BoliTextSecondaryLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        // On the rim of the tile, so the marks never cover the letter
        if (completed) {
            KidsDoneTick(Modifier.align(Alignment.TopEnd).offset(x = 5.dp, y = (-7).dp), size = 22.dp)
            if (stars > 0) {
                KidsStarRow(
                    stars,
                    Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 5.dp)
                        .background(Color.White, CircleShape)
                        .padding(horizontal = 5.dp, vertical = 2.dp),
                    starSize = 12.dp
                )
            }
        }
    }
}

/**
 * One stop on the home path: icon and text share one bubble.
 * Every stop looks the same; only [done] changes the colour of the bubble and of the icon disc.
 */
@Composable
fun KidsPathNode(
    icon: String,
    title: String,
    subtitle: String,
    done: Boolean,
    stars: Int,
    bouncing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconFont: FontFamily = KidsTamil,
    iconAtEnd: Boolean = false
) {
    KidsDepth(
        container = if (done) BoliSuccess else Color.White,
        lip = if (done) SuccessLip else StageLip,
        onClick = onClick,
        shape = RoundedCornerShape(percent = 50),
        minHeight = KidsPathIconSize + 20.dp,
        fillWidth = true,
        contentPadding = PaddingValues(KidsPathIconInset),
        modifier = modifier.kidsBob(bouncing, reach = 7.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!iconAtEnd) PathIcon(icon, iconFont, done)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = if (iconAtEnd) 16.dp else 0.dp, end = if (iconAtEnd) 0.dp else 16.dp)
            ) {
                Text(
                    text = title,
                    style = BoliText.tamilTitle.copy(fontFamily = iconFont),
                    color = BoliTextPrimaryLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = BoliText.caption,
                    color = BoliTextPrimaryLight,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (done && stars > 0) {
                    KidsStarRow(stars, starSize = 18.dp, filled = BoliStarGoldContainer, empty = SuccessLip)
                }
            }
            if (iconAtEnd) PathIcon(icon, iconFont, done)
        }
    }
}

/** Size and inset of the icon disc in [KidsPathNode], so the road can run through its centre. */
val KidsPathIconSize = 64.dp
val KidsPathIconInset = 10.dp

@Composable
private fun PathIcon(icon: String, font: FontFamily, done: Boolean) {
    Box(
        modifier = Modifier
            .size(KidsPathIconSize)
            .background(if (done) SuccessLip else BoliPurple, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = icon,
            color = Color.White,
            fontSize = if (icon.length > 2) 15.sp else 28.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = font,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.Center
        )
    }
}

/** The done mark away from the home path: a white check on a green circle. */
@Composable
fun KidsDoneTick(modifier: Modifier = Modifier, size: Dp = 24.dp) {
    Box(
        modifier = modifier
            .size(size)
            .background(BoliSuccess, CircleShape)
            .semantics { contentDescription = "Done" },
        contentAlignment = Alignment.Center
    ) {
        CheckIcon(tint = Color.White, modifier = Modifier.size(size * 0.66f))
    }
}

/** How well it went, as three small stars. */
@Composable
fun KidsStarRow(
    stars: Int,
    modifier: Modifier = Modifier,
    starSize: Dp = 18.dp,
    filled: Color = StarLip,
    empty: Color = StageLip
) {
    Row(
        modifier = modifier.semantics { contentDescription = "$stars of 3 stars" },
        horizontalArrangement = Arrangement.spacedBy(starSize / 6)
    ) {
        repeat(3) { StarIcon(tint = if (it < stars) filled else empty, modifier = Modifier.size(starSize)) }
    }
}

@Composable
fun KidsRibbon(title: String, tint: Color, modifier: Modifier = Modifier) {
    KidsDepth(
        container = lerp(Color.White, tint, 0.14f),
        lip = tint,
        modifier = modifier,
        shape = RoundedCornerShape(percent = 50),
        lipThickness = 5.dp,
        minHeight = 44.dp,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = title,
            style = BoliText.heading,
            color = BoliTextPrimaryLight,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun KidsConfetti(modifier: Modifier = Modifier) {
    val drops = remember { List(12) { it } }
    BoxWithConstraints(modifier) {
        val width = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val height = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        drops.forEach { index ->
            val fall = remember { Animatable(0f) }
            LaunchedEffect(index) {
                delay(index * 90L)
                fall.animateTo(1f, tween(1600))
            }
            androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                val x = width * (0.08f + (index * 0.075f) % 0.84f)
                val y = -24f + fall.value * (height + 48f)
                drawCircle(
                    color = if (index % 2 == 0) BoliStarGold else BoliStreakOrange,
                    radius = if (index % 3 == 0) 10.dp.toPx() else 7.dp.toPx(),
                    center = Offset(x, y)
                )
            }
        }
    }
}

@Composable
fun KidsStarCoin(filled: Boolean, modifier: Modifier = Modifier) {
    KidsDepth(
        container = if (filled) BoliStarGold else BoliChipIdle,
        lip = if (filled) StarLip else StageLip,
        circleSize = 64.dp,
        modifier = modifier,
        contentPadding = PaddingValues(0.dp)
    ) {
        StarIcon(
            tint = if (filled) BoliStarInk else BoliTextSecondaryLight,
            modifier = Modifier.size(28.dp)
        )
    }
}

@Composable
fun StarIcon(tint: Color, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier) {
        drawPath(starPath(size.minDimension), tint)
    }
}

@Composable
fun FlameIcon(tint: Color, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier) {
        val w = size.width
        val h = size.height
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.5f, h * 0.02f)
            cubicTo(w * 0.78f, h * 0.28f, w * 0.92f, h * 0.48f, w * 0.78f, h * 0.72f)
            cubicTo(w * 0.7f, h * 0.9f, w * 0.58f, h * 0.98f, w * 0.5f, h * 0.98f)
            cubicTo(w * 0.28f, h * 0.98f, w * 0.12f, h * 0.78f, w * 0.18f, h * 0.52f)
            cubicTo(w * 0.24f, h * 0.36f, w * 0.32f, h * 0.42f, w * 0.36f, h * 0.28f)
            cubicTo(w * 0.4f, h * 0.16f, w * 0.44f, h * 0.1f, w * 0.5f, h * 0.02f)
            close()
        }
        drawPath(path, tint)
    }
}

@Composable
fun CheckIcon(tint: Color, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier) {
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(size.width * 0.16f, size.height * 0.52f)
            lineTo(size.width * 0.4f, size.height * 0.76f)
            lineTo(size.width * 0.84f, size.height * 0.24f)
        }
        drawPath(path, tint, style = Stroke(width = size.minDimension * 0.16f, cap = androidx.compose.ui.graphics.StrokeCap.Round))
    }
}

@Composable
fun RetryIcon(tint: Color, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier) {
        val stroke = Stroke(width = size.minDimension * 0.14f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        drawArc(
            color = tint,
            startAngle = 40f,
            sweepAngle = 280f,
            useCenter = false,
            topLeft = Offset(size.width * 0.18f, size.height * 0.18f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.64f, size.height * 0.64f),
            style = stroke
        )
    }
}

private fun starPath(diameter: Float): androidx.compose.ui.graphics.Path {
    val path = androidx.compose.ui.graphics.Path()
    val cx = diameter / 2f
    val cy = diameter / 2f
    val outer = diameter / 2f
    val inner = outer * 0.42f
    for (i in 0 until 10) {
        val angle = Math.toRadians((-90.0 + i * 36.0))
        val radius = if (i % 2 == 0) outer else inner
        val x = cx + (radius * kotlin.math.cos(angle)).toFloat()
        val y = cy + (radius * kotlin.math.sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
