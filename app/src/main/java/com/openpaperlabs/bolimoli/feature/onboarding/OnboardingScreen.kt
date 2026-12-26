package com.openpaperlabs.bolimoli.feature.onboarding

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.language.LanguageRegistry
import com.openpaperlabs.bolimoli.feature.speech.SpeechSetting
import com.openpaperlabs.bolimoli.core.profile.ProfileLogic
import com.openpaperlabs.bolimoli.core.progress.ProgressState
import com.openpaperlabs.bolimoli.feature.mascot.KiliMascot
import com.openpaperlabs.bolimoli.feature.mascot.KiliMood
import com.openpaperlabs.bolimoli.feature.profile.AvatarPicker
import com.openpaperlabs.bolimoli.ui.nav.LanguagePickerDialog
import com.openpaperlabs.bolimoli.ui.nav.NestedBackHandler
import com.openpaperlabs.bolimoli.ui.nav.interfaceLanguageName
import com.openpaperlabs.bolimoli.ui.nav.interfaceLanguageOptions
import com.openpaperlabs.bolimoli.ui.nav.languageName
import com.openpaperlabs.bolimoli.ui.nav.learningLanguageOptions
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleLip
import com.openpaperlabs.bolimoli.ui.theme.BoliText
import com.openpaperlabs.bolimoli.ui.theme.KidsButton
import com.openpaperlabs.bolimoli.ui.theme.KidsCard
import com.openpaperlabs.bolimoli.ui.theme.KidsDepth
import com.openpaperlabs.bolimoli.ui.theme.KidsProgressTrack
import com.openpaperlabs.bolimoli.ui.theme.KidsTamil
import com.openpaperlabs.bolimoli.ui.theme.StageLip
import com.openpaperlabs.bolimoli.ui.theme.kidsFieldColors

private enum class Step { WELCOME, LEARNING_LANGUAGE, CHILD, GOAL, MICROPHONE }

/** What a parent chose. The first profile is made from it. */
data class OnboardingChoices(
    val name: String,
    val avatar: String,
    val learningLanguageId: String,
    val dailyGoalMinutes: Int
)

/**
 * Shown at launch until there is a child: app language, learning language, the child, the daily goal, and why the
 * microphone is needed before the phone asks for it. Nothing but the app language is saved before the last step.
 */
@Composable
fun OnboardingScreen(
    interfaceLanguageTag: String,
    onInterfaceLanguageChange: (String) -> Unit,
    onFinish: (OnboardingChoices) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val languages = learningLanguageOptions()
    var stepIndex by rememberSaveable { mutableIntStateOf(0) }
    // Empty until the parent picks one: the app language is the best guess
    var pickedLanguage by rememberSaveable { mutableStateOf("") }
    val learningLanguage = pickedLanguage.ifEmpty {
        languages.firstOrNull { it.tag == interfaceLanguageTag }?.tag ?: languages.first().tag
    }
    var name by rememberSaveable { mutableStateOf("") }
    var avatar by rememberSaveable { mutableStateOf(ProfileLogic.AVATARS.first()) }
    var goal by rememberSaveable { mutableIntStateOf(ProgressState.DEFAULT_GOAL_MINUTES) }
    val step = Step.entries[stepIndex]

    fun finish() = onFinish(OnboardingChoices(name.trim(), avatar, learningLanguage, goal))
    // The answer does not matter here: "I said it!" works without the microphone
    val askForMicrophone = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { finish() }

    NestedBackHandler(enabled = stepIndex > 0) { stepIndex-- }

    Box(modifier.fillMaxSize().imePadding(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier.widthIn(max = 600.dp).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            KidsProgressTrack(progress = (stepIndex + 1f) / Step.entries.size, modifier = Modifier.fillMaxWidth())
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (step) {
                    Step.WELCOME -> Welcome(interfaceLanguageTag, onInterfaceLanguageChange)
                    Step.LEARNING_LANGUAGE -> LearningLanguage(learningLanguage) { pickedLanguage = it }
                    Step.CHILD -> ScrollingStep {
                        StepText(R.string.ui_create_profile, R.string.ui_create_profile_hint)
                        KidsCard {
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it.take(ProfileLogic.MAX_NAME_LENGTH) },
                                    singleLine = true,
                                    label = { Text(stringResource(R.string.ui_child_name), fontFamily = KidsTamil) },
                                    colors = kidsFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                AvatarPicker(selected = avatar, onSelect = { avatar = it })
                            }
                        }
                    }
                    Step.GOAL -> ScrollingStep {
                        StepText(R.string.ui_daily_goal_settings, null)
                        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            ProgressState.GOAL_CHOICES.forEach { minutes ->
                                Choice(
                                    title = stringResource(R.string.ui_onboarding_minutes, minutes),
                                    selected = minutes == goal,
                                    onClick = { goal = minutes }
                                )
                            }
                        }
                    }
                    Step.MICROPHONE -> ScrollingStep {
                        KiliMascot(mood = KiliMood.IDLE, modifier = Modifier.fillMaxWidth().height(180.dp))
                        StepText(R.string.ui_microphone, R.string.ui_onboarding_microphone)
                    }
                }
            }
            if (step == Step.MICROPHONE) {
                KidsButton(
                    label = stringResource(R.string.ui_onboarding_allow),
                    onClick = {
                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                            PackageManager.PERMISSION_GRANTED
                        if (granted) finish() else askForMicrophone.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    fillWidth = true
                )
                KidsButton(
                    label = stringResource(R.string.ui_onboarding_later),
                    onClick = ::finish,
                    container = Color.White,
                    lip = StageLip,
                    contentColor = BoliPurple,
                    fillWidth = true
                )
            } else {
                KidsButton(
                    label = stringResource(R.string.ui_continue),
                    onClick = { stepIndex++ },
                    enabled = step != Step.CHILD || ProfileLogic.validateName(name, emptyList()) == null,
                    fillWidth = true
                )
            }
        }
    }
}

