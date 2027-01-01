package com.openpaperlabs.bolimoli.feature.songs

import com.openpaperlabs.bolimoli.ui.nav.LocalLearningLanguageId
import com.openpaperlabs.bolimoli.ui.nav.languageName
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.audio.AppAudioEngine
import com.openpaperlabs.bolimoli.core.language.PackSong
import com.openpaperlabs.bolimoli.core.language.PackSongs
import com.openpaperlabs.bolimoli.core.language.SpeechMetadata
import com.openpaperlabs.bolimoli.core.progress.ActivityKeys
import com.openpaperlabs.bolimoli.core.progress.ItemProgress
import com.openpaperlabs.bolimoli.core.progress.PathProgress
import com.openpaperlabs.bolimoli.core.progress.ProgressState
import com.openpaperlabs.bolimoli.core.speech.WordMatching
import com.openpaperlabs.bolimoli.feature.mascot.KILI_ASPECT
import com.openpaperlabs.bolimoli.feature.mascot.KiliMascot
import com.openpaperlabs.bolimoli.feature.mascot.KiliMood
import com.openpaperlabs.bolimoli.feature.readaloud.ReadAlongPlayer
import com.openpaperlabs.bolimoli.feature.readaloud.ReadingStats
import com.openpaperlabs.bolimoli.feature.readaloud.findLifecycleOwner
import com.openpaperlabs.bolimoli.ui.nav.LearningDirection
import com.openpaperlabs.bolimoli.ui.nav.LocalHasVoice
import com.openpaperlabs.bolimoli.ui.nav.NestedBackHandler
import com.openpaperlabs.bolimoli.ui.theme.BoliChipIdle
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleDark
import com.openpaperlabs.bolimoli.ui.theme.BoliText
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsButton
import com.openpaperlabs.bolimoli.ui.theme.KidsDoneTick
import com.openpaperlabs.bolimoli.ui.theme.KidsStage
import com.openpaperlabs.bolimoli.ui.theme.KidsStarRow
import com.openpaperlabs.bolimoli.ui.theme.StageLip
import com.openpaperlabs.bolimoli.ui.theme.kidsSky

