package com.openpaperlabs.bolimoli.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlinx.coroutines.delay

fun Modifier.kidsSky(): Modifier = background(Brush.verticalGradient(listOf(SkyTop, SkyBottom)))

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
fun Modifier.kidsBob(enabled: Boolean): Modifier {
    val transition = rememberInfiniteTransition(label = "bob")
    val y by transition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bobY"
    )
    return if (enabled) this.offset(y = y.dp) else this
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

private fun DrawScope.drawFaceHighlight() {
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.35f),
            0.42f to Color.Transparent
        )
    )
}

/**
 * Chunky control: a darker lip under a face that squishes down on press.
 * [circleSize] draws a round button. Otherwise the control is a rounded block.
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
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val canPress = enabled && onClick != null
    val press by animateDpAsState(
        targetValue = if (pressed && canPress) 6.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "kidsPress"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed && canPress) 0.98f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "kidsScale"
    )
    val face = if (enabled) container else container.copy(alpha = 0.45f)
    val edge = if (enabled) lip else lip.copy(alpha = 0.35f)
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

    if (circleSize != null) {
        Box(
            modifier
                .size(circleSize)
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .then(clickMod)
        ) {
            Box(Modifier.fillMaxSize().background(edge, CircleShape))
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(bottom = lipThickness)
                    .offset(y = press)
                    .background(face, CircleShape)
                    .drawBehind { drawFaceHighlight() },
                contentAlignment = Alignment.Center,
                content = content
            )
        }
        return
    }

    Column(
        (if (square) modifier.aspectRatio(1f) else modifier)
            .then(if (expand) Modifier.fillMaxSize() else Modifier)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .then(clickMod)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .then(
                    when {
                        square || expand -> Modifier.weight(1f)
                        else -> Modifier.defaultMinSize(minHeight = minHeight)
                    }
                )
                .offset(y = press)
                .background(face, shape)
                .drawBehind { drawFaceHighlight() }
                .padding(contentPadding),
            content = content
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(lipThickness)
                .background(
                    edge,
                    RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)
                )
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
    leading: (@Composable () -> Unit)? = null
) {
    KidsDepth(
        container = container,
        lip = lip,
        modifier = modifier.defaultMinSize(minHeight = 64.dp),
        enabled = enabled,
        onClick = onClick,
        minHeight = 56.dp
    ) {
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
                color = contentColor,
                fontFamily = KidsLatin,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                textAlign = TextAlign.Center
            )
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
    iconTint: Color = BoliPurple
) {
    KidsDepth(
        container = container,
        lip = lip,
        circleSize = 64.dp,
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
    modifier: Modifier = Modifier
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
            Text(emoji, fontSize = 16.sp)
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
    track: Color = Color.White
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier
            .fillMaxWidth()
            .height(18.dp)
            .background(track, RoundedCornerShape(percent = 50))
    ) {
        Box(
            Modifier
                .fillMaxWidth(clamped.coerceAtLeast(0.04f))
                .height(18.dp)
                .background(fill, RoundedCornerShape(percent = 50))
                .drawBehind { drawFaceHighlight() }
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
        KidsAnswer.Wrong -> BoliErrorContainer
    }
    val lip = when (state) {
        KidsAnswer.Idle -> StageLip
        KidsAnswer.Correct -> SuccessLip
        KidsAnswer.Wrong -> BoliError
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
            Text(
                text = label,
                fontSize = if (letterFace) 28.sp else 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = if (letterFace) KidsTamil else KidsLatin,
                color = BoliTextPrimaryLight,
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
                Text(
                    text = letter,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = KidsTamil,
                    color = ink
                )
                Text(
                    text = phonics,
                    fontSize = 13.sp,
                    fontFamily = KidsTamil,
                    color = BoliTextSecondaryLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (completed) {
                Text(
                    text = "★",
                    color = StarLip,
                    fontSize = 18.sp,
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }
        }
    }
}

@Composable
fun KidsPathNode(
    icon: String,
    tamil: String,
    english: String,
    container: Color,
    lip: Color,
    contentColor: Color,
    completed: Boolean,
    current: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.kidsBob(current),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (current) {
                Box(
                    Modifier
                        .size(108.dp)
                        .background(container.copy(alpha = 0.35f), CircleShape)
                )
            }
            KidsDepth(
                container = container,
                lip = lip,
                circleSize = 92.dp,
                onClick = onClick,
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = icon,
                    color = contentColor,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = KidsTamil
                )
            }
            if (completed) {
                Text(
                    text = "★",
                    color = StarLip,
                    fontSize = 22.sp,
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }
        }
        Text(
            text = tamil,
            fontFamily = KidsTamil,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = BoliTextPrimaryLight,
            textAlign = TextAlign.Center
        )
        Text(
            text = english,
            fontFamily = KidsLatin,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = BoliTextSecondaryLight,
            textAlign = TextAlign.Center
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
        Text(
            text = if (filled) "★" else "☆",
            color = if (filled) BoliStarInk else BoliTextSecondaryLight,
            fontSize = 28.sp
        )
    }
}
