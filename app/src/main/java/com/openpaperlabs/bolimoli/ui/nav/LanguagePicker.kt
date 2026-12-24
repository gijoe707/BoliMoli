package com.openpaperlabs.bolimoli.ui.nav

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.language.LanguageRegistry
import com.openpaperlabs.bolimoli.ui.theme.KidsTamil

/** One language of a picker. [name] is in its own script. */
data class InterfaceLanguageOption(val tag: String, val name: String)

/** The languages with a pack, in the order of index.json. */
fun learningLanguageOptions(): List<InterfaceLanguageOption> =
    LanguageRegistry.installed.values.map { InterfaceLanguageOption(it.id, it.nativeName) }

/**
 * Picks one of many languages: a scrolling list that opens at the chosen one. The whole row is the button, and it
 * names the language in its own script and in the interface language.
 */
@Composable
fun LanguagePickerDialog(
    title: String,
    options: List<InterfaceLanguageOption>,
    selectedTag: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    val start = options.indexOfFirst { it.tag == selectedTag }.coerceAtLeast(0)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            LazyColumn(
                state = rememberLazyListState(initialFirstVisibleItemIndex = (start - 1).coerceAtLeast(0)),
                modifier = Modifier.heightIn(max = 480.dp).testTag("language_picker")
            ) {
                items(options, key = { it.tag }) { option ->
                    val ownName = languageName(option.tag)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 60.dp)
                            .selectable(
                                selected = selectedTag == option.tag,
                                role = Role.RadioButton,
                                onClick = { onSelect(option.tag) }
                            )
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selectedTag == option.tag, onClick = null)
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = option.name,
                                fontFamily = KidsTamil,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (ownName != option.name) {
                                Text(
                                    text = ownName,
                                    fontFamily = KidsTamil,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.ui_cancel)) }
        }
    )
}
