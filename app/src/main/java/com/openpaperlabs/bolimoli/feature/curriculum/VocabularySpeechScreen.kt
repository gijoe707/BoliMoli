package com.openpaperlabs.bolimoli.feature.curriculum

import com.openpaperlabs.bolimoli.core.curriculum.conceptKey
import com.openpaperlabs.bolimoli.core.language.VocabularyCategoryIds
import com.openpaperlabs.bolimoli.ui.nav.LearningDirection
import com.openpaperlabs.bolimoli.ui.nav.LocalMeanings
import com.openpaperlabs.bolimoli.ui.nav.needsInterfaceLine
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import com.openpaperlabs.bolimoli.ui.theme.BoliDangerDark
import com.openpaperlabs.bolimoli.ui.theme.BoliError
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleDark
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleLip
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccessInk
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsButton
import com.openpaperlabs.bolimoli.ui.theme.KidsDoneTick
import com.openpaperlabs.bolimoli.ui.theme.KidsStarRow
import com.openpaperlabs.bolimoli.core.progress.ActivityKeys
import com.openpaperlabs.bolimoli.core.progress.ItemProgress
import com.openpaperlabs.bolimoli.core.progress.PathProgress
import com.openpaperlabs.bolimoli.core.progress.ProgressState
import com.openpaperlabs.bolimoli.ui.theme.KidsIconButton
import com.openpaperlabs.bolimoli.ui.theme.KidsLatin
import com.openpaperlabs.bolimoli.ui.theme.KidsStage
import com.openpaperlabs.bolimoli.ui.theme.KidsTamil
import com.openpaperlabs.bolimoli.ui.theme.StageLip
import com.openpaperlabs.bolimoli.ui.theme.kidsSky
import androidx.compose.ui.res.stringResource
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.ui.nav.MenuLabel
import com.openpaperlabs.bolimoli.ui.nav.NestedBackHandler
import com.openpaperlabs.bolimoli.ui.nav.learningLine
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.openpaperlabs.bolimoli.core.audio.AppAudioEngine
import com.openpaperlabs.bolimoli.core.speech.SpeechRecognizerEngine
import com.openpaperlabs.bolimoli.core.speech.SpeechState
import com.openpaperlabs.bolimoli.core.mascot.KiliCoach
import com.openpaperlabs.bolimoli.feature.mascot.KiliHelperRow
import com.openpaperlabs.bolimoli.feature.mascot.KiliHelperState
import com.openpaperlabs.bolimoli.feature.readaloud.EarnedStars
import com.openpaperlabs.bolimoli.feature.readaloud.ReadingStats
import com.openpaperlabs.bolimoli.feature.readaloud.StatsRecorder
import com.openpaperlabs.bolimoli.feature.readaloud.StoryStars
import android.os.SystemClock
import androidx.compose.foundation.layout.size
import com.openpaperlabs.bolimoli.ui.theme.BoliText
import com.openpaperlabs.bolimoli.ui.theme.SuccessInkLip

data class VocabularyCategory(
    val id: String,
    val titleTamil: String,
    val titleEnglish: String,
    val iconEmoji: String,
    val description: String,
    val items: List<VocabularyItem>
)

data class VocabularyItem(
    val tamil: String,
    val english: String,
    val transliteration: String,
    val emoji: String,
    /** Shared English key, e.g. "lion". Finds the meaning in the interface language. */
    val concept: String? = conceptKey(english),
    /** 1 to 3. Words of a category are shown in this order. */
    val grade: Int = 1
)

