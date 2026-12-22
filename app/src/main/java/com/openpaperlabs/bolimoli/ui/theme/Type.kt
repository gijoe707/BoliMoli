package com.openpaperlabs.bolimoli.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.R

/**
 * Nunito (OFL) for English chrome only. Tamil letters stay on [KidsTamil],
 * which is the system face, so lesson glyphs stay clear.
 */
val KidsLatin = FontFamily(
    Font(resId = R.font.nunito, weight = FontWeight.Normal),
    Font(resId = R.font.nunito, weight = FontWeight.Medium),
    Font(resId = R.font.nunito, weight = FontWeight.Bold),
    Font(resId = R.font.nunito, weight = FontWeight.ExtraBold)
)

val KidsTamil = FontFamily.Default

val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = KidsTamil,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    titleLarge = TextStyle(
        fontFamily = KidsTamil,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = KidsTamil,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    labelLarge = TextStyle(
        fontFamily = KidsLatin,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 22.sp
    )
)
