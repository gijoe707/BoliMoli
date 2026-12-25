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
import com.openpaperlabs.bolimoli.core.speech.OfflineWordChecker
import com.openpaperlabs.bolimoli.core.speech.OnDeviceSpeech
import com.openpaperlabs.bolimoli.core.speech.SpeechModel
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
            VocabularyItem("பத்து", "Ten", "paththu", "🔟"),
            VocabularyItem("பதினொன்று", "Eleven", "pathinonru", "🔢", concept = "eleven", grade = 2),
            VocabularyItem("பன்னிரண்டு", "Twelve", "pannirandu", "🔢", concept = "twelve", grade = 2),
            VocabularyItem("இருபது", "Twenty", "irupathu", "🔢", concept = "twenty", grade = 2),
            VocabularyItem("ஐம்பது", "Fifty", "aimbathu", "🔢", concept = "fifty", grade = 2),
            VocabularyItem("நூறு", "Hundred", "nooru", "🔢", concept = "hundred", grade = 2),
            VocabularyItem("ஆயிரம்", "Thousand", "aayiram", "🔢", concept = "thousand", grade = 3),
            VocabularyItem("பாதி", "Half", "paathi", "🔢", concept = "half", grade = 3),
            VocabularyItem("முதல்", "First", "muthal", "🔢", concept = "first", grade = 3)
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
            VocabularyItem("சனி", "Saturday", "sani", "🪐"),
            VocabularyItem("இன்று", "Today", "inru", "📅", concept = "today", grade = 2),
            VocabularyItem("நாளை", "Tomorrow", "naalai", "📅", concept = "tomorrow", grade = 2),
            VocabularyItem("நேற்று", "Yesterday", "netru", "📅", concept = "yesterday", grade = 2),
            VocabularyItem("வாரம்", "Week", "vaaram", "📅", concept = "week", grade = 3),
            VocabularyItem("மாதம்", "Month", "maatham", "📅", concept = "month", grade = 3),
            VocabularyItem("ஆண்டு", "Year", "aandu", "📅", concept = "year", grade = 3)
        )
    ),
    VocabularyCategory(
        id = "months",
        titleTamil = "தமிழ் மாதங்கள்",
        titleEnglish = "Tamil Months",
        iconEmoji = "🗓️",
        description = "The 12 traditional Tamil months",
        items = listOf(
            VocabularyItem("சித்திரை", "Chithirai (Apr-May)", "chithirai", "🌸", grade = 3),
            VocabularyItem("வைகாசி", "Vaigasi (May-Jun)", "vaigasi", "☀️", grade = 3),
            VocabularyItem("ஆனி", "Aani (Jun-Jul)", "aani", "🍃", grade = 3),
            VocabularyItem("ஆடி", "Aadi (Jul-Aug)", "aadi", "🌧️", grade = 3),
            VocabularyItem("ஆவணி", "Avani (Aug-Sep)", "avani", "🌾", grade = 3),
            VocabularyItem("புரட்டாசி", "Purattasi (Sep-Oct)", "purattasi", "🍂", grade = 3),
            VocabularyItem("ஐப்பசி", "Aippasi (Oct-Nov)", "aippasi", "⛅", grade = 3),
            VocabularyItem("கார்த்திகை", "Karthigai (Nov-Dec)", "karthigai", "🪔", grade = 3),
            VocabularyItem("மார்கழி", "Margazhi (Dec-Jan)", "margazhi", "❄️", grade = 3),
            VocabularyItem("தை", "Thai (Jan-Feb)", "thai", "🌾", grade = 3),
            VocabularyItem("மாசி", "Masi (Feb-Mar)", "masi", "🌼", grade = 3),
            VocabularyItem("பங்குனி", "Panguni (Mar-Apr)", "panguni", "🌺", grade = 3)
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
            VocabularyItem("கால்", "Leg", "kal", "🦵"),
            VocabularyItem("பல்", "Tooth", "pal", "👤", concept = "tooth"),
            VocabularyItem("முடி", "Hair", "mudi", "👤", concept = "hair"),
            VocabularyItem("நாக்கு", "Tongue", "naakku", "👤", concept = "tongue", grade = 2),
            VocabularyItem("விரல்", "Finger", "viral", "👤", concept = "finger", grade = 2),
            VocabularyItem("வயிறு", "Stomach", "vayiru", "👤", concept = "stomach", grade = 2),
            VocabularyItem("கழுத்து", "Neck", "kazhuththu", "👤", concept = "neck", grade = 2),
            VocabularyItem("முகம்", "Face", "mugam", "👤", concept = "face", grade = 2),
            VocabularyItem("தோள்", "Shoulder", "thol", "👤", concept = "shoulder", grade = 3),
            VocabularyItem("முழங்கால்", "Knee", "muzhangaal", "👤", concept = "knee", grade = 3),
            VocabularyItem("இதயம்", "Heart", "ithayam", "👤", concept = "heart", grade = 3),
            VocabularyItem("தோல்", "Skin", "thol", "👤", concept = "skin", grade = 3)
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
            VocabularyItem("தங்கை", "Younger Sister", "thangai", "👧"),
            VocabularyItem("குழந்தை", "Child", "kuzhanthai", "👨‍👩‍👧‍👦", concept = "child", grade = 2),
            VocabularyItem("சிறுவன்", "Boy", "siruvan", "👨‍👩‍👧‍👦", concept = "boy", grade = 2),
            VocabularyItem("சிறுமி", "Girl", "sirumi", "👨‍👩‍👧‍👦", concept = "girl", grade = 2),
            VocabularyItem("நண்பன்", "Friend", "nanban", "👨‍👩‍👧‍👦", concept = "friend", grade = 2),
            VocabularyItem("மாமா", "Uncle", "maamaa", "👨‍👩‍👧‍👦", concept = "uncle", grade = 3),
            VocabularyItem("அத்தை", "Aunt", "aththai", "👨‍👩‍👧‍👦", concept = "aunt", grade = 3),
            VocabularyItem("அண்டை வீட்டார்", "Neighbour", "andai veettaar", "👨‍👩‍👧‍👦", concept = "neighbour", grade = 3)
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
            VocabularyItem("மயில்", "Peacock", "mayil", "🦚"),
            VocabularyItem("பசு", "Cow", "pasu", "🐅", concept = "cow"),
            VocabularyItem("ஆடு", "Goat", "aadu", "🐅", concept = "goat"),
            VocabularyItem("மீன்", "Fish", "meen", "🐅", concept = "fish"),
            VocabularyItem("குரங்கு", "Monkey", "kurangu", "🐅", concept = "monkey"),
            VocabularyItem("குதிரை", "Horse", "kuthirai", "🐅", concept = "horse", grade = 2),
            VocabularyItem("மான்", "Deer", "maan", "🐅", concept = "deer", grade = 2),
            VocabularyItem("கரடி", "Bear", "karadi", "🐅", concept = "bear", grade = 2),
            VocabularyItem("நரி", "Fox", "nari", "🐅", concept = "fox", grade = 2),
            VocabularyItem("முயல்", "Rabbit", "muyal", "🐅", concept = "rabbit", grade = 2),
            VocabularyItem("பாம்பு", "Snake", "paambu", "🐅", concept = "snake", grade = 2),
            VocabularyItem("தவளை", "Frog", "thavalai", "🐅", concept = "frog", grade = 2),
            VocabularyItem("பறவை", "Bird", "paravai", "🐅", concept = "bird", grade = 2),
            VocabularyItem("வண்ணத்துப்பூச்சி", "Butterfly", "vannaththuppoochchi", "🐅", concept = "butterfly", grade = 2),
            VocabularyItem("எறும்பு", "Ant", "erumbu", "🐅", concept = "ant", grade = 2),
            VocabularyItem("ஒட்டகம்", "Camel", "ottagam", "🐅", concept = "camel", grade = 3),
            VocabularyItem("ஆந்தை", "Owl", "aanthai", "🐅", concept = "owl", grade = 3),
            VocabularyItem("அணில்", "Squirrel", "anil", "🐅", concept = "squirrel", grade = 3),
            VocabularyItem("தேனீ", "Bee", "theni", "🐅", concept = "bee", grade = 3),
            VocabularyItem("முதலை", "Crocodile", "muthalai", "🐅", concept = "crocodile", grade = 3),
            VocabularyItem("புறா", "Pigeon", "puraa", "🐅", concept = "pigeon", grade = 3),
            VocabularyItem("ஆமை", "Tortoise", "aamai", "🐅", concept = "tortoise", grade = 3),
            VocabularyItem("எலி", "Rat", "eli", "🐅", concept = "rat", grade = 3)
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
            VocabularyItem("வெள்ளை", "White", "vellai", "⚪"),
            VocabularyItem("இளஞ்சிவப்பு", "Pink", "ilanjivappu", "🎨", concept = "pink", grade = 2),
            VocabularyItem("ஆரஞ்சு நிறம்", "Orange (colour)", "aaranju niram", "🎨", concept = "orange_color", grade = 2)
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
            VocabularyItem("சாமந்தி", "Marigold", "samanthi", "🌻"),
            VocabularyItem("பூ", "Flower", "poo", "🌺", concept = "flower", grade = 2)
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
            VocabularyItem("மீண்டும் சந்திப்போம்", "See you again", "meendum sandhippom", "✨"),
            VocabularyItem("காலை வணக்கம்", "Good morning", "kaalai vanakkam", "🤝", concept = "good_morning", grade = 2),
            VocabularyItem("நல்வரவு", "Welcome", "nalvaravu", "🤝", concept = "welcome", grade = 3)
        )
    ),
    VocabularyCategory(
        id = "phrases",
        titleTamil = "சொலவடைகள் & பழமொழிகள்",
        titleEnglish = "Wise Sayings & Proverbs",
        iconEmoji = "💡",
        description = "Traditional Tamil wisdom and proverbs",
        items = listOf(
            VocabularyItem("முயற்சி திருவினையாக்கும்", "Perseverance brings success", "muyarchi thiruvinaiyakkum", "🎯", grade = 3),
            VocabularyItem("அளவுக்கு மிஞ்சினால் அமிர்தமும் நஞ்சு", "Too much of anything is bad", "alavukku minjinal amirthamum nanju", "⚖️", grade = 3),
            VocabularyItem("அகத்தி தின்னா பகடு அறியும்", "Experience teaches hard lessons", "agathi thinna pagadu ariyum", "📖", grade = 3)
        )
    ),
    VocabularyCategory(
        id = "food",
        titleTamil = "உணவு",
        titleEnglish = "Food",
        iconEmoji = "🍚",
        description = "",
        items = listOf(
            VocabularyItem("தண்ணீர்", "Water", "thanneer", "🍚", concept = "water"),
            VocabularyItem("பால்", "Milk", "paal", "🍚", concept = "milk"),
            VocabularyItem("சோறு", "Rice", "sooru", "🍚", concept = "rice"),
            VocabularyItem("ரொட்டி", "Bread", "rotti", "🍚", concept = "bread"),
            VocabularyItem("உப்பு", "Salt", "uppu", "🍚", concept = "salt", grade = 2),
            VocabularyItem("சர்க்கரை", "Sugar", "sarkkarai", "🍚", concept = "sugar", grade = 2),
            VocabularyItem("தயிர்", "Curd", "thayir", "🍚", concept = "curd", grade = 2),
            VocabularyItem("நெய்", "Ghee", "nei", "🍚", concept = "ghee", grade = 2),
            VocabularyItem("எண்ணெய்", "Oil", "ennei", "🍚", concept = "oil", grade = 2),
            VocabularyItem("உணவு", "Food", "unavu", "🍚", concept = "food", grade = 2),
            VocabularyItem("இனிப்பு", "Sweet", "inippu", "🍚", concept = "sweet", grade = 2),
            VocabularyItem("முட்டை", "Egg", "muttai", "🍚", concept = "egg", grade = 2),
            VocabularyItem("மாவு", "Flour", "maavu", "🍚", concept = "flour", grade = 3),
            VocabularyItem("பருப்பு", "Lentils", "paruppu", "🍚", concept = "lentils", grade = 3),
            VocabularyItem("வெண்ணெய்", "Butter", "vennei", "🍚", concept = "butter", grade = 3),
            VocabularyItem("தேன்", "Honey", "then", "🍚", concept = "honey", grade = 3),
            VocabularyItem("மசாலா", "Spice", "masaalaa", "🍚", concept = "spice", grade = 3)
        )
    ),
    VocabularyCategory(
        id = "fruits_vegetables",
        titleTamil = "பழங்களும் காய்கறிகளும்",
        titleEnglish = "Fruits and vegetables",
        iconEmoji = "🥭",
        description = "",
        items = listOf(
            VocabularyItem("மாம்பழம்", "Mango", "maambazham", "🥭", concept = "mango"),
            VocabularyItem("வாழைப்பழம்", "Banana", "vaazhaippazham", "🥭", concept = "banana"),
            VocabularyItem("பழம்", "Fruit", "pazham", "🥭", concept = "fruit"),
            VocabularyItem("ஆப்பிள்", "Apple", "aappil", "🥭", concept = "apple", grade = 2),
            VocabularyItem("வெங்காயம்", "Onion", "vengaayam", "🥭", concept = "onion", grade = 2),
            VocabularyItem("உருளைக்கிழங்கு", "Potato", "urulaikkizhangu", "🥭", concept = "potato", grade = 2),
            VocabularyItem("தக்காளி", "Tomato", "thakkaali", "🥭", concept = "tomato", grade = 2),
            VocabularyItem("திராட்சை", "Grapes", "thiraatchai", "🥭", concept = "grapes", grade = 2),
            VocabularyItem("எலுமிச்சை", "Lemon", "elumichchai", "🥭", concept = "lemon", grade = 2),
            VocabularyItem("கொய்யா", "Guava", "koyyaa", "🥭", concept = "guava", grade = 3),
            VocabularyItem("தேங்காய்", "Coconut", "thengaai", "🥭", concept = "coconut", grade = 3),
            VocabularyItem("கேரட்", "Carrot", "keerat", "🥭", concept = "carrot", grade = 3),
            VocabularyItem("கத்தரிக்காய்", "Brinjal", "kaththarikkaai", "🥭", concept = "brinjal", grade = 3),
            VocabularyItem("பூசணிக்காய்", "Pumpkin", "poosanikkaai", "🥭", concept = "pumpkin", grade = 3),
            VocabularyItem("முள்ளங்கி", "Radish", "mullangi", "🥭", concept = "radish", grade = 3)
        )
    ),
    VocabularyCategory(
        id = "home",
        titleTamil = "வீட்டில்",
        titleEnglish = "At home",
        iconEmoji = "🏠",
        description = "",
        items = listOf(
            VocabularyItem("வீடு", "House", "veedu", "🏠", concept = "house"),
            VocabularyItem("கதவு", "Door", "kathavu", "🏠", concept = "door"),
            VocabularyItem("பானை", "Pot", "paanai", "🏠", concept = "pot"),
            VocabularyItem("கட்டில்", "Bed", "kattil", "🏠", concept = "bed"),
            VocabularyItem("சன்னல்", "Window", "sannal", "🏠", concept = "window", grade = 2),
            VocabularyItem("நாற்காலி", "Chair", "naarkaali", "🏠", concept = "chair", grade = 2),
            VocabularyItem("மேசை", "Table", "mesai", "🏠", concept = "table", grade = 2),
            VocabularyItem("விளக்கு", "Lamp", "vilakku", "🏠", concept = "lamp", grade = 2),
            VocabularyItem("தட்டு", "Plate", "thattu", "🏠", concept = "plate", grade = 2),
            VocabularyItem("கரண்டி", "Spoon", "karandi", "🏠", concept = "spoon", grade = 2),
            VocabularyItem("சாவி", "Key", "saavi", "🏠", concept = "key", grade = 2),
            VocabularyItem("கண்ணாடி", "Mirror", "kannaadi", "🏠", concept = "mirror", grade = 2),
            VocabularyItem("துடைப்பம்", "Broom", "thudaippam", "🏠", concept = "broom", grade = 2),
            VocabularyItem("கடிகாரம்", "Clock", "kadigaaram", "🏠", concept = "clock", grade = 2),
            VocabularyItem("கூரை", "Roof", "koorai", "🏠", concept = "roof", grade = 3),
            VocabularyItem("சுவர்", "Wall", "suvar", "🏠", concept = "wall", grade = 3),
            VocabularyItem("படிக்கட்டு", "Stairs", "padikkattu", "🏠", concept = "stairs", grade = 3),
            VocabularyItem("வாளி", "Bucket", "vaali", "🏠", concept = "bucket", grade = 3),
            VocabularyItem("சவர்க்காரம்", "Soap", "savarkkaaram", "🏠", concept = "soap", grade = 3),
            VocabularyItem("சீப்பு", "Comb", "seeppu", "🏠", concept = "comb", grade = 3),
            VocabularyItem("ஊசி", "Needle", "oosi", "🏠", concept = "needle", grade = 3)
        )
    ),
    VocabularyCategory(
        id = "school",
        titleTamil = "பள்ளியில்",
        titleEnglish = "At school",
        iconEmoji = "🏫",
        description = "",
        items = listOf(
            VocabularyItem("புத்தகம்", "Book", "puththagam", "🏫", concept = "book"),
            VocabularyItem("பேனா", "Pen", "penaa", "🏫", concept = "pen"),
            VocabularyItem("பள்ளி", "School", "palli", "🏫", concept = "school"),
            VocabularyItem("ஆசிரியர்", "Teacher", "aasiriyar", "🏫", concept = "teacher", grade = 2),
            VocabularyItem("காகிதம்", "Paper", "kaakitham", "🏫", concept = "paper", grade = 2),
            VocabularyItem("பை", "Bag", "pai", "🏫", concept = "bag", grade = 2),
            VocabularyItem("பாடம்", "Lesson", "paadam", "🏫", concept = "lesson", grade = 2),
            VocabularyItem("கதை", "Story", "kathai", "🏫", concept = "story", grade = 2),
            VocabularyItem("படம்", "Picture", "padam", "🏫", concept = "picture", grade = 2),
            VocabularyItem("எழுதுகோல்", "Pencil", "ezhuthukol", "🏫", concept = "pencil", grade = 3),
            VocabularyItem("நூலகம்", "Library", "noolagam", "🏫", concept = "library", grade = 3),
            VocabularyItem("கேள்வி", "Question", "kelvi", "🏫", concept = "question", grade = 3),
            VocabularyItem("பதில்", "Answer", "pathil", "🏫", concept = "answer", grade = 3),
            VocabularyItem("மாணவர்", "Student", "maanavar", "🏫", concept = "student", grade = 3),
            VocabularyItem("விளையாட்டுத் திடல்", "Playground", "vilaiyaattuth thidal", "🏫", concept = "playground", grade = 3)
        )
    ),
    VocabularyCategory(
        id = "nature",
        titleTamil = "இயற்கை",
        titleEnglish = "Nature",
        iconEmoji = "🌳",
        description = "",
        items = listOf(
            VocabularyItem("சூரியன்", "Sun", "sooriyan", "🌳", concept = "sun"),
            VocabularyItem("நிலா", "Moon", "nilaa", "🌳", concept = "moon"),
            VocabularyItem("மரம்", "Tree", "maram", "🌳", concept = "tree"),
            VocabularyItem("ஆறு", "River", "aaru", "🌳", concept = "river"),
            VocabularyItem("இலை", "Leaf", "ilai", "🌳", concept = "leaf"),
            VocabularyItem("மழை", "Rain", "mazhai", "🌳", concept = "rain"),
            VocabularyItem("நட்சத்திரம்", "Star", "natchaththiram", "🌳", concept = "star", grade = 2),
            VocabularyItem("வானம்", "Sky", "vaanam", "🌳", concept = "sky", grade = 2),
            VocabularyItem("மேகம்", "Cloud", "megam", "🌳", concept = "cloud", grade = 2),
            VocabularyItem("குன்று", "Hill", "kunru", "🌳", concept = "hill", grade = 2),
            VocabularyItem("குளம்", "Pond", "kulam", "🌳", concept = "pond", grade = 2),
            VocabularyItem("புல்", "Grass", "pul", "🌳", concept = "grass", grade = 2),
            VocabularyItem("கல்", "Stone", "kal", "🌳", concept = "stone", grade = 2),
            VocabularyItem("மண்", "Soil", "man", "🌳", concept = "soil", grade = 2),
            VocabularyItem("கடல்", "Sea", "kadal", "🌳", concept = "sea", grade = 3),
            VocabularyItem("காடு", "Forest", "kaadu", "🌳", concept = "forest", grade = 3),
            VocabularyItem("காற்று", "Wind", "kaatru", "🌳", concept = "wind", grade = 3),
            VocabularyItem("நெருப்பு", "Fire", "neruppu", "🌳", concept = "fire", grade = 3),
            VocabularyItem("பூமி", "Earth", "boomi", "🌳", concept = "earth", grade = 3),
            VocabularyItem("வயல்", "Field", "vayal", "🌳", concept = "field", grade = 3),
            VocabularyItem("மணல்", "Sand", "manal", "🌳", concept = "sand", grade = 3),
            VocabularyItem("வானவில்", "Rainbow", "vaanavil", "🌳", concept = "rainbow", grade = 3),
            VocabularyItem("வேர்", "Root", "ver", "🌳", concept = "root", grade = 3),
            VocabularyItem("விதை", "Seed", "vithai", "🌳", concept = "seed", grade = 3)
        )
    ),
    VocabularyCategory(
        id = "vehicles",
        titleTamil = "வாகனங்கள்",
        titleEnglish = "Vehicles",
        iconEmoji = "🚌",
        description = "",
        items = listOf(
            VocabularyItem("மகிழுந்து", "Car", "magizhunthu", "🚌", concept = "car"),
            VocabularyItem("பேருந்து", "Bus", "perunthu", "🚌", concept = "bus"),
            VocabularyItem("தொடர்வண்டி", "Train", "thodarvandi", "🚌", concept = "train", grade = 2),
            VocabularyItem("படகு", "Boat", "padagu", "🚌", concept = "boat", grade = 2),
            VocabularyItem("மிதிவண்டி", "Bicycle", "mithivandi", "🚌", concept = "bicycle", grade = 2),
            VocabularyItem("விமானம்", "Aeroplane", "vimaanam", "🚌", concept = "aeroplane", grade = 3),
            VocabularyItem("மாட்டு வண்டி", "Cart", "maattu vandi", "🚌", concept = "cart", grade = 3),
            VocabularyItem("கப்பல்", "Ship", "kappal", "🚌", concept = "ship", grade = 3)
        )
    ),
    VocabularyCategory(
        id = "actions",
        titleTamil = "செயல் சொற்கள்",
        titleEnglish = "Actions",
        iconEmoji = "🏃",
        description = "",
        items = listOf(
            VocabularyItem("வா", "Come", "vaa", "🏃", concept = "come"),
            VocabularyItem("போ", "Go", "poo", "🏃", concept = "go"),
            VocabularyItem("சாப்பிடு", "Eat", "saappidu", "🏃", concept = "eat"),
            VocabularyItem("குடி", "Drink", "kudi", "🏃", concept = "drink"),
            VocabularyItem("உட்கார்", "Sit", "utkaar", "🏃", concept = "sit", grade = 2),
            VocabularyItem("நில்", "Stand", "nil", "🏃", concept = "stand", grade = 2),
            VocabularyItem("ஓடு", "Run", "oodu", "🏃", concept = "run", grade = 2),
            VocabularyItem("படி", "Read", "padi", "🏃", concept = "read", grade = 2),
            VocabularyItem("எழுது", "Write", "ezhuthu", "🏃", concept = "write", grade = 2),
            VocabularyItem("தூங்கு", "Sleep", "thoongu", "🏃", concept = "sleep", grade = 2),
            VocabularyItem("பார்", "See", "paar", "🏃", concept = "see", grade = 2),
            VocabularyItem("விளையாடு", "Play", "vilaiyaadu", "🏃", concept = "play", grade = 2),
            VocabularyItem("சிரி", "Laugh", "siri", "🏃", concept = "laugh", grade = 3),
            VocabularyItem("அழு", "Cry", "azhu", "🏃", concept = "cry", grade = 3),
            VocabularyItem("குதி", "Jump", "kuthi", "🏃", concept = "jump", grade = 3),
            VocabularyItem("பாடு", "Sing", "paadu", "🏃", concept = "sing", grade = 3),
            VocabularyItem("ஆடு", "Dance", "aadu", "🏃", concept = "dance", grade = 3),
            VocabularyItem("கேள்", "Listen", "kel", "🏃", concept = "listen", grade = 3),
            VocabularyItem("கொடு", "Give", "kodu", "🏃", concept = "give", grade = 3),
            VocabularyItem("எடு", "Take", "edu", "🏃", concept = "take", grade = 3),
            VocabularyItem("பேசு", "Speak", "pesu", "🏃", concept = "speak", grade = 3),
            VocabularyItem("நீந்து", "Swim", "neenthu", "🏃", concept = "swim", grade = 3)
        )
    ),
    VocabularyCategory(
        id = "describing",
        titleTamil = "பண்புச் சொற்கள்",
        titleEnglish = "Describing words",
        iconEmoji = "✨",
        description = "",
        items = listOf(
            VocabularyItem("பெரிய", "Big", "periya", "✨", concept = "big"),
            VocabularyItem("சிறிய", "Small", "siriya", "✨", concept = "small"),
            VocabularyItem("சூடு", "Hot", "soodu", "✨", concept = "hot", grade = 2),
            VocabularyItem("குளிர்", "Cold", "kulir", "✨", concept = "cold", grade = 2),
            VocabularyItem("புதிய", "New", "puthiya", "✨", concept = "new", grade = 2),
            VocabularyItem("பழைய", "Old", "pazhaiya", "✨", concept = "old", grade = 2),
            VocabularyItem("நல்ல", "Good", "nalla", "✨", concept = "good", grade = 2),
            VocabularyItem("சுத்தம்", "Clean", "suththam", "✨", concept = "clean", grade = 3),
            VocabularyItem("அழகு", "Beautiful", "azhagu", "✨", concept = "beautiful", grade = 3),
            VocabularyItem("வேகம்", "Fast", "vegam", "✨", concept = "fast", grade = 3),
            VocabularyItem("மெதுவாக", "Slow", "methuvaaga", "✨", concept = "slow", grade = 3),
            VocabularyItem("கனமான", "Heavy", "ganamaana", "✨", concept = "heavy", grade = 3)
        )
    ),
    VocabularyCategory(
        id = "opposites",
        titleTamil = "எதிர்ச்சொற்கள்",
        titleEnglish = "Opposites",
        iconEmoji = "↔️",
        description = "",
        items = listOf(
            VocabularyItem("பகல்", "Day", "pagal", "↔️", concept = "day", grade = 2),
            VocabularyItem("இரவு", "Night", "iravu", "↔️", concept = "night", grade = 2),
            VocabularyItem("மேலே", "Up", "mele", "↔️", concept = "up", grade = 3),
            VocabularyItem("கீழே", "Down", "keezhe", "↔️", concept = "down", grade = 3),
            VocabularyItem("உள்ளே", "Inside", "ulle", "↔️", concept = "inside", grade = 3),
            VocabularyItem("வெளியே", "Outside", "veliye", "↔️", concept = "outside", grade = 3),
            VocabularyItem("அருகில்", "Near", "arugil", "↔️", concept = "near", grade = 3),
            VocabularyItem("தொலைவில்", "Far", "tholaivil", "↔️", concept = "far", grade = 3)
        )
    )
)