val VOCABULARY_CATEGORIES = listOf(
    VocabularyCategory(
        id = "numbers",
        titleTamil = "எண்கள்",
        titleEnglish = "Numbers (1 - 10)",
        iconEmoji = "🔢",
        description = "Learn counting and numbers in Tamil",
        items = listOf(
            VocabularyItem("ஒன்று", "One", "onru", "1️⃣"),
            VocabularyItem("இரண்டு", "Two", "irandu", "2️⃣"),
            VocabularyItem("மூன்று", "Three", "moondru", "3️⃣"),
            VocabularyItem("நான்கு", "Four", "naanku", "4️⃣"),
            VocabularyItem("ஐந்து", "Five", "ainthu", "5️⃣"),
            VocabularyItem("ஆறு", "Six", "aaru", "6️⃣"),
            VocabularyItem("ஏழு", "Seven", "eezhu", "7️⃣"),
            VocabularyItem("எட்டு", "Eight", "ettu", "8️⃣"),
            VocabularyItem("ஒன்பது", "Nine", "onpathu", "9️⃣"),
            VocabularyItem("பத்து", "Ten", "paththu", "🔟")
        )
    ),
    VocabularyCategory(
        id = "days",
        titleTamil = "வாரத்தின் நாட்கள்",
        titleEnglish = "Days of the Week",
        iconEmoji = "📅",
        description = "The 7 days of the week in Tamil",
        items = listOf(
            VocabularyItem("ஞாயிறு", "Sunday", "gnayiru", "☀️"),
            VocabularyItem("திங்கள்", "Monday", "thingal", "🌙"),
            VocabularyItem("செவ்வாய்", "Tuesday", "sevvai", "⚡"),
            VocabularyItem("புதன்", "Wednesday", "puthan", "🌱"),
            VocabularyItem("வியாழன்", "Thursday", "viyazhan", "🪐"),
            VocabularyItem("வெள்ளி", "Friday", "velli", "✨"),
            VocabularyItem("சனி", "Saturday", "sani", "🪐")
        )
    ),
    VocabularyCategory(
        id = "months",
        titleTamil = "தமிழ் மாதங்கள்",
        titleEnglish = "Tamil Months",
        iconEmoji = "🗓️",
        description = "The 12 traditional Tamil months",
        items = listOf(
            VocabularyItem("சித்திரை", "Chithirai (Apr-May)", "chithirai", "🌸"),
            VocabularyItem("வைகாசி", "Vaigasi (May-Jun)", "vaigasi", "☀️"),
            VocabularyItem("ஆனி", "Aani (Jun-Jul)", "aani", "🍃"),
            VocabularyItem("ஆடி", "Aadi (Jul-Aug)", "aadi", "🌧️"),
            VocabularyItem("ஆவணி", "Avani (Aug-Sep)", "avani", "🌾"),
            VocabularyItem("புரட்டாசி", "Purattasi (Sep-Oct)", "purattasi", "🍂"),
            VocabularyItem("ஐப்பசி", "Aippasi (Oct-Nov)", "aippasi", "⛅"),
            VocabularyItem("கார்த்திகை", "Karthigai (Nov-Dec)", "karthigai", "🪔"),
            VocabularyItem("மார்கழி", "Margazhi (Dec-Jan)", "margazhi", "❄️"),
            VocabularyItem("தை", "Thai (Jan-Feb)", "thai", "🌾"),
            VocabularyItem("மாசி", "Masi (Feb-Mar)", "masi", "🌼"),
            VocabularyItem("பங்குனி", "Panguni (Mar-Apr)", "panguni", "🌺")
        )
    ),
    VocabularyCategory(
        id = "body_parts",
        titleTamil = "உடலின் உறுப்புகள்",
        titleEnglish = "Body Parts",
        iconEmoji = "👤",
        description = "Common parts of the human body",
        items = listOf(
            VocabularyItem("தலை", "Head", "thalai", "🗣️"),
            VocabularyItem("கண்", "Eye", "kan", "👁️"),
            VocabularyItem("மூக்கு", "Nose", "mookku", "👃"),
            VocabularyItem("வாய்", "Mouth", "vay", "👄"),
            VocabularyItem("காது", "Ear", "kathu", "👂"),
            VocabularyItem("கை", "Hand", "kai", "✋"),
            VocabularyItem("கால்", "Leg", "kal", "🦵")
        )
    ),
    VocabularyCategory(
        id = "family",
        titleTamil = "உறவுகள்",
        titleEnglish = "Family Members",
        iconEmoji = "👨‍👩‍👧‍👦",
        description = "Members of the family",
        items = listOf(
            VocabularyItem("அம்மா", "Mother", "amma", "👩"),
            VocabularyItem("அப்பா", "Father", "appa", "👨"),
            VocabularyItem("தாத்தா", "Grandfather", "thatha", "👴"),
            VocabularyItem("பாட்டி", "Grandmother", "patti", "👵"),
            VocabularyItem("அண்ணா", "Elder Brother", "anna", "👦"),
            VocabularyItem("அக்கா", "Elder Sister", "akka", "👧"),
            VocabularyItem("தம்பி", "Younger Brother", "thambi", "🧒"),
            VocabularyItem("தங்கை", "Younger Sister", "thangai", "👧")
        )
    ),
    VocabularyCategory(
        id = "animals",
        titleTamil = "விலங்குகள் & பறவைகள்",
        titleEnglish = "Animals & Birds",
        iconEmoji = "🐅",
        description = "Common animals and birds",
        items = listOf(
            VocabularyItem("சிங்கம்", "Lion", "singam", "🦁"),
            VocabularyItem("புலி", "Tiger", "puli", "🐅"),
            VocabularyItem("யானை", "Elephant", "yanai", "🐘"),
            VocabularyItem("நாய்", "Dog", "nay", "🐕"),
            VocabularyItem("பூனை", "Cat", "poonai", "🐈"),
            VocabularyItem("காகம்", "Crow", "kagam", "🐦"),
            VocabularyItem("கிளி", "Parrot", "kili", "🦜"),
            VocabularyItem("மயில்", "Peacock", "mayil", "🦚")
        )
    ),
    VocabularyCategory(
        id = "colors",
        titleTamil = "நிறங்கள்",
        titleEnglish = "Colors",
        iconEmoji = "🎨",
        description = "Colors in Tamil",
        items = listOf(
            VocabularyItem("சிவப்பு", "Red", "sivappu", "🔴"),
            VocabularyItem("நீலம்", "Blue", "neelam", "🔵"),
            VocabularyItem("பச்சை", "Green", "pachchai", "🟢"),
            VocabularyItem("மஞ்சள்", "Yellow", "manjal", "🟡"),
            VocabularyItem("கருப்பு", "Black", "karuppu", "⚫"),
            VocabularyItem("வெள்ளை", "White", "vellai", "⚪")
        )
    ),
    VocabularyCategory(
        id = "flowers",
        titleTamil = "மலர்கள்",
        titleEnglish = "Flowers",
        iconEmoji = "🌺",
        description = "Flowers in Tamil",
        items = listOf(
            VocabularyItem("தாமரை", "Lotus", "thamarai", "🪷"),
            VocabularyItem("மல்லிகை", "Jasmine", "malligai", "🌼"),
            VocabularyItem("ரோஜா", "Rose", "roja", "🌹"),
            VocabularyItem("சாமந்தி", "Marigold", "samanthi", "🌻")
        )
    ),
    VocabularyCategory(
        id = "greetings",
        titleTamil = "வணக்கம் & வாழ்த்துகள்",
        titleEnglish = "Greetings & Polite Phrases",
        iconEmoji = "🤝",
        description = "Everyday polite expressions and greetings",
        items = listOf(
            VocabularyItem("வணக்கம்", "Hello / Greetings", "vanakkam", "🙏"),
            VocabularyItem("நன்றி", "Thank you", "nandri", "🤝"),
            VocabularyItem("மன்னிக்கவும்", "Sorry / Excuse me", "mannikkavum", "🙇"),
            VocabularyItem("எப்படி இருக்கிறீர்கள்?", "How are you?", "eppadi irukkireergal?", "👋"),
            VocabularyItem("மீண்டும் சந்திப்போம்", "See you again", "meendum sandhippom", "✨")
        )
    ),
    VocabularyCategory(
        id = "phrases",
        titleTamil = "சொலவடைகள் & பழமொழிகள்",
        titleEnglish = "Wise Sayings & Proverbs",
        iconEmoji = "💡",
        description = "Traditional Tamil wisdom and proverbs",
        items = listOf(
            VocabularyItem("முயற்சி திருவினையாக்கும்", "Perseverance brings success", "muyarchi thiruvinaiyakkum", "🎯"),
            VocabularyItem("அளவுக்கு மிஞ்சினால் அமிர்தமும் நஞ்சு", "Too much of anything is bad", "alavukku minjinal amirthamum nanju", "⚖️"),
            VocabularyItem("அகத்தி தின்னா பகடு அறியும்", "Experience teaches hard lessons", "agathi thinna pagadu ariyum", "📖")
        )
    )
)

