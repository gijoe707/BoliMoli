package com.openpaperlabs.bolimoli.ui.nav

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.language.LanguageRegistry
import com.openpaperlabs.bolimoli.core.speech.SpeechPacks
import java.util.Locale

/** One language of a picker. [name] is in its own script. */
data class InterfaceLanguageOption(val tag: String, val name: String)

/** The languages with a pack, in the order of index.json. */
fun learningLanguageOptions(): List<InterfaceLanguageOption> =
    LanguageRegistry.installed.values.map { InterfaceLanguageOption(it.id, it.nativeName) }

/** Whether [query] is part of any of [names]. An empty query matches everything. */
internal fun matchesLanguage(query: String, vararg names: String): Boolean =
    query.isBlank() || names.any { it.contains(query.trim(), ignoreCase = true) }

/**
 * Picks one of many languages: a bottom sheet with a search box over a list that opens at the chosen one. The whole
 * card is the button, and it names the language in its own script and in the interface language. A search also
 * matches the English name. [showOffline] marks the languages whose speech is on the phone.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguagePickerDialog(
    title: String,
    options: List<InterfaceLanguageOption>,
    selectedTag: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
    showOffline: Boolean = false
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    val offline = if (showOffline) SpeechPacks.installed(context) else emptyList()
    val names = options.associate { it.tag to languageName(it.tag) }
    val shown = options.filter {
        matchesLanguage(
            query,
            it.name,
            names.getValue(it.tag),
            Locale.forLanguageTag(it.tag).getDisplayLanguage(Locale.ENGLISH)
        )
    }
    val start = options.indexOfFirst { it.tag == selectedTag }.coerceAtLeast(0)
    val list = rememberLazyListState(initialFirstVisibleItemIndex = (start - 1).coerceAtLeast(0))
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.9f).imePadding().padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = { Text(stringResource(R.string.ui_search_language)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("language_search")
            )
            if (shown.isEmpty()) {
                Text(stringResource(R.string.ui_no_language_found), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            LazyColumn(
                state = list,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f).testTag("language_picker")
            ) {
                items(shown, key = { it.tag }) { option ->
                    LanguageCard(
                        name = option.name,
                        ownName = names.getValue(option.tag),
                        selected = selectedTag == option.tag,
                        offline = option.tag in offline,
                        onClick = { onSelect(option.tag) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LanguageCard(name: String, ownName: String, selected: Boolean, offline: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (selected) colors.primaryContainer else colors.surfaceContainerLow,
        border = if (selected) BorderStroke(2.dp, colors.primary) else BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth().selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.weight(1f)) {
                Text(name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.onSurface)
                if (ownName != name) Text(ownName, fontSize = 14.sp, color = colors.onSurfaceVariant)
            }
            if (offline) {
                Surface(shape = RoundedCornerShape(50), color = colors.secondaryContainer) {
                    Text(
                        stringResource(R.string.ui_offline_ready),
                        fontSize = 14.sp,
                        color = colors.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            if (selected) Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = colors.primary)
        }
    }
}
