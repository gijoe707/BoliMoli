@file:OptIn(ExperimentalTextApi::class)

package com.openpaperlabs.bolimoli.ui.theme

import android.content.Context
import android.graphics.Typeface
import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.AndroidFont
import androidx.compose.ui.text.font.FontLoadingStrategy
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.R

/**
 * The text face, made of two variable fonts (OFL): Latin comes from Nunito, Tamil from Noto Sans Tamil, and any
 * other script from the phone. Android picks per character, so a line that mixes scripts gets the right face for
 * each. A variable file draws its lightest instance unless the `wght` axis is set, so every weight sets it.
 * Normal and Medium both resolve to SemiBold 600 for Latin so UI text is never hairline.
 */
private class ScriptFont(
    override val weight: FontWeight,
    val latinAxis: Int,
    val tamilAxis: Int
) : AndroidFont(FontLoadingStrategy.Blocking, ScriptFontLoader, FontVariation.Settings()) {
    override val style: FontStyle = FontStyle.Normal
}

private object ScriptFontLoader : AndroidFont.TypefaceLoader {
    override fun loadBlocking(context: Context, font: AndroidFont): Typeface {
        font as ScriptFont
        fun face(resId: Int, axis: Int) = android.graphics.fonts.FontFamily.Builder(
            android.graphics.fonts.Font.Builder(context.resources, resId)
                .setWeight(font.weight.weight)
                .setFontVariationSettings("'wght' $axis")
                .build()
        ).build()
        return Typeface.CustomFallbackBuilder(face(R.font.nunito, font.latinAxis))
            .addCustomFallback(face(R.font.noto_sans_tamil, font.tamilAxis))
            .setSystemFallback("sans-serif")
            .setStyle(android.graphics.fonts.FontStyle(font.weight.weight, android.graphics.fonts.FontStyle.FONT_SLANT_UPRIGHT))
            .build()
    }

    override suspend fun awaitLoad(context: Context, font: AndroidFont): Typeface = loadBlocking(context, font)
}

private val KidsText = FontFamily(
    ScriptFont(FontWeight.Normal, latinAxis = 600, tamilAxis = 500),
    ScriptFont(FontWeight.Medium, latinAxis = 600, tamilAxis = 600),
    ScriptFont(FontWeight.SemiBold, latinAxis = 604, tamilAxis = 608),
    ScriptFont(FontWeight.Bold, latinAxis = 700, tamilAxis = 700),
    ScriptFont(FontWeight.ExtraBold, latinAxis = 800, tamilAxis = 800)
)

/** For interface text. */
val KidsLatin = KidsText

/** For letters, words and any learning text. The same face: it is named for what is written with it. */
val KidsTamil = KidsText

// No two Compose resource fonts may ask for the same axis value, not even different families. Compose applies the
// axis through one shared Paint, and Paint ignores a value equal to its last one, so the second font would be
// drawn in its thinnest weight. Only Baloo is loaded that way now.
private fun baloo(weight: FontWeight, axis: Int): Font = Font(
    resId = R.font.baloo_thambi_2,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(axis))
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
    bodySmall = Typography().bodySmall.copy(fontFamily = KidsLatin, lineHeight = (16f / 12f).em),
    labelLarge = BoliText.button
)
