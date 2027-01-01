package com.openpaperlabs.bolimoli.ui.theme

import androidx.compose.runtime.LaunchedEffect
import com.openpaperlabs.bolimoli.core.audio.BoliSoundFx
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
    LaunchedEffect(state) {
        when (state) {
            KidsAnswer.Idle -> Unit
            KidsAnswer.Correct -> BoliSoundFx.play(BoliSoundFx.Sound.CORRECT)
            KidsAnswer.Wrong -> BoliSoundFx.play(BoliSoundFx.Sound.TRY_AGAIN)
        }
    }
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
                CheckIcon(tint = BoliSuccessInk, modifier = Modifier.size(22.dp))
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
    // The widest letters, such as ஔ, step down until they fit the tile
    var letterSize by remember(letter) { mutableStateOf(BoliText.learningTile.fontSize) }
    Box(modifier.kidsBob(bobbing)) {
        KidsDepth(
            container = face,
            lip = lip,
            onClick = onClick,
            shape = RoundedCornerShape(24.dp),
            // As tall as its content, so the sound under the letter is never cut on a narrow phone or with large text
            fillWidth = true,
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
                        .heightIn(min = 48.dp)
                        .fillMaxWidth()
                        .drawBehind {
                            drawCircle(Color.White.copy(alpha = 0.7f), radius = size.height * 0.62f)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = letter,
                        style = BoliText.learningTile,
                        fontSize = letterSize,
                        color = ink,
                        maxLines = 1,
                        softWrap = false,
                        textAlign = TextAlign.Center,
                        onTextLayout = { if (it.didOverflowWidth && letterSize > 20.sp) letterSize *= 0.9f }
                    )
                }
                if (phonics.isNotBlank()) {
                    Text(
                        text = phonics,
                        style = BoliText.caption.copy(fontFamily = KidsTamil),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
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
    icon: StopIcon,
    title: String,
    /** What the stop is, in the learning language and then in the app language. Both lines look the same. */
    scriptName: String,
    subtitle: String,
    done: Boolean,
    stars: Int,
    bouncing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    scriptFont: FontFamily = KidsTamil,
    iconAtEnd: Boolean = false
) {
    KidsDepth(
        container = if (done) BoliSuccess else Color.White,
        lip = if (done) SuccessLip else StageLip,
        onClick = onClick,
        shape = RoundedCornerShape(KidsPathIconSize / 2 + KidsPathIconInset),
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
            if (!iconAtEnd) PathIcon(icon, scriptFont, done)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = if (iconAtEnd) 16.dp else 0.dp, end = if (iconAtEnd) 0.dp else 16.dp)
            ) {
                Text(
                    text = title,
                    style = BoliText.heading.copy(lineHeight = 26.sp),
                    color = BoliTextPrimaryLight,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val detail = BoliText.caption.copy(fontWeight = FontWeight.Medium)
                Text(
                    text = scriptName,
                    style = detail.copy(fontFamily = scriptFont),
                    color = BoliTextPrimaryLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = detail,
                    color = BoliTextPrimaryLight,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                if (done && stars > 0) {
                    // On its own dark pill: gold is not readable straight on the green bubble
                    KidsStarRow(
                        stars,
                        Modifier
                            .padding(top = 4.dp)
                            .background(BoliSuccessInk, CircleShape)
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        starSize = 16.dp,
                        onDark = true
                    )
                }
            }
            if (iconAtEnd) PathIcon(icon, scriptFont, done)
        }
    }
}

/** Size and inset of the icon disc in [KidsPathNode], so the road can run through its centre. */
val KidsPathIconSize = 64.dp
val KidsPathIconInset = 10.dp

@Composable
private fun PathIcon(icon: StopIcon, font: FontFamily, done: Boolean) {
    Box(
        modifier = Modifier
            .size(KidsPathIconSize)
            .background(if (done) BoliSuccessInk else BoliPurple, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        StopGlyph(icon, tint = Color.White, size = 34.dp, font = font)
    }
}
