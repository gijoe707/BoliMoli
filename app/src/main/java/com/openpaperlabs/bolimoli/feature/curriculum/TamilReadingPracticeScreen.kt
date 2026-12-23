package com.openpaperlabs.bolimoli.feature.curriculum

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import com.openpaperlabs.bolimoli.ui.nav.MenuLabel
import com.openpaperlabs.bolimoli.ui.nav.learningLine
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.curriculum.TamilReadingPracticeGroup
import com.openpaperlabs.bolimoli.core.curriculum.TamilReadingPracticePack
import com.openpaperlabs.bolimoli.core.curriculum.TamilReadingPracticeRepository
import com.openpaperlabs.bolimoli.core.language.LoadedPack
import com.openpaperlabs.bolimoli.feature.readaloud.LetterDrillPlayer
import com.openpaperlabs.bolimoli.feature.readaloud.ReadAloudSentence
import com.openpaperlabs.bolimoli.feature.readaloud.ReadAlongPlayer
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.nav.NestedBackHandler
import com.openpaperlabs.bolimoli.ui.theme.KidsLatin
import com.openpaperlabs.bolimoli.ui.theme.KidsStage
import com.openpaperlabs.bolimoli.ui.theme.KidsTamil
import com.openpaperlabs.bolimoli.ui.theme.kidsSky
import com.openpaperlabs.bolimoli.ui.theme.StageLip
import com.openpaperlabs.bolimoli.ui.theme.StarIcon
import com.openpaperlabs.bolimoli.ui.theme.StarLip
import com.openpaperlabs.bolimoli.core.progress.ActivityKeys
import com.openpaperlabs.bolimoli.core.progress.PathProgress
import com.openpaperlabs.bolimoli.core.progress.ProgressState
import com.openpaperlabs.bolimoli.ui.theme.KidsDoneTick
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/** The made-up words of a group are shown this many to a row (a row is one "sentence" of the read-along reader). */
private const val WORDS_PER_ROW = 6