@Composable
fun VocabularySpeechScreen(
    onBack: () -> Unit,
    /** Every word of the category has been said, in this visit or an earlier one. */
    onActivityCompleted: (categoryId: String, stars: Int) -> Unit = { _, _ -> },
    onWordSpoken: (categoryId: String, word: String, heardByMicrophone: Boolean) -> Unit = { _, _, _ -> },
    progress: ProgressState = ProgressState(),
    speechLocale: String = "ta-IN",
    content: LanguageContent,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val audioEngine = remember(speechLocale) { AppAudioEngine(context, speechLocale) }
    val categories = content.categories
    val labels = content.labels
    val meanings = LocalMeanings.current
    var selectedCategory by remember { mutableStateOf<VocabularyCategory?>(null) }

    // One run through a category: which words were said, and the score for them.
    val score = remember { StatsRecorder { SystemClock.elapsedRealtime() } }
    val saidThisRun = remember { mutableSetOf<Int>() }
    // Words finished in any visit. A local copy, because the microphone callback outlives a recomposition.
    val spokenKeys = remember { progress.completedActivityKeys.toMutableSet() }
    var result by remember { mutableStateOf<ReadingStats?>(null) }
    var missedWords by remember { mutableIntStateOf(0) }
    fun startRun() {
        score.reset()
        saidThisRun.clear()
        result = null
        missedWords = 0
    }

    var activeItemIndex by remember { mutableIntStateOf(0) }
    val currentCategory = selectedCategory
    val currentItem = currentCategory?.items?.getOrNull(activeItemIndex)

    fun wordsLeft(category: VocabularyCategory): Int =
        category.items.count { ActivityKeys.wordSaid(category.id, it.tamil) !in spokenKeys }

    /** Three stars need every word to have been accepted by the microphone at some time. */
    fun categoryStars(category: VocabularyCategory): Int {
        val allHeard = category.items.all { ActivityKeys.wordHeard(category.id, it.tamil) in spokenKeys }
        val stars = StoryStars.starsFor(category.items.size, score.stats().copy(selfChecks = 0))
        return if (allHeard) stars else minOf(stars, 2)
    }

    /** Saves the word at once, so leaving half-way keeps it. The last missing word finishes the category. */
    fun wordSpoken(category: VocabularyCategory, item: VocabularyItem, heardByMicrophone: Boolean) {
        val leftBefore = wordsLeft(category)
        saidThisRun += activeItemIndex
        spokenKeys += ActivityKeys.wordSaid(category.id, item.tamil)
        if (heardByMicrophone) spokenKeys += ActivityKeys.wordHeard(category.id, item.tamil)
        onWordSpoken(category.id, item.tamil, heardByMicrophone)
        if (leftBefore > 0 && wordsLeft(category) == 0) onActivityCompleted(category.id, categoryStars(category))
    }

    var isListening by remember(currentItem) { mutableStateOf(false) }
    var speechStatusText by remember(currentItem) {
        mutableStateOf(currentItem?.let { context.getString(R.string.ui_tap_mic_say, it.tamil) } ?: "")
    }
    var isPassed by remember(currentItem) { mutableStateOf(false) }

    // Kili the parrot: touch her for help with the word (spell it, then in parts, then whole); she cheers on a pass
    val kili = remember { KiliHelperState(audioEngine) }
    LaunchedEffect(isPassed) {
        if (isPassed) kili.cheer(labels.spoken("praise"))
    }

    val speechEngine = remember(currentItem) {
        if (currentItem == null) null else {
            SpeechRecognizerEngine(context = context, localeTag = speechLocale) { speechState ->
                when (speechState) {
                    is SpeechState.Listening -> {
                        isListening = true
                        speechStatusText = context.getString(R.string.ui_listening_say, currentItem.tamil)
                    }
                    is SpeechState.Processing -> {
                        isListening = false
                        speechStatusText = context.getString(R.string.ui_checking)
                    }
                    is SpeechState.Recognized -> {
                        isListening = false
                        val matched = speechState.candidates.any {
                            SpeechRecognizerEngine.isMatch(it, currentItem.tamil) || it.contains(currentItem.tamil)
                        }
                        if (matched) {
                            isPassed = true
                            wordSpoken(currentCategory, currentItem, heardByMicrophone = true)
                            speechStatusText = context.getString(R.string.ui_recognized, currentItem.tamil)
                            audioEngine.speakText(labels.spoken("said_right"))
                        } else {
                            score.mistake()
                            speechStatusText = context.getString(R.string.ui_heard_retry, speechState.topMatch)
                        }
                    }
                    is SpeechState.Error -> {
                        isListening = false
                        speechStatusText = speechState.message
                    }
                    else -> {
                        isListening = false
                    }
                }
            }
        }
    }

    DisposableEffect(currentItem) {
        onDispose {
            speechEngine?.destroy()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            kili.release()
            audioEngine.release()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            speechEngine?.startListening()
        } else {
            speechStatusText = context.getString(R.string.ui_mic_permission)
        }
    }

    NestedBackHandler(enabled = selectedCategory != null) {
        selectedCategory = null
        speechEngine?.destroy()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .kidsSky()
            .padding(16.dp)
    ) {
        // The top bar already names the screen, so only an open category needs a title
        if (currentCategory != null) Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                LearningDirection {
                    Text(
                        text = currentCategory.titleTamil,
                        style = BoliText.tamilTitle
                    )
                }
                if (needsInterfaceLine()) {
                    Text(
                        text = categoryTitle(currentCategory),
                        style = BoliText.caption
                    )
                }
            }
        }

        if (currentCategory != null) Spacer(modifier = Modifier.height(16.dp))

        if (currentCategory == null) {
            // Category Grid Hub
            if (categories.isNotEmpty()) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(categories, key = { it.id }) { cat ->
                        CategoryCard(
                            category = cat,
                            progress = PathProgress.activity(progress, ActivityKeys.vocabulary(cat.id)),
                            onClick = {
                                startRun()
                                selectedCategory = cat
                                activeItemIndex = 0
                                isPassed = false
                                speechStatusText = context.getString(R.string.ui_tap_mic_say, cat.items.first().tamil)
                            }
                        )
                    }
                }
            } else {
                Text(
                    text = stringResource(R.string.ui_no_content),
                    fontFamily = KidsLatin,
                    fontSize = 16.sp,
                    color = BoliTextSecondaryLight
                )
            }
        } else if (result != null) {
            KidsStage(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    val stats = result!!
                    if (missedWords == 0) {
                        Text(stringResource(R.string.ui_well_done), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = BoliSuccessInk)
                        EarnedStars(currentCategory.items.size, stats, earned = if (saidThisRun.size == currentCategory.items.size) {
                            categoryStars(currentCategory)
                        } else {
                            PathProgress.activity(progress, ActivityKeys.vocabulary(currentCategory.id)).stars
                        })
                    } else {
                        Text(
                            text = stringResource(R.string.ui_say_every, missedWords),
                            fontSize = 18.sp,
                            color = BoliTextSecondaryLight
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    KidsButton(
                        label = stringResource(R.string.ui_done),
                        onClick = {
                            result = null
                            selectedCategory = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else if (currentItem != null) {
            KidsStage(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clickable {
                        score.help()
                        audioEngine.speakText(currentItem.tamil)
                    },
                expand = true
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = currentItem.emoji + " " + stringResource(R.string.ui_item_of, activeItemIndex + 1, currentCategory.items.size),
                            fontFamily = KidsLatin,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = BoliPurple
                        )
                        val wordKey = ActivityKeys.wordSaid(currentCategory.id, currentItem.tamil)
                        if (isPassed || wordKey in progress.completedActivityKeys) {
                            Spacer(modifier = Modifier.width(8.dp))
                            KidsDoneTick()
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    val tamilFontSize = if (currentCategory.id == "phrases" || currentItem.tamil.length > 12) 24.sp else 48.sp
                    LearningDirection {
                        Text(
                            text = currentItem.tamil,
                            fontSize = tamilFontSize,
                            fontWeight = FontWeight.Bold,
                            fontFamily = KidsTamil,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            color = if (isPassed) BoliSuccessInk else BoliPurpleDark
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (currentItem.transliteration.isNotBlank()) {
                        Text(
                            text = currentItem.transliteration,
                            fontFamily = KidsLatin,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Medium,
                            color = BoliPurple
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = meanings.of(currentItem.concept, currentItem.english),
                        fontFamily = KidsLatin,
                        fontSize = 18.sp,
                        color = BoliTextSecondaryLight
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = BoliPurple)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            stringResource(R.string.ui_tap_to_hear),
                            fontFamily = KidsLatin,
                            fontSize = 16.sp,
                            color = BoliPurple
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            KiliHelperRow(
                helper = kili,
                onTap = {
                    score.help()
                    // Kili talks, so the microphone must not be listening at the same time
                    speechEngine?.stopListening()
                    isListening = false
                    speechStatusText = context.getString(R.string.ui_kili_helping)
                    kili.help("vocab:${currentItem.tamil}", KiliCoach.planForWord(currentItem.tamil))
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = speechStatusText.ifBlank { context.getString(R.string.ui_tap_mic_say, currentItem.tamil) },
                fontFamily = KidsLatin,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = BoliTextSecondaryLight,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                KidsButton(
                    label = stringResource(R.string.ui_previous),
                    onClick = {
                        if (activeItemIndex > 0) {
                            speechEngine?.stopListening()
                            activeItemIndex--
                            isPassed = false
                            speechStatusText = context.getString(R.string.ui_tap_mic_say, currentCategory.items[activeItemIndex].tamil)
                        }
                    },
                    enabled = activeItemIndex > 0,
                    container = Color.White,
                    lip = StageLip,
                    contentColor = BoliPurple,
                    fillWidth = true,
                    modifier = Modifier.weight(1f)
                )

                KidsIconButton(
                    icon = Icons.Default.Mic,
                    contentDescription = stringResource(R.string.ui_microphone),
                    onClick = {
                        val hasPermission = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED

                        if (isListening) {
                            speechEngine?.stopListening()
                        } else if (hasPermission) {
                            score.start()
                            speechEngine?.startListening()
                        } else {
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    container = when {
                        isPassed -> BoliSuccessInk
                        isListening -> BoliError
                        else -> BoliPurple
                    },
                    lip = when {
                        isPassed -> SuccessInkLip
                        isListening -> BoliDangerDark
                        else -> BoliPurpleLip
                    },
                    iconTint = Color.White
                )

                KidsButton(
                    label = stringResource(if (activeItemIndex < currentCategory.items.size - 1) R.string.ui_next else R.string.ui_finish),
                    onClick = {
                        if (activeItemIndex < currentCategory.items.size - 1) {
                            speechEngine?.stopListening()
                            activeItemIndex++
                            isPassed = false
                            speechStatusText = context.getString(R.string.ui_tap_mic_say, currentCategory.items[activeItemIndex].tamil)
                        } else {
                            val stats = score.stats()
                            missedWords = wordsLeft(currentCategory)
                            result = stats
                            // Paging through without speaking must not improve the score
                            if (saidThisRun.size == currentCategory.items.size) {
                                onActivityCompleted(currentCategory.id, categoryStars(currentCategory))
                            }
                        }
                    },
                    fillWidth = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            KidsButton(
                label = learningLine(MenuLabel.SAID_IT),
                subtitle = stringResource(R.string.ui_said_it),
                onClick = {
                    isPassed = true
                    score.help()
                    wordSpoken(currentCategory, currentItem, heardByMicrophone = false)
                    speechStatusText = context.getString(R.string.ui_marked_correct)
                    audioEngine.speakText(currentItem.tamil)
                },
                container = Color.White,
                lip = StageLip,
                contentColor = BoliPurple,
                fillWidth = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun CategoryCard(
    category: VocabularyCategory,
    progress: ItemProgress,
    onClick: () -> Unit
) {
    KidsStage(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = category.iconEmoji, fontSize = 40.sp)
            Spacer(modifier = Modifier.height(12.dp))
            LearningDirection {
                Text(
                    text = category.titleTamil,
                    fontFamily = KidsTamil,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = BoliPurpleDark,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.ui_word_count, category.items.size),
                fontFamily = KidsLatin,
                fontSize = 14.sp,
                color = BoliTextSecondaryLight
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KidsStarRow(progress.stars)
                if (progress.done) KidsDoneTick()
            }
        }
    }
}

/** The category's name in the interface language. */
@Composable
private fun categoryTitle(category: VocabularyCategory): String {
    val title = when (category.id) {
        "numbers" -> R.string.ui_cat_numbers
        "days" -> R.string.ui_cat_days
        "months" -> R.string.ui_cat_months
        "body_parts" -> R.string.ui_cat_body
        "family" -> R.string.ui_cat_family
        "animals" -> R.string.ui_cat_animals
        "colors" -> R.string.ui_cat_colors
        "flowers" -> R.string.ui_cat_flowers
        "greetings" -> R.string.ui_cat_greetings
        "phrases" -> R.string.ui_cat_phrases
        "food" -> R.string.ui_cat_food
        "fruits_vegetables" -> R.string.ui_cat_fruits_vegetables
        "home" -> R.string.ui_cat_home
        "school" -> R.string.ui_cat_school
        "nature" -> R.string.ui_cat_nature
        "vehicles" -> R.string.ui_cat_vehicles
        "actions" -> R.string.ui_cat_actions
        "describing" -> R.string.ui_cat_describing
        "opposites" -> R.string.ui_cat_opposites
        VocabularyCategoryIds.COMMON -> R.string.ui_cat_pack
        else -> return category.titleEnglish
    }
    return stringResource(title)
}
