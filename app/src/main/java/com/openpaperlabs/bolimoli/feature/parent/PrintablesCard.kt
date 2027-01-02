package com.openpaperlabs.bolimoli.feature.parent

import androidx.compose.ui.Alignment
import com.openpaperlabs.bolimoli.ui.theme.KidsLockIcon
import com.openpaperlabs.bolimoli.core.premium.Premium
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.print.WorksheetPlan
import com.openpaperlabs.bolimoli.ui.theme.BoliCard
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** Practice pages made from this child's own letters, and a certificate for letters learned. */
@Composable
fun PrintablesCard(grid: List<LetterMasteryItem>, learned: Int, childName: String, languageName: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    val milestone = WorksheetPlan.milestone(learned, grid.size)
    // The free page can be printed and shared for as long as this screen stays open
    var freeInUse by remember { mutableStateOf(false) }
    val sheetsOpen = Premium.isPlus || !Premium.freeSheetUsed || freeInUse

    fun make(build: () -> File, then: (File) -> Boolean) {
        busy = true
        scope.launch {
            val done = runCatching { then(withContext(Dispatchers.IO) { build() }) }.getOrDefault(false)
            if (done && !Premium.isPlus) {
                freeInUse = true
                Premium.useFreeSheet()
            }
            if (!done) Toast.makeText(context, R.string.ui_print_failed, Toast.LENGTH_LONG).show()
            busy = false
        }
    }

    fun sheets(): File {
        val letters = WorksheetPlan.letters(
            needPractice = grid.filter { it.status == MasteryStatus.NEEDS_PRACTICE }.map { it.letter },
            notStarted = grid.filter { it.status == MasteryStatus.NOT_STARTED }.map { it.letter },
            all = grid.map { it.letter }
        )
        return PrintablePdf.worksheets(context, letters, grid.map { it.letter }.take(40))
    }

    fun certificate(): File = PrintablePdf.certificate(
        context, childName, milestone ?: 0, languageName,
        LocalDate.now().format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG))
    )

    val print: (File) -> Boolean = { PrintablePdf.print(context, it); true }
    val share: (File) -> Boolean = { PrintablePdf.share(context, it) }

    BoliCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.ui_printables), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = BoliTextPrimaryLight)
            Text(stringResource(R.string.ui_printables_hint), fontSize = 14.sp, color = BoliTextSecondaryLight)
            if (!Premium.isPlus) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!sheetsOpen) KidsLockIcon()
                    Text(
                        stringResource(if (sheetsOpen) R.string.ui_plus_free_sheet else R.string.ui_plus_part),
                        fontSize = 14.sp, color = BoliTextSecondaryLight
                    )
                }
            }
            if (grid.isNotEmpty() && sheetsOpen) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { make(::sheets, print) }, enabled = !busy) { Text(stringResource(R.string.ui_print)) }
                    OutlinedButton(onClick = { make(::sheets, share) }, enabled = !busy) { Text(stringResource(R.string.ui_share)) }
                }
            }
            if (!Premium.isPlus) return@Column
            Text(stringResource(R.string.ui_cert_title), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = BoliTextPrimaryLight)
            if (milestone == null) {
                Text(stringResource(R.string.ui_cert_none), fontSize = 14.sp, color = BoliTextSecondaryLight)
            } else {
                Text(stringResource(R.string.ui_cert_body, milestone), fontSize = 14.sp, color = BoliTextSecondaryLight)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { make(::certificate, print) }, enabled = !busy) { Text(stringResource(R.string.ui_print)) }
                    OutlinedButton(onClick = { make(::certificate, share) }, enabled = !busy) { Text(stringResource(R.string.ui_share)) }
                }
            }
        }
    }
}