/** The reading practice content of a language. The home path uses it too, to know which groups exist. */
fun loadReadingPractice(context: Context, languageId: String, languagePack: LoadedPack?): TamilReadingPracticePack =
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
    modifier: Modifier = Modifier,
    progress: ProgressState = ProgressState(),
    onStarsEarned: (key: String, stars: Int) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val pack = remember(languageId, languagePack) {
        loadReadingPractice(context, languageId, languagePack)
    }
    val groups = remember(pack) { pack.sections.flatMap { it.groups } }
    var selectedGroupId by rememberSaveable { mutableStateOf<String?>(null) }
    var isWordPhase by rememberSaveable(selectedGroupId) { mutableStateOf(false) }
    val selectedGroup = groups.firstOrNull { it.id == selectedGroupId }

    NestedBackHandler(enabled = selectedGroup != null) {
        selectedGroupId = null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .kidsSky()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (selectedGroup == null) {
            Text(
                text = if (languageId == "ta") "வாசிப்புப் பயிற்சி  ·  Reading practice" else "Reading practice",
                fontFamily = if (languageId == "ta") KidsTamil else KidsLatin,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = BoliPurple
            )
            Text(
                text = if (languageId == "ta") "முதலில் எழுத்துகள், பிறகு அவற்றால் உருவாகும் சொற்கள்"
                else "Practise letters and words in the selected learning language.",
                fontFamily = KidsLatin,
                fontSize = 16.sp,
                color = BoliTextSecondaryLight
            )
            Spacer(Modifier.height(12.dp))
            if (pack.reviewStatus != "approved") {
                Text(
                    text = if (languageId == "ta") {
                        "Source-sheet words are draft material and need Tamil teacher review."
                    } else {
                        "This language-pack content is draft material and needs native-speaker review."
                    },
                    fontFamily = KidsLatin,
                    fontSize = 13.sp,
                    color = BoliTextSecondaryLight
                )
                Spacer(Modifier.height(8.dp))
            }
            if (groups.isEmpty()) {
                Text(
                    text = "Reading practice content is not available in this language pack yet.",
                    fontFamily = KidsLatin,
                    fontSize = 16.sp,
                    color = BoliTextSecondaryLight
                )
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                pack.sections.forEach { section ->
                    item(key = "section-${section.id}") {
                        val sectionProgress =
                            PathProgress.group(section.groups.map { PathProgress.readingGroup(progress, it.id) })
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                        ) {
                            Text(
                                text = "${section.titleTamil}  ·  ${section.titleEnglish}",
                                fontFamily = KidsTamil,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = BoliTextPrimaryLight,
                                modifier = Modifier.weight(1f)
                            )
                            if (sectionProgress.done) KidsDoneTick()
                        }
                    }
                    items(section.groups, key = { it.id }) { group ->
                        GroupCard(
                            group = group,
                            done = PathProgress.readingGroup(progress, group.id).done,
                            letterStars = PathProgress.activity(progress, ActivityKeys.drill(group.id)).stars,
                            wordStars = PathProgress.activity(progress, ActivityKeys.words(group.id)).stars,
                            onClick = {
                            selectedGroupId = group.id
                            isWordPhase = false
                            }
                        )
                    }
                }
            }
        } else {
            Column {
                Text(
                    text = selectedGroup.titleTamil,
                    fontFamily = KidsTamil,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = BoliTextPrimaryLight
                )
                Text(
                    selectedGroup.titleEnglish,
                    fontFamily = KidsLatin,
                    fontSize = 14.sp,
                    color = BoliTextSecondaryLight
                )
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
                fontFamily = if (languageId == "ta") KidsTamil else KidsLatin,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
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
                    onStarsEarned = { stars -> onStarsEarned(ActivityKeys.words(selectedGroup.id), stars) },
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            } else {
                if (selectedGroup.showHandwrittenReference) {
                    KidsStage(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Image(
                                painter = painterResource(R.drawable.tamil_handwritten_vowel_reference),
                                contentDescription = "Handwritten Tamil vowel-sign joining example from the original practice chart",
                                modifier = Modifier.fillMaxWidth().height(104.dp),
                                contentScale = ContentScale.Fit
                            )
                            Text(
                                text = "கையெழுத்து வரிசை எடுத்துக்காட்டு  ·  Handwritten joining example",
                                fontFamily = KidsTamil,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                color = BoliTextSecondaryLight
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                LetterDrillPlayer(
                    letters = selectedGroup.letters,
                    speechLocale = speechLocale,
                    onFinished = { isWordPhase = true },
                    onStarsEarned = { stars -> onStarsEarned(ActivityKeys.drill(selectedGroup.id), stars) },
                    finishLabel = learningLine(MenuLabel.PRACTISE_WORDS),
                    finishSubtitle = stringResource(R.string.ui_practise_words),
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun StarsLine(label: String, stars: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = "$label: $stars of 3 stars" }
    ) {
        Text(label, fontFamily = KidsLatin, fontSize = 12.sp, color = BoliTextSecondaryLight)
        Spacer(Modifier.width(6.dp))
        repeat(3) {
            StarIcon(tint = if (it < stars) StarLip else StageLip, modifier = Modifier.size(16.dp))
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
private fun GroupCard(
    group: TamilReadingPracticeGroup,
    done: Boolean,
    letterStars: Int,
    wordStars: Int,
    onClick: () -> Unit
) {
    KidsStage(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    group.titleTamil,
                    fontFamily = KidsTamil,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = BoliTextPrimaryLight,
                    modifier = Modifier.weight(1f)
                )
                if (done) KidsDoneTick()
            }
            Text(
                group.titleEnglish,
                fontFamily = KidsLatin,
                fontSize = 14.sp,
                color = BoliTextSecondaryLight
            )
            Spacer(Modifier.height(6.dp))
            Text(
                group.letters.joinToString("  "),
                fontFamily = KidsTamil,
                fontSize = 21.sp,
                color = BoliPurple
            )
            Text(
                text = "${group.letters.size} letters  ·  ${group.words.size} words",
                fontFamily = KidsLatin,
                fontSize = 12.sp,
                color = BoliTextSecondaryLight
            )
            Spacer(Modifier.height(6.dp))
            StarsLine("Letters", letterStars)
            StarsLine("Words", wordStars)
        }
    }
}