/** Letter songs: a card for every song; an open song can be heard ([SongSinger]) and read ([ReadAlongPlayer]). */
@Composable
fun SongsScreen(
    book: PackSongs,
    languageId: String,
    speech: SpeechMetadata,
    progress: ProgressState,
    onSongRead: (songId: String, stars: Int) -> Unit,
    onOpenLesson: ((String) -> Unit)?,
    modifier: Modifier = Modifier
) {
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    var reading by rememberSaveable { mutableStateOf(false) }
    var position by rememberSaveable { mutableIntStateOf(0) }
    var stats by rememberSaveable { mutableStateOf("") }
    val sheet = remember(book, openId) { book.songs.firstOrNull { it.id == openId }?.let(::SongSheet) }

    NestedBackHandler(enabled = sheet != null) {
        if (reading) reading = false else openId = null
    }

    Column(modifier.fillMaxSize().kidsSky().padding(16.dp)) {
        if (sheet == null) {
            if (book.reviewStatus == "draft") {
                Text(stringResource(R.string.ui_draft), fontSize = 14.sp, color = BoliTextSecondaryLight)
                Spacer(Modifier.height(8.dp))
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("song_list"),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(book.songs, key = { it.id }) { song ->
                    SongCard(song, PathProgress.activity(progress, ActivityKeys.song(song.id))) {
                        openId = song.id
                        reading = false
                        position = 0
                        stats = ""
                    }
                }
            }
            return@Column
        }

        LearningDirection {
            Text(sheet.song.title, style = BoliText.tamilTitle, modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(12.dp))
        if (reading) {
            val writtenForms = remember(book) {
                book.writtenForms.entries.associate { (word, forms) -> WordMatching.key(word) to forms }
            }
            ReadAlongPlayer(
                sentences = sheet.sentences,
                onFinished = {
                    reading = false
                    position = 0
                    stats = ""
                },
                onOpenLesson = onOpenLesson,
                initialPosition = position,
                onPositionChanged = { position = it },
                speechLocale = speech.sttLocale,
                initialStats = ReadingStats.decode(stats),
                onStatsChanged = { stats = it.encode() },
                onStarsEarned = { onSongRead(sheet.song.id, it) },
                grading = sheet.grading,
                writtenForms = writtenForms,
                lineByLine = true,
                modifier = Modifier.fillMaxWidth().weight(1f)
            )
        } else {
            SingAlong(
                sheet = sheet,
                languageId = languageId,
                speech = speech,
                onRead = { reading = true },
                modifier = Modifier.fillMaxWidth().weight(1f)
            )
        }
    }
}

/** The words with Kili beside them. The microphone belongs to the reading view, so she never hears herself. */
@Composable
private fun SingAlong(
    sheet: SongSheet,
    languageId: String,
    speech: SpeechMetadata,
    onRead: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val audio = remember(speech) {
        AppAudioEngine(context, speech.ttsLocale, speech.loneConsonantCarrier, speech.virama)
    }
    val singer = remember(audio, sheet) { SongSinger(context, audio, languageId, sheet) }
    DisposableEffect(singer) { onDispose { singer.stop() } }
    DisposableEffect(audio) { onDispose { audio.release() } }

    val owner = remember(context) { context.findLifecycleOwner() }
    DisposableEffect(owner, singer) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_STOP) singer.stop() }
        owner?.lifecycle?.addObserver(observer)
        onDispose { owner?.lifecycle?.removeObserver(observer) }
    }

    val list = rememberLazyListState()
    LaunchedEffect(singer.currentLine) {
        if (singer.currentLine >= 0) list.animateScrollToItem(maxOf(0, singer.currentLine - 1))
    }
    val canSing = LocalHasVoice.current || sheet.song.audioAssetKey.isNotBlank()
    val toggle = { if (singer.isSinging) singer.stop() else singer.singAll() }

    Column(modifier) {
        KidsStage(modifier = Modifier.fillMaxWidth().weight(1f), expand = true) {
            LearningDirection {
                LazyColumn(state = list, modifier = Modifier.fillMaxSize()) {
                    itemsIndexed(sheet.song.lines) { index, line ->
                        SongLine(line, active = index == singer.currentLine) { singer.singLine(index) }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        if (singer.noVoice) {
            Text(
                stringResource(R.string.ui_no_voice, languageName(LocalLearningLanguageId.current)),
                style = BoliText.caption,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            KiliMascot(
                mood = if (singer.isSinging) KiliMood.TALKING else KiliMood.IDLE,
                modifier = Modifier.height(96.dp).aspectRatio(KILI_ASPECT),
                onClick = { if (canSing) toggle() }
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                KidsButton(
                    label = stringResource(if (singer.isSinging) R.string.ui_stop else R.string.ui_sing),
                    onClick = toggle,
                    enabled = canSing,
                    fillWidth = true,
                    modifier = Modifier.fillMaxWidth().testTag("song_sing")
                )
                KidsButton(
                    label = stringResource(R.string.ui_start_reading),
                    onClick = {
                        singer.stop()
                        onRead()
                    },
                    container = Color.White,
                    lip = StageLip,
                    contentColor = BoliPurple,
                    fillWidth = true,
                    modifier = Modifier.fillMaxWidth().testTag("song_read")
                )
            }
        }
    }
}

@Composable
private fun SongLine(line: String, active: Boolean, onClick: () -> Unit) {
    if (line == PackSong.REPEAT) {
        Icon(
            Icons.Rounded.Repeat,
            contentDescription = stringResource(R.string.ui_again),
            tint = BoliPurple,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp).size(28.dp)
        )
        return
    }
    Text(
        text = line,
        fontSize = 20.sp,
        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
        color = if (active) BoliPurpleDark else BoliTextPrimaryLight,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) BoliPurpleContainer else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(PaddingValues(horizontal = 12.dp, vertical = 10.dp))
    )
}

@Composable
private fun SongCard(song: PackSong, progress: ItemProgress, onClick: () -> Unit) {
    KidsStage(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            val single = song.letters.singleOrNull()
            if (single != null) {
                Box(
                    Modifier.size(72.dp).background(BoliChipIdle, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(single, style = BoliText.learningTile)
                }
                Spacer(Modifier.width(16.dp))
            }
            Column(Modifier.weight(1f)) {
                LearningDirection {
                    Column(Modifier.fillMaxWidth()) {
                        // A recap song: all its letters need the whole width
                        if (single == null) Text(song.letters.joinToString("  "), style = BoliText.tamilDisplay)
                        Text(song.title, style = BoliText.tamilTitle)
                    }
                }
                Spacer(Modifier.height(8.dp))
                KidsStarRow(progress.stars, starSize = 20.dp)
            }
            if (progress.done) {
                Spacer(Modifier.width(8.dp))
                KidsDoneTick(size = 28.dp)
            }
        }
    }
}
