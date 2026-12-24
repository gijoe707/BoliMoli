package com.openpaperlabs.bolimoli.ui.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** The picture for a place in the app. The path and the menu use the same one. */
sealed interface StopIcon {
    /** A real letter, for the places that teach letters. */
    data class Letter(val text: String) : StopIcon
    data class Vector(val image: ImageVector) : StopIcon
    /** Three books lying on each other, so stories do not look like the open reading book. */
    data object BookStack : StopIcon

    companion object {
        val Reading = Vector(Icons.AutoMirrored.Rounded.MenuBook)
        val Vocabulary = Vector(Icons.AutoMirrored.Rounded.Chat)
        val Stories = BookStack
        val Songs = Vector(Icons.Rounded.MusicNote)
        val Talk = Vector(Icons.Rounded.RecordVoiceOver)
        val Quiz = Vector(Icons.Rounded.QuestionMark)
        val OwnText = Vector(Icons.Rounded.EditNote)
        val Home = Vector(Icons.Rounded.Home)
        val ParentDashboard = Vector(Icons.Rounded.Insights)
        val Profiles = Vector(Icons.Rounded.People)
        val Licenses = Vector(Icons.Rounded.Info)

        // Menu only: the two language settings and the accordion groups
        val LearningLanguage = Vector(Icons.Rounded.School)
        val InterfaceLanguage = Vector(Icons.Rounded.Language)
        val LettersGroup = Vector(Icons.Rounded.Create)
        val PracticeGroup = Vector(Icons.Rounded.Extension)
        val ReadingGroup = Vector(Icons.Rounded.AutoStories)
        val ParentsGroup = Vector(Icons.Rounded.FamilyRestroom)
    }
}

/** Decorative: a text label always stands beside it, so it has no description of its own. */
@Composable
fun StopGlyph(
    icon: StopIcon,
    tint: Color,
    size: Dp,
    modifier: Modifier = Modifier,
    font: FontFamily = KidsTamil
) {
    when (icon) {
        is StopIcon.Letter -> Box(modifier, contentAlignment = Alignment.Center) {
            Text(
                text = icon.text,
                color = tint,
                fontFamily = font,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.82f).sp,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.Center
            )
        }
        is StopIcon.Vector -> Icon(icon.image, contentDescription = null, tint = tint, modifier = modifier.size(size))
        StopIcon.BookStack -> androidx.compose.foundation.Canvas(modifier.size(size)) {
            val u = this.size.minDimension / 24f
            val line = Stroke(width = 2f * u, cap = StrokeCap.Round)
            fun book(x: Float, y: Float, width: Float) {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(x * u, y * u),
                    size = Size(width * u, 5f * u),
                    cornerRadius = CornerRadius(1.6f * u),
                    style = line
                )
                val band = (x + 4f) * u
                drawLine(tint, Offset(band, y * u), Offset(band, (y + 5f) * u), 2f * u)
            }
            book(5f, 3.5f, 13f)
            book(3f, 9.5f, 16f)
            book(4f, 15.5f, 17f)
        }
    }
}