@Composable
private fun Welcome(interfaceLanguageTag: String, onInterfaceLanguageChange: (String) -> Unit) {
    var showPicker by rememberSaveable { mutableStateOf(false) }
    ScrollingStep {
        KiliMascot(mood = KiliMood.IDLE, modifier = Modifier.fillMaxWidth().height(200.dp))
        StepText(R.string.ui_onboarding_welcome, R.string.ui_onboarding_about)
        KidsCard {
            Text(stringResource(R.string.ui_interface_language), style = BoliText.caption)
            KidsButton(
                label = interfaceLanguageName(interfaceLanguageTag),
                onClick = { showPicker = true },
                container = BoliPurpleContainer,
                lip = StageLip,
                contentColor = BoliPurple,
                fillWidth = true,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
    if (showPicker) {
        LanguagePickerDialog(
            title = stringResource(R.string.ui_interface_language),
            options = interfaceLanguageOptions,
            selectedTag = interfaceLanguageTag,
            onDismiss = { showPicker = false },
            onSelect = {
                showPicker = false
                onInterfaceLanguageChange(it)
            }
        )
    }
}

@Composable
private fun LearningLanguage(selected: String, onSelect: (String) -> Unit) {
    val languages = learningLanguageOptions()
    val start = languages.indexOfFirst { it.tag == selected }.coerceAtLeast(0)
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        StepText(R.string.ui_learning_language, null)
        LazyColumn(
            state = rememberLazyListState(initialFirstVisibleItemIndex = start),
            modifier = Modifier.weight(1f).selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(languages, key = { it.tag }) { language ->
                Choice(
                    title = language.name,
                    subtitle = languageName(language.tag).takeIf { it != language.name },
                    selected = language.tag == selected,
                    onClick = { onSelect(language.tag) }
                )
            }
        }
        // Online or offline is chosen here, with the language; it can be changed later in the parent's settings
        KidsCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.heightIn(max = 240.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    stringResource(R.string.ui_speech_choice),
                    style = BoliText.caption,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                SpeechSetting(LanguageRegistry.get(selected).speech.sttLocale)
            }
        }
    }
}

@Composable
private fun ScrollingStep(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content
    )
}

@Composable
private fun StepText(title: Int, text: Int?) {
    KidsCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(title),
            style = BoliText.title,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().semantics { heading() }
        )
        if (text != null) {
            Text(
                text = stringResource(text),
                style = BoliText.body,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            )
        }
    }
}

/** One of several answers. The chosen one is purple and announced as selected. */
@Composable
private fun Choice(title: String, selected: Boolean, onClick: () -> Unit, subtitle: String? = null) {
    KidsDepth(
        container = if (selected) BoliPurple else Color.White,
        lip = if (selected) BoliPurpleLip else StageLip,
        fillWidth = true,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().semantics { this.selected = selected }
    ) {
        val ink = if (selected) Color.White else BoliText.heading.color
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = BoliText.heading.copy(fontFamily = KidsTamil), color = ink)
            if (subtitle != null) Text(subtitle, style = BoliText.caption, color = ink)
        }
    }
}