/** What the word card needs from whatever listens: a recognizer, or the offline check. */
private class WordListener(
    val startListening: () -> Unit,
    val stopListening: () -> Unit,
    val destroy: () -> Unit,
    val warmUp: () -> Unit = {}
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

    // A language without offline speech is checked against the phone voice instead of by a recognizer
    LaunchedEffect(speechLocale) { OnDeviceSpeech.check(context, speechLocale) }
    val offlineCheck = OnDeviceSpeech.model(speechLocale) == SpeechModel.Unsupported

    val speechEngine = remember(currentItem, offlineCheck) {
        if (currentItem == null) null else {
            val onState: (SpeechState) -> Unit = { speechState ->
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
                            // The offline check hears no words, so it has nothing to quote
                            speechStatusText = if (offlineCheck) context.getString(R.string.ui_speech_none)
                                else context.getString(R.string.ui_heard_retry, speechState.topMatch)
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
            if (offlineCheck) {
                val words = categories.flatMap { category -> category.items.map { it.tamil } }
                val checker = OfflineWordChecker(
                    context, audioEngine, speechLocale, currentItem.tamil, words,
                    onPreparing = { speechStatusText = context.getString(R.string.ui_getting_ready) },
                    onState = onState
                )
                WordListener(checker::startListening, checker::stopListening, checker::destroy, checker::warmUp)
            } else {
                val recognizer = SpeechRecognizerEngine(context = context, localeTag = speechLocale, onStateChanged = onState)
                WordListener(recognizer::startListening, recognizer::stopListening, recognizer::destroy)
            }
        }
    }

    LaunchedEffect(speechEngine) { speechEngine?.warmUp?.invoke() }

    DisposableEffect(speechEngine) {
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
