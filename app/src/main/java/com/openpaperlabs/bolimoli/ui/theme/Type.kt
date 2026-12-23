@file:OptIn(ExperimentalTextApi::class)

package com.openpaperlabs.bolimoli.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.R

/**
 * Nunito variable (OFL). Each weight sets the `wght` axis, because a variable
 * file otherwise draws its lightest instance even when [FontWeight.Bold] is asked for.
 * Normal and Medium both resolve to SemiBold 600 so UI text is never hairline.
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
    nunito(FontWeight.Medium, 600),
    nunito(FontWeight.SemiBold, 600),
    nunito(FontWeight.Bold, 700),
    nunito(FontWeight.ExtraBold, 800)
)

/** Clear Tamil for letters, words and any learning text. Noto Sans Tamil (OFL). */
val KidsTamil = FontFamily(
    notoTamil(FontWeight.Normal, 500),
    notoTamil(FontWeight.Medium, 600),
    notoTamil(FontWeight.SemiBold, 600),
    notoTamil(FontWeight.Bold, 700),
    notoTamil(FontWeight.ExtraBold, 800)
)

/** Rounded Tamil for short display headings. Baloo Thambi 2 (OFL). */
val KidsTamilDisplay = FontFamily(
    baloo(FontWeight.Bold, 700),
    baloo(FontWeight.ExtraBold, 800)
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
        lineHeight = 30.sp,
        color = BoliTextPrimaryLight
    )
    val heading = TextStyle(
        fontFamily = KidsLatin,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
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
        lineHeight = 18.sp,
        color = BoliTextSecondaryLight
    )
    val button = TextStyle(
        fontFamily = KidsLatin,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 22.sp
    )
    val tamilDisplay = TextStyle(
        fontFamily = KidsTamilDisplay,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        color = BoliTextPrimaryLight
    )
    val tamilTitle = TextStyle(
        fontFamily = KidsTamil,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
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

val Typography = Typography(
    displaySmall = BoliText.display,
    headlineMedium = BoliText.title,
    titleLarge = BoliText.title,
    titleMedium = BoliText.heading,
    bodyLarge = BoliText.body.copy(fontFamily = KidsTamil, fontWeight = FontWeight.Medium),
    bodyMedium = BoliText.caption.copy(fontFamily = KidsTamil),
    labelLarge = BoliText.button
)
