@file:OptIn(ExperimentalTextApi::class)

package com.openpaperlabs.bolimoli.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.R

/**
 * Nunito variable (OFL). Each weight sets the `wght` axis, because a variable
 * file otherwise draws its lightest instance even when [FontWeight.Bold] is asked for.
 * Normal and Medium both resolve to SemiBold 600 so UI text is never hairline.
 *
 * No two fonts in this file may ask for the same axis value, not even different families. Compose applies the
 * axis through one shared Paint, and Paint ignores a value equal to its last one, so the second font would be
 * drawn in its thinnest weight. That is why the values below differ by a step or two.
 */
private fun nunito(weight: FontWeight, axis: Int): Font = Font(
    resId = R.font.nunito,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(axis))
)

private fun notoTamil(weight: FontWeight, axis: Int): Font = Font(
    resId = R.font.noto_sans_tamil,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(axis))
)

private fun baloo(weight: FontWeight, axis: Int): Font = Font(
    resId = R.font.baloo_thambi_2,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(axis))
)

val KidsLatin = FontFamily(
    nunito(FontWeight.Normal, 600),
    nunito(FontWeight.Medium, 602),
    nunito(FontWeight.SemiBold, 604),
    nunito(FontWeight.Bold, 700),
    nunito(FontWeight.ExtraBold, 800)
)

/** Clear Tamil for letters, words and any learning text. Noto Sans Tamil (OFL). */
val KidsTamil = FontFamily(
    notoTamil(FontWeight.Normal, 500),
    notoTamil(FontWeight.Medium, 606),
    notoTamil(FontWeight.SemiBold, 608),
    notoTamil(FontWeight.Bold, 702),
    notoTamil(FontWeight.ExtraBold, 802)
)

/** Rounded Tamil for short display headings. Baloo Thambi 2 (OFL). */
val KidsTamilDisplay = FontFamily(
    baloo(FontWeight.Bold, 704),
    baloo(FontWeight.ExtraBold, 798)
)

object BoliText {
    val display = TextStyle(
        fontFamily = KidsLatin,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        color = BoliTextPrimaryLight
    )
    val title = TextStyle(
        fontFamily = KidsLatin,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 34.sp,
        color = BoliTextPrimaryLight
    )
    val heading = TextStyle(
        fontFamily = KidsLatin,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 30.sp,
        color = BoliTextPrimaryLight
    )
    val body = TextStyle(
        fontFamily = KidsLatin,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        color = BoliTextPrimaryLight
    )
    val caption = TextStyle(
        fontFamily = KidsLatin,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = BoliTextSecondaryLight
    )
    val button = TextStyle(
        fontFamily = KidsLatin,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 26.sp
    )
    val tamilDisplay = TextStyle(
        fontFamily = KidsTamilDisplay,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 42.sp,
        color = BoliTextPrimaryLight
    )
    val tamilTitle = TextStyle(
        fontFamily = KidsTamil,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 30.sp,
        color = BoliTextPrimaryLight
    )
    val learningHero = TextStyle(
        fontFamily = KidsTamil,
        fontWeight = FontWeight.Bold,
        fontSize = 96.sp,
        lineHeight = 100.sp,
        color = BoliTextPrimaryLight
    )
    val learningTile = TextStyle(
        fontFamily = KidsTamil,
        fontWeight = FontWeight.Bold,
        fontSize = 40.sp,
        lineHeight = 44.sp,
        color = BoliTextPrimaryLight
    )
}

/** Without a colour of its own, so a button, placeholder or dialog can set the right one for its surface. */
private fun TextStyle.uncoloured() = copy(color = Color.Unspecified)

val Typography = Typography(
    displaySmall = BoliText.display.uncoloured(),
    headlineMedium = BoliText.title.uncoloured(),
    titleLarge = BoliText.title.uncoloured(),
    titleMedium = BoliText.heading.uncoloured(),
    // Relative, because screens set larger sizes on top of this style and Tamil vowel signs need the room
    bodyLarge = BoliText.body.copy(fontFamily = KidsTamil, fontWeight = FontWeight.Medium, lineHeight = 1.45.em).uncoloured(),
    bodyMedium = BoliText.caption.copy(fontFamily = KidsTamil).uncoloured(),
    // Material's own 16 sp over 12 sp, as a ratio: a text field's label moves between this style and bodyLarge, and
    // Compose cannot mix the two units
    bodySmall = Typography().bodySmall.copy(lineHeight = (16f / 12f).em),
    labelLarge = BoliText.button
)
