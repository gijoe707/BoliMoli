package com.openpaperlabs.bolimoli.feature.curriculum

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.platform.LocalConfiguration
import com.openpaperlabs.bolimoli.ui.nav.LearningDirection
import com.openpaperlabs.bolimoli.ui.nav.needsInterfaceLine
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
import com.openpaperlabs.bolimoli.core.progress.ActivityKeys
import com.openpaperlabs.bolimoli.core.progress.PathProgress
import com.openpaperlabs.bolimoli.core.progress.ProgressState
import com.openpaperlabs.bolimoli.ui.theme.KidsDoneTick
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.openpaperlabs.bolimoli.ui.theme.KidsStarRow

/** The made-up words of a group are shown this many to a row (a row is one "sentence" of the read-along reader). */
private const val WORDS_PER_ROW = 6

/**
 * Reading practice, built from the reading-practice.json of the learning language.
 *
 * Per group, two steps - both work the way the story reader works (one tap on the microphone, it keeps listening,
 * green = read right and on to the next, yellow = try again):
 *  1. the letters, one by one ([LetterDrillPlayer], judged like the lesson speech check);
 *  2. the made-up words built from them ([ReadAlongPlayer] in drill mode).
 */
@Composable
fun TamilReadingPracticeScreen(
    pack: TamilReadingPracticePack,
    usesTamilFont: Boolean = true,
    speechLocale: String = "ta-IN",
    modifier: Modifier = Modifier,
    progress: ProgressState = ProgressState(),
    onStarsEarned: (key: String, stars: Int) -> Unit = { _, _ -> }
) {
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
                text = stringResource(R.string.ui_reading_intro),
                fontFamily = KidsLatin,
                fontSize = 16.sp,
                color = BoliTextSecondaryLight
            )
            Spacer(Modifier.height(12.dp))
            if (pack.reviewStatus != "approved") {
                Text(
                    text = stringResource(R.string.ui_draft),
                    fontFamily = KidsLatin,
                    fontSize = 14.sp,
                    color = BoliTextSecondaryLight
                )
                Spacer(Modifier.height(8.dp))
            }
            if (groups.isEmpty()) {
                Text(
                    text = stringResource(R.string.ui_no_content),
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
                                text = bothTitles(section.titleTamil, section.titleEnglish),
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
                            interfaceTitle = groupTitle(pack, group),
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
                LearningDirection {
                    Text(
                        text = selectedGroup.titleTamil,
                        fontFamily = KidsTamil,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = BoliTextPrimaryLight
                    )
                }
                if (needsInterfaceLine()) {
                    Text(
                        groupTitle(pack, selectedGroup),
                        fontFamily = KidsLatin,
                        fontSize = 14.sp,
                        color = BoliTextSecondaryLight
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(if (isWordPhase) R.string.ui_word_practice else R.string.ui_letter_practice),
                fontFamily = if (usesTamilFont) KidsTamil else KidsLatin,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = BoliTextPrimaryLight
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
                                contentDescription = stringResource(R.string.ui_handwritten),
                                modifier = Modifier.fillMaxWidth().height(104.dp),
                                contentScale = ContentScale.Fit
                            )
                            Text(
                                text = stringResource(R.string.ui_handwritten),
                                fontFamily = KidsTamil,
                                fontSize = 14.sp,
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
    val spoken = "$label: " + stringResource(R.string.ui_stars_of_3, stars)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = spoken }
    ) {
        Text(label, fontFamily = KidsLatin, fontSize = 14.sp, color = BoliTextSecondaryLight)
        Spacer(Modifier.width(6.dp))
        KidsStarRow(stars, starSize = 16.dp)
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
    interfaceTitle: String,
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
                Box(Modifier.weight(1f)) {
                    LearningDirection {
                        Text(
                            group.titleTamil,
                            fontFamily = KidsTamil,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = BoliTextPrimaryLight
                        )
                    }
                }
                if (done) KidsDoneTick()
            }
            if (needsInterfaceLine()) {
                Text(
                    interfaceTitle,
                    fontFamily = KidsLatin,
                    fontSize = 14.sp,
                    color = BoliTextSecondaryLight
                )
            }
            Spacer(Modifier.height(6.dp))
            LearningDirection {
                Text(
                    group.letters.joinToString("  "),
                    fontFamily = KidsTamil,
                    fontSize = 20.sp,
                    color = BoliPurple,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Text(
                text = stringResource(R.string.ui_letters_words, group.letters.size, group.words.size),
                fontFamily = KidsLatin,
                fontSize = 14.sp,
                color = BoliTextSecondaryLight
            )
            Spacer(Modifier.height(6.dp))
            StarsLine(stringResource(R.string.ui_menu_letters), letterStars)
            StarsLine(stringResource(R.string.ui_words), wordStars)
        }
    }
}

/** The names in the reading sheets are English; this gives them in the interface language. Null: not a known name. */
@Composable
private fun knownTitle(english: String): String? = when {
    LocalConfiguration.current.locales[0].language == "en" -> english
    english.endsWith(SERIES) -> stringResource(R.string.ui_series, english.removeSuffix(SERIES))
    english.startsWith(GROUP) -> stringResource(R.string.ui_group_n, english.removePrefix(GROUP))
    english == "Consonant groups" -> stringResource(R.string.ui_groups)
    english == "Independent vowels" -> stringResource(R.string.ui_ind_vowels)
    english == "Vowels and vowel-sign series" -> stringResource(R.string.ui_vowels_series)
    english == "Reading practice" -> stringResource(R.string.ui_menu_grouped_reading)
    else -> null
}

/** A group whose name has no translation is called by its grade and its place in that grade. */
@Composable
private fun groupTitle(pack: TamilReadingPracticePack, group: TamilReadingPracticeGroup): String {
    // The first format has one title only, in the learning language
    if (group.titleEnglish == group.titleTamil) return group.titleTamil
    val sameGrade = pack.sections.flatMap { it.groups }.filter { it.grade == group.grade }
    return knownTitle(group.titleEnglish)
        ?: "${stringResource(R.string.ui_grade, "${group.grade}")} - ${sameGrade.indexOf(group) + 1}"
}

@Composable
private fun bothTitles(learning: String, english: String): String {
    val own = knownTitle(english)
    return when {
        !needsInterfaceLine() || own == null -> learning
        own == learning || learning == english -> own
        else -> "$learning  ·  $own"
    }
}

private const val SERIES = " vowel-sign series"
private const val GROUP = "Consonant group "
