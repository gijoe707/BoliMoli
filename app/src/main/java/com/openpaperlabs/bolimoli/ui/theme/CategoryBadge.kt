package com.openpaperlabs.bolimoli.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Accessibility
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp

private class CategoryArt(val icon: ImageVector, val ground: Color, val ink: Color)

private val purple = BoliPurpleContainer to BoliPurpleDark
private val teal = BoliTealContainer to BoliTealInk
private val marigold = BoliMarigoldContainer to BoliMarigoldInk

private fun art(icon: ImageVector, tone: Pair<Color, Color>) = CategoryArt(icon, tone.first, tone.second)

private fun categoryArt(id: String): CategoryArt = when (id) {
    "numbers" -> art(Icons.Rounded.Numbers, purple)
    "days" -> art(Icons.Rounded.Today, teal)
    "months" -> art(Icons.Rounded.CalendarMonth, marigold)
    "body_parts" -> art(Icons.Rounded.Accessibility, teal)
    "family" -> art(Icons.Rounded.FamilyRestroom, purple)
    "animals" -> art(Icons.Rounded.Pets, marigold)
    "colors" -> art(Icons.Rounded.Palette, purple)
    "flowers" -> art(Icons.Rounded.LocalFlorist, marigold)
    "greetings" -> art(Icons.Rounded.Handshake, teal)
    "phrases" -> art(Icons.Rounded.Lightbulb, marigold)
    "food" -> art(Icons.Rounded.Restaurant, teal)
    "fruits_vegetables" -> art(Icons.Rounded.Eco, teal)
    "home" -> art(Icons.Rounded.Home, purple)
    "school" -> art(Icons.Rounded.School, purple)
    "nature" -> art(Icons.Rounded.Park, teal)
    "vehicles" -> art(Icons.Rounded.DirectionsBus, marigold)
    "actions" -> art(Icons.AutoMirrored.Rounded.DirectionsRun, purple)
    "describing" -> art(Icons.Rounded.AutoAwesome, marigold)
    "opposites" -> art(Icons.Rounded.SwapHoriz, teal)
    else -> art(Icons.Rounded.Category, purple)
}

/** One family of round badges for the word categories, in place of phone emoji. */
@Composable
fun CategoryBadge(id: String, size: Dp, modifier: Modifier = Modifier) {
    val art = categoryArt(id)
    Box(
        modifier.size(size).background(art.ground, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(art.icon, contentDescription = null, tint = art.ink, modifier = Modifier.size(size * 0.6f))
    }
}
