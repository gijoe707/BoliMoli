package com.openpaperlabs.bolimoli.feature.readaloud

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.shelf.Shelf
import com.openpaperlabs.bolimoli.core.shelf.ShelfPage
import com.openpaperlabs.bolimoli.ui.theme.BoliDialog
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsCard
import com.openpaperlabs.bolimoli.ui.theme.KidsIconButton
import com.openpaperlabs.bolimoli.ui.theme.KidsTamil
import com.openpaperlabs.bolimoli.ui.theme.kidsFieldColors

/** The kept pages under their class or chapter. Tapping one starts reading it. Nothing is shown while it is empty. */
@Composable
internal fun MyShelf(
    groups: List<Pair<String, List<ShelfPage>>>,
    onRead: (ShelfPage) -> Unit,
    onRename: (id: String, title: String, label: String) -> Unit,
    onRemove: (id: String) -> Unit
) {
    if (groups.isEmpty()) return
    var renaming by remember { mutableStateOf<ShelfPage?>(null) }
    var removing by remember { mutableStateOf<ShelfPage?>(null) }
    // Titles are in the script of the page
    val titleStyle = TextStyle(fontFamily = KidsTamil, fontSize = 18.sp, textDirection = TextDirection.Content)

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(stringResource(R.string.ui_shelf_title), color = BoliPurple, fontSize = 20.sp)
        groups.forEach { (label, pages) ->
            if (label.isNotEmpty()) Text(label, color = BoliTextSecondaryLight, fontSize = 14.sp)
            pages.forEach { page ->
                KidsCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = page.title,
                            style = titleStyle,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).clickable(role = Role.Button) { onRead(page) }
                        )
                        KidsIconButton(
                            icon = Icons.Default.Edit,
                            contentDescription = stringResource(R.string.ui_shelf_rename),
                            onClick = { renaming = page }
                        )
                        KidsIconButton(
                            icon = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.ui_delete_named, page.title),
                            onClick = { removing = page }
                        )
                    }
                }
            }
        }
    }

    renaming?.let { page ->
        var title by remember(page.id) { mutableStateOf(page.title) }
        var label by remember(page.id) { mutableStateOf(page.label) }
        BoliDialog(
            onDismissRequest = { renaming = null },
            confirmButton = {
                TextButton(onClick = { onRename(page.id, title, label); renaming = null }) {
                    Text(stringResource(R.string.ui_save))
                }
            },
            dismissButton = { TextButton(onClick = { renaming = null }) { Text(stringResource(R.string.ui_cancel)) } },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it.take(Shelf.MAX_NAME_CHARS) },
                        label = { Text(stringResource(R.string.ui_shelf_name)) },
                        textStyle = titleStyle,
                        singleLine = true,
                        colors = kidsFieldColors()
                    )
                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it.take(Shelf.MAX_NAME_CHARS) },
                        label = { Text(stringResource(R.string.ui_shelf_label)) },
                        textStyle = titleStyle,
                        singleLine = true,
                        colors = kidsFieldColors()
                    )
                }
            }
        )
    }

    removing?.let { page ->
        BoliDialog(
            onDismissRequest = { removing = null },
            confirmButton = {
                TextButton(onClick = { onRemove(page.id); removing = null }) { Text(stringResource(R.string.ui_delete)) }
            },
            dismissButton = { TextButton(onClick = { removing = null }) { Text(stringResource(R.string.ui_cancel)) } },
            text = { Text(stringResource(R.string.ui_shelf_delete_body, page.title)) }
        )
    }
}
