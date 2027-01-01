package com.openpaperlabs.bolimoli.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Corners shared by every card, dialog and sheet. */
object BoliShapes {
    val Card = RoundedCornerShape(22.dp)
    val Sheet = RoundedCornerShape(28.dp)
}

/** A card resting on the page: hairline edge and a soft violet shadow instead of a grey one. */
@Composable
fun BoliCard(
    modifier: Modifier = Modifier,
    container: Color = Color.White,
    shape: Shape = BoliShapes.Card,
    elevation: Dp = 6.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.shadow(elevation, shape, ambientColor = BoliShadow, spotColor = BoliShadow),
        shape = shape,
        color = container,
        contentColor = BoliTextPrimaryLight,
        border = BorderStroke(1.dp, BoliHairline)
    ) {
        Column(content = content)
    }
}

/** [AlertDialog] in the app's own surface style. */
@Composable
fun BoliDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = confirmButton,
        modifier = modifier,
        dismissButton = dismissButton,
        icon = icon,
        title = title,
        text = text,
        shape = BoliShapes.Sheet,
        containerColor = Color.White
    )
}
