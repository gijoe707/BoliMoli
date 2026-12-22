package com.openpaperlabs.bolimoli.feature.curriculum

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.curriculum.TamilReadingPracticeGroup
import com.openpaperlabs.bolimoli.core.curriculum.TamilReadingPracticeRepository
import com.openpaperlabs.bolimoli.core.language.LoadedPack
import com.openpaperlabs.bolimoli.feature.readaloud.LetterDrillPlayer
import com.openpaperlabs.bolimoli.feature.readaloud.ReadAloudSentence
import com.openpaperlabs.bolimoli.feature.readaloud.ReadAlongPlayer
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple

/** The made-up words of a group are shown this many to a row (a row is one "sentence" of the read-along reader). */
private const val WORDS_PER_ROW = 6

/**
 * Reading practice, built from the Tamil reading practice sheet (assets/curriculum/ta/reading-practice.json).
 *
 * Per group, two steps - both work the way the story reader works (one tap on the microphone, it keeps listening,
 * green = read right and on to the next, yellow = try again):
 *  1. the letters, one by one ([LetterDrillPlayer], judged like the lesson speech check);
 *  2. the made-up words built from them ([ReadAlongPlayer] in drill mode).
 */
@Composable
fun TamilReadingPracticeScreen(
    languageId: String = "ta",
    languagePack: LoadedPack? = null,
    speechLocale: String = "ta-IN",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val pack = remember(languageId, languagePack) {
        if (languagePack == null) {
            TamilReadingPracticeRepository.load(context, languageId)
        } else {
            TamilReadingPracticeRepository.load(
                context = context,
                languageId = languageId,
                availableUnits = languagePack.units.map { it.text },
                availableWords = languagePack.words.map { it.text }
            )
        }
    }
    val groups = remember(pack) { pack.sections.flatMap { it.groups } }
    var selectedGroupId by rememberSaveable { mutableStateOf<String?>(null) }
    var isWordPhase by rememberSaveable(selectedGroupId) { mutableStateOf(false) }
    val selectedGroup = groups.firstOrNull { it.id == selectedGroupId }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (selectedGroup == null) {
            Text(
                text = if (languageId == "ta") "வாசிப்புப் பயிற்சி  ·  Reading practice" else "Reading practice",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = BoliPurple
            )
            Text(
                text = if (languageId == "ta") "முதலில் எழுத்துகள், பிறகு அவற்றால் உருவாகும் சொற்கள்"
                else "Practise letters and words in the selected learning language.",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(12.dp))
            if (pack.reviewStatus != "approved") {
                Text(
                    text = if (languageId == "ta") {
                        "Source-sheet words are draft material and need Tamil teacher review."
                    } else {
                        "This language-pack content is draft material and needs native-speaker review."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
            }
            if (groups.isEmpty()) {
                Text(
                    text = "Reading practice content is not available in this language pack yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                pack.sections.forEach { section ->
                    item(key = "section-${section.id}") {
                        Text(
                            text = "${section.titleTamil}  ·  ${section.titleEnglish}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                        )
                    }
                    items(section.groups, key = { it.id }) { group ->
                        GroupCard(group = group, onClick = {
                            selectedGroupId = group.id
                            isWordPhase = false
                        })
                    }
                }
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { selectedGroupId = null }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to groups")
                }
                Column {
                    Text(
                        text = selectedGroup.titleTamil,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(selectedGroup.titleEnglish, style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = if (languageId == "ta") {
                    if (isWordPhase) "சொல் பயிற்சி  ·  Word practice" else "எழுத்துப் பயிற்சி  ·  Letter practice"
                } else if (isWordPhase) {
                    "Word practice"
                } else {
                    "Letter practice"
                },
                style = MaterialTheme.typography.titleSmall,
                color = BoliPurple
            )
            Spacer(Modifier.height(8.dp))

            if (isWordPhase) {
                val sentences = remember(selectedGroup.id) { wordRows(selectedGroup) }
                ReadAlongPlayer(
                    sentences = sentences,
                    speechLocale = speechLocale,
                    onFinished = { selectedGroupId = null },
                    wordFontSize = 24.sp,
                    drillMode = true,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            } else {
                if (selectedGroup.showHandwrittenReference) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Image(
                                painter = painterResource(R.drawable.tamil_handwritten_vowel_reference),
                                contentDescription = "Handwritten Tamil vowel-sign joining example from the original practice chart",
                                modifier = Modifier.fillMaxWidth().height(104.dp),
                                contentScale = ContentScale.Fit
                            )
                            Text(
                                text = "கையெழுத்து வரிசை எடுத்துக்காட்டு  ·  Handwritten joining example",
                                style = MaterialTheme.typography.labelSmall,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                LetterDrillPlayer(
                    letters = selectedGroup.letters,
                    speechLocale = speechLocale,
                    onFinished = { isWordPhase = true },
                    finishLabel = if (languageId == "ta") {
                        "சொல் பயிற்சிக்குச் செல்  ·  Practise words"
                    } else {
                        "Practise words"
                    },
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            }
        }
    }
}

/** The group's words as rows of [WORDS_PER_ROW] for the read-along reader. */
private fun wordRows(group: TamilReadingPracticeGroup): List<ReadAloudSentence> =
    group.words.chunked(WORDS_PER_ROW).mapIndexed { index, row ->
        ReadAloudSentence(
            id = "${group.id}-row-$index",
            text = row.joinToString(" "),
            words = row,
            englishTranslation = ""
        )
    }

@Composable
private fun GroupCard(group: TamilReadingPracticeGroup, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(group.titleTamil, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(group.titleEnglish, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(6.dp))
            Text(group.letters.joinToString("  "), fontSize = 21.sp, color = BoliPurple)
            Text(
                text = "${group.letters.size} letters  ·  ${group.words.size} words",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
