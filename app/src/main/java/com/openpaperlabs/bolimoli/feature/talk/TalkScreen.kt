package com.openpaperlabs.bolimoli.feature.talk

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.language.PackPhrase
import com.openpaperlabs.bolimoli.core.language.PackTalk
import com.openpaperlabs.bolimoli.core.language.SpeechMetadata
import com.openpaperlabs.bolimoli.core.progress.ActivityKeys
import com.openpaperlabs.bolimoli.core.progress.ProgressState
import com.openpaperlabs.bolimoli.feature.mascot.KILI_ASPECT
import com.openpaperlabs.bolimoli.feature.mascot.KiliMascot
import com.openpaperlabs.bolimoli.feature.readaloud.findLifecycleOwner
import com.openpaperlabs.bolimoli.ui.nav.LearningDirection
import com.openpaperlabs.bolimoli.ui.nav.LocalMeanings
import com.openpaperlabs.bolimoli.ui.nav.MenuLabel
import com.openpaperlabs.bolimoli.ui.nav.learningLine
import com.openpaperlabs.bolimoli.ui.nav.needsInterfaceLine
import com.openpaperlabs.bolimoli.ui.theme.BoliDangerDark
import com.openpaperlabs.bolimoli.ui.theme.BoliError
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleLip
import com.openpaperlabs.bolimoli.ui.theme.BoliText
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsButton
import com.openpaperlabs.bolimoli.ui.theme.KidsDoneTick
import com.openpaperlabs.bolimoli.ui.theme.KidsIconButton
import com.openpaperlabs.bolimoli.ui.theme.KidsStage
import com.openpaperlabs.bolimoli.ui.theme.StageLip
import com.openpaperlabs.bolimoli.ui.theme.kidsSky

/** Everyday phrases as people really say them, by situation. Each can be heard and said. */
@Composable
fun TalkScreen(
    talk: PackTalk,
    speech: SpeechMetadata,
    progress: ProgressState,
    onPhraseSaid: (phraseId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val latestOnSaid by rememberUpdatedState(onPhraseSaid)
    val coach = remember(talk, speech) { TalkCoach(context, talk, speech) { latestOnSaid(it) } }
    DisposableEffect(coach) { onDispose { coach.release() } }

    val owner = remember(context) { context.findLifecycleOwner() }
    DisposableEffect(owner, coach) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_STOP) coach.stop() }
        owner?.lifecycle?.addObserver(observer)
        onDispose { owner?.lifecycle?.removeObserver(observer) }
    }

    var waiting by remember { mutableStateOf<PackPhrase?>(null) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val phrase = waiting
        waiting = null
        if (phrase != null) {
            if (granted) coach.listen(phrase) else coach.micRefused(phrase)
        }
    }
    fun onMic(phrase: PackPhrase) {
        val allowed = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        when {
            coach.isListening && coach.active?.id == phrase.id -> coach.stop()
            allowed -> coach.listen(phrase)
            else -> {
                waiting = phrase
                permission.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    Column(modifier.fillMaxSize().kidsSky().padding(horizontal = 16.dp)) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f).testTag("talk_list"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (talk.reviewStatus == "draft") item(key = "draft") {
                Text(
                    stringResource(R.string.ui_draft),
                    fontSize = 14.sp,
                    color = BoliTextSecondaryLight,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
            talk.groups.forEach { group ->
                item(key = group.id) {
                    Column(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                        LearningDirection {
                            Text(group.title, style = BoliText.tamilTitle, modifier = Modifier.fillMaxWidth())
                        }
                        if (needsInterfaceLine()) Text(stringResource(groupTitle(group.key)), style = BoliText.caption)
                    }
                }
                items(group.phrases, key = { it.id }) { phrase ->
                    val active = coach.active?.id == phrase.id
                    PhraseCard(
                        phrase = phrase,
                        done = ActivityKeys.phrase(phrase.id) in progress.completedActivityKeys,
                        listening = active && coach.isListening,
                        status = if (active) coach.status else "",
                        showSaidIt = active && coach.hasTried,
                        onHear = { coach.say(phrase) },
                        onMic = { onMic(phrase) },
                        onSaidIt = { coach.markSaid(phrase) }
                    )
                }
            }
        }
        // She says the phrase the child is at, or the first one that is not done
        KiliMascot(
            mood = coach.mood,
            modifier = Modifier.align(Alignment.End).height(84.dp).aspectRatio(KILI_ASPECT),
            onClick = {
                val phrases = talk.groups.flatMap { it.phrases }
                val next = coach.active
                    ?: phrases.firstOrNull { ActivityKeys.phrase(it.id) !in progress.completedActivityKeys }
                    ?: phrases.first()
                coach.say(next)
            }
        )
    }
}

@Composable
private fun PhraseCard(
    phrase: PackPhrase,
    done: Boolean,
    listening: Boolean,
    status: String,
    showSaidIt: Boolean,
    onHear: () -> Unit,
    onMic: () -> Unit,
    onSaidIt: () -> Unit
) {
    KidsStage(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                LearningDirection {
                    Text(
                        phrase.spoken,
                        style = BoliText.tamilTitle.copy(fontSize = 24.sp, lineHeight = 36.sp),
                        color = BoliTextPrimaryLight,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Text(
                    LocalMeanings.current.ofPhrase(phrase.concept, phrase.englishMeaning),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = BoliPurple
                )
                if (phrase.written != null) {
                    Text(
                        stringResource(R.string.ui_book_form, phrase.written),
                        fontSize = 14.sp,
                        color = BoliTextSecondaryLight
                    )
                }
            }
            if (done) {
                Spacer(Modifier.width(8.dp))
                KidsDoneTick(size = 28.dp)
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            KidsIconButton(
                icon = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = stringResource(R.string.ui_tap_to_hear),
                onClick = onHear,
                size = 56.dp
            )
            Spacer(Modifier.width(12.dp))
            KidsIconButton(
                icon = Icons.Default.Mic,
                contentDescription = stringResource(if (listening) R.string.ui_stop_listening else R.string.ui_microphone),
                onClick = onMic,
                container = if (listening) BoliError else BoliPurple,
                lip = if (listening) BoliDangerDark else BoliPurpleLip,
                iconTint = Color.White,
                size = 56.dp
            )
            Spacer(Modifier.width(12.dp))
            Text(status, fontSize = 14.sp, color = BoliTextSecondaryLight, modifier = Modifier.weight(1f))
        }
        if (showSaidIt) {
            Spacer(Modifier.height(12.dp))
            KidsButton(
                label = learningLine(MenuLabel.SAID_IT),
                subtitle = stringResource(R.string.ui_said_it),
                onClick = onSaidIt,
                container = Color.White,
                lip = StageLip,
                contentColor = BoliPurple,
                fillWidth = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@StringRes
private fun groupTitle(key: String): Int = when (key) {
    "home" -> R.string.ui_cat_home
    "play" -> R.string.ui_talk_play
    "school" -> R.string.ui_cat_school
    "greetings" -> R.string.ui_cat_greetings
    else -> R.string.ui_talk_feelings
}
