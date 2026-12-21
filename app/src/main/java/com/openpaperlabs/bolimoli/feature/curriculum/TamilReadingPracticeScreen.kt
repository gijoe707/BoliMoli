package com.openpaperlabs.bolimoli.feature.curriculum

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.openpaperlabs.bolimoli.core.curriculum.TamilReadingPracticeLogic
import com.openpaperlabs.bolimoli.core.curriculum.TamilReadingPracticeRepository
import com.openpaperlabs.bolimoli.core.text.TamilTextSegmenter
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TamilReadingPracticeScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val pack = remember { TamilReadingPracticeRepository.load(context) }
    val groups = remember(pack) { pack.sections.flatMap { it.groups } }
    var selectedGroupId by rememberSaveable { mutableStateOf<String?>(null) }
    var isWordPhase by rememberSaveable(selectedGroupId) { mutableStateOf(false) }
    var targetIndex by rememberSaveable(selectedGroupId) { mutableIntStateOf(0) }
    var enteredGraphemes by rememberSaveable(selectedGroupId) { mutableStateOf(emptyList<String>()) }
    val selectedGroup = groups.firstOrNull { it.id == selectedGroupId }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (selectedGroup == null) {
            Text(
                text = "வாசிப்புப் பயிற்சி  ·  Reading practice",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = BoliPurple
            )
            Text(
                text = "முதலில் எழுத்துகள், பிறகு அவற்றால் உருவாகும் சொற்கள்",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(12.dp))
            if (pack.reviewStatus != "approved") {
                Text(
                    text = "Source-sheet words are draft material and need Tamil teacher review.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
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
                            targetIndex = 0
                            enteredGraphemes = emptyList()
                        })
                    }
                }
            }
        } else {
            val targets = if (isWordPhase) selectedGroup.words else selectedGroup.letters
            val stageTitle = if (isWordPhase) "சொல் பயிற்சி  ·  Word practice" else "எழுத்துப் பயிற்சி  ·  Letter practice"

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    selectedGroupId = null
                    enteredGraphemes = emptyList()
                }) {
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
            Text(stageTitle, style = MaterialTheme.typography.titleSmall, color = BoliPurple)
            if (targetIndex < targets.size) {
                Text(
                    text = "${targetIndex + 1} / ${targets.size}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.align(Alignment.End)
                )
            }

            if (targetIndex >= targets.size) {
                StageComplete(
                    isWordPhase = isWordPhase,
                    onContinue = {
                        if (isWordPhase) {
                            selectedGroupId = null
                        } else {
                            isWordPhase = true
                            targetIndex = 0
                        }
                        enteredGraphemes = emptyList()
                    },
                    modifier = Modifier.weight(1f)
                )
            } else {
                val target = targets[targetIndex]
                val targetGraphemes = remember(target) {
                    TamilTextSegmenter.segmentGraphemes(target).map { it.text }
                }
                val keyboardGraphemes = remember(target, selectedGroup) {
                    (targetGraphemes + selectedGroup.letters.flatMap { letter ->
                        TamilTextSegmenter.segmentGraphemes(letter).map { it.text }
                    }).distinct()
                }
                val isComplete = TamilReadingPracticeLogic.isTargetComplete(target, enteredGraphemes)

                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (selectedGroup.showHandwrittenReference && !isWordPhase) {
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
                    }

                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = if (isWordPhase) "இந்தச் சொல்லைப் படித்துத் தட்டச்சு செய்" else "எழுத்தைப் படித்துத் தட்டச்சு செய்",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = target,
                            fontSize = if (isWordPhase) 42.sp else 52.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 28.dp, vertical = 14.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = enteredGraphemes.joinToString(" "),
                        fontSize = 24.sp,
                        color = BoliPurple,
                        minLines = 1
                    )
                    Spacer(Modifier.height(12.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        maxItemsInEachRow = 5
                    ) {
                        keyboardGraphemes.forEach { grapheme ->
                            OutlinedButton(
                                onClick = {
                                    if (!isComplete && enteredGraphemes.size < targetGraphemes.size) {
                                        enteredGraphemes = enteredGraphemes + grapheme
                                    }
                                },
                                modifier = Modifier.padding(horizontal = 2.dp).heightIn(min = 48.dp)
                            ) {
                                Text(grapheme, fontSize = 22.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { enteredGraphemes = enteredGraphemes.dropLast(1) },
                            enabled = enteredGraphemes.isNotEmpty() && !isComplete
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Delete last character")
                        }
                        Text(
                            text = if (isComplete) "சரி!  ·  Nice reading!" else "ஒவ்வொரு எழுத்தாகத் தட்டவும்",
                            color = if (isComplete) BoliPurple else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isComplete) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }

                Button(
                    onClick = {
                        enteredGraphemes = emptyList()
                        targetIndex++
                    },
                    enabled = isComplete,
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text("தொடர்க  ·  Continue", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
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

@Composable
private fun StageComplete(
    isWordPhase: Boolean,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (isWordPhase) "சொற்களைப் படித்துப் பயிற்சி செய்தாய்!" else "எழுத்துகளைப் பயிற்சி செய்தாய்!",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = BoliPurple
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (isWordPhase) "இந்தக் குழு முடிந்தது." else "இப்போது இந்த எழுத்துகளைக் கொண்ட சொற்களைப் பயிற்சி செய்.",
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) {
            Text(if (isWordPhase) "குழுக்களுக்குத் திரும்பு  ·  Back to groups" else "சொல் பயிற்சிக்குச் செல்  ·  Practise words")
        }
    }
}
