package com.openpaperlabs.bolimoli.feature.parent

import com.openpaperlabs.bolimoli.ui.theme.BoliText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.ui.theme.BoliDialog

/** A sum a young child cannot do, asked before something leaves the app. */
@Composable
fun GrownUpCheck(onPassed: () -> Unit, onDismiss: () -> Unit) {
    val first = remember { (6..9).random() }
    val second = remember { (6..9).random() }
    var answer by remember { mutableStateOf("") }
    BoliDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.ui_gate, first, second), style = BoliText.heading) },
        text = {
            OutlinedTextField(
                value = answer,
                onValueChange = { typed ->
                    answer = typed.filter { it.isDigit() }.take(2)
                    if (answer.toIntOrNull() == first * second) onPassed()
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.ui_close)) } }
    )
}
