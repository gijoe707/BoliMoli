package com.openpaperlabs.bolimoli.feature.curriculum

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.openpaperlabs.bolimoli.core.audio.PhoneVoice
import com.openpaperlabs.bolimoli.core.curriculum.MeaningLookup
import com.openpaperlabs.bolimoli.core.language.LanguageRegistry
import com.openpaperlabs.bolimoli.core.language.PackSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** The packs shipped with the app. */
fun assetPacks(context: Context): PackSource {
    val assets = context.applicationContext.assets
    return PackSource { path -> assets.open("curriculum/$path").bufferedReader(Charsets.UTF_8).use { it.readText() } }
}

/** True once the list of languages has been read. */
@Composable
fun rememberLanguagesReady(): Boolean {
    val context = LocalContext.current
    var ready by remember { mutableStateOf(LanguageRegistry.isReady) }
    LaunchedEffect(Unit) {
        if (!ready) {
            withContext(Dispatchers.IO) { LanguageRegistry.install(assetPacks(context)) }
            ready = true
        }
    }
    return ready
}

/** The content of [languageId]. Until it is loaded: that of the language before, or null at the very start. */
@Composable
fun rememberLanguageContent(languageId: String): LanguageContent? {
    var content by remember { mutableStateOf(LanguageContent.last) }
    LaunchedEffect(languageId) {
        if (content?.id != languageId) content = withContext(Dispatchers.IO) { LanguageContent.load(languageId) }
    }
    return content
}

@Composable
fun rememberMeanings(interfaceLanguageId: String, learningLanguageId: String): MeaningLookup {
    val meanings by produceState(MeaningLookup.ENGLISH, interfaceLanguageId, learningLanguageId) {
        value = withContext(Dispatchers.IO) { LanguageContent.loadMeanings(interfaceLanguageId, learningLanguageId) }
    }
    return meanings
}

/**
 * Whether the phone can speak [localeTag]. Asked again each time the app comes back to the screen, because a parent
 * may have installed the voice in between. True until the phone has answered.
 */
@Composable
fun rememberHasVoice(localeTag: String, owner: LifecycleOwner?): Boolean {
    val context = LocalContext.current
    var found by remember(localeTag) { mutableStateOf(PhoneVoice.known(localeTag) ?: true) }
    var visits by remember { mutableIntStateOf(0) }
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_START) visits++ }
        owner?.lifecycle?.addObserver(observer)
        onDispose { owner?.lifecycle?.removeObserver(observer) }
    }
    DisposableEffect(localeTag, visits) {
        val cancel = PhoneVoice.ask(context, localeTag) { found = it }
        onDispose { cancel() }
    }
    return found
}
