package com.openpaperlabs.bolimoli.feature.readaloud

import com.openpaperlabs.bolimoli.ui.nav.LearningDirection
import com.openpaperlabs.bolimoli.ui.nav.needsInterfaceLine
import com.openpaperlabs.bolimoli.R
import androidx.compose.ui.res.stringResource
import com.openpaperlabs.bolimoli.ui.theme.BoliChipIdle
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleDark
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.nav.NestedBackHandler
import com.openpaperlabs.bolimoli.ui.theme.KidsStage
import com.openpaperlabs.bolimoli.ui.theme.KidsDoneTick
import com.openpaperlabs.bolimoli.ui.theme.KidsStarRow
import com.openpaperlabs.bolimoli.core.progress.ActivityKeys
import com.openpaperlabs.bolimoli.core.progress.ItemProgress
import com.openpaperlabs.bolimoli.core.progress.PathProgress
import com.openpaperlabs.bolimoli.core.progress.ProgressState
import com.openpaperlabs.bolimoli.ui.theme.kidsSky
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.ui.theme.BoliText

/** A story whose sentences are written one after another, ending with a full stop. */
private fun tamilStory(id: String, title: String, english: String, grade: Int, icon: String, text: String) =
    ReadAloudStory(
        id = id,
        titleTamil = title,
        titleEnglish = english,
        gradeLevel = "Grade $grade",
        iconEmoji = icon,
        description = "",
        sentences = text.removeSuffix(".").split(". ").mapIndexed { index, sentence ->
            ReadAloudSentence("$id:sentence:$index", sentence, sentence.split(" "), "")
        }
    )

val STORIES_LIBRARY = listOf(
    ReadAloudStory(
        id = "story_crow_pitcher",
        titleTamil = "காகமும் தண்ணீரும்",
        titleEnglish = "The Thirsty Crow",
        gradeLevel = "Grade 1",
        iconEmoji = "🐦",
        description = "A clever crow uses pebbles to raise the water level in a pot.",
        sentences = listOf(
            ReadAloudSentence("s1_1", "ஒரு தாகமுள்ள காகம் தண்ணீரைத் தேடியது", listOf("ஒரு", "தாகமுள்ள", "காகம்", "தண்ணீரைத்", "தேடியது"), "A thirsty crow searched for water"),
            ReadAloudSentence("s1_2", "அது ஒரு பானையில் கொஞ்சம் தண்ணீரைக் கண்டது", listOf("அது", "ஒரு", "பானையில்", "கொஞ்சம்", "தண்ணீரைக்", "கண்டது"), "It found a little water in a pot"),
            ReadAloudSentence("s1_3", "தண்ணீரை எட்ட சிறிய கற்களைப் போட்டது", listOf("தண்ணீரை", "எட்ட", "சிறிய", "கற்களைப்", "போட்டது"), "It dropped small pebbles to reach the water"),
            ReadAloudSentence("s1_4", "தண்ணீர் மேலே வந்தது காகம் மகிழ்ந்து குடித்தது", listOf("தண்ணீர்", "மேலே", "வந்தது", "காகம்", "மகிழ்ந்து", "குடித்தது"), "Water rose up and the crow drank happily"),
            ReadAloudSentence("s1_5", "உழைப்பும் புத்திசாலித்தனமும் எப்போதும் வெற்றி தரும்", listOf("உழைப்பும்", "புத்திசாலித்தனமும்", "எப்போதும்", "வெற்றி", "தரும்"), "Hard work and intelligence always bring success")
        )
    ),
    ReadAloudStory(
        id = "story_hare_tortoise",
        titleTamil = "முயலும் ஆமையும்",
        titleEnglish = "The Hare and the Tortoise",
        gradeLevel = "Grade 1",
        iconEmoji = "🐢",
        description = "A slow and steady tortoise wins the race against a speedy hare.",
        sentences = listOf(
            ReadAloudSentence("s2_1", "ஒரு காட்டில் முயலும் ஆமையும் வாழ்ந்தன", listOf("ஒரு", "காட்டில்", "முயலும்", "ஆமையும்", "வாழ்ந்தன"), "A hare and a tortoise lived in a forest"),
            ReadAloudSentence("s2_2", "இரண்டும் சேர்ந்து ஓட்டப்பந்தயம் வைத்தன", listOf("இரண்டும்", "சேர்ந்து", "ஓட்டப்பந்தயம்", "வைத்தன"), "Both held a running race together"),
            ReadAloudSentence("s2_3", "முயல் வேகமாக ஓடி வழியில் தூங்கியது", listOf("முயல்", "வேகமாக", "ஓடி", "வழியில்", "தூங்கியது"), "The hare ran fast and slept on the way"),
            ReadAloudSentence("s2_4", "ஆமை மெதுவாக நடந்து வெற்றி பெற்றது", listOf("ஆமை", "மெதுவாக", "நடந்து", "வெற்றி", "பெற்றது"), "The tortoise walked slowly and won"),
            ReadAloudSentence("s2_5", "பொறுமையும் விடாமுயற்சியும் வெற்றியைத் தரும்", listOf("பொறுமையும்", "விடாமுயற்சியும்", "வெற்றியைத்", "தரும்"), "Patience and perseverance bring victory")
        )
    ),
    ReadAloudStory(
        id = "story_lion_mouse",
        titleTamil = "சிங்கமும் சுண்டெலியும்",
        titleEnglish = "The Lion and the Mouse",
        gradeLevel = "Grade 2",
        iconEmoji = "🦁",
        description = "A tiny mouse helps a mighty lion escape from a hunter's net.",
        sentences = listOf(
            ReadAloudSentence("s3_1", "ஒரு பெரிய சிங்கம் அடர்ந்த காட்டில் தூங்கியது", listOf("ஒரு", "பெரிய", "சிங்கம்", "அடர்ந்த", "காட்டில்", "தூங்கியது"), "A big lion slept in a dense forest"),
            ReadAloudSentence("s3_2", "ஒரு சிறிய சுண்டெலி சிங்கத்தின் மேல் ஓடியது", listOf("ஒரு", "சிறிய", "சுண்டெலி", "சிங்கத்தின்", "மேல்", "ஓடியது"), "A small mouse ran over the lion"),
            ReadAloudSentence("s3_3", "சிங்கம் கோபத்துடன் எலியைப் பிடித்தது", listOf("சிங்கம்", "கோபத்துடன்", "எலியைப்", "பிடித்தது"), "The lion angrily caught the mouse"),
            ReadAloudSentence("s3_4", "எலி பயந்து மன்னிப்புக் கேட்டு தப்பியது", listOf("எலி", "பயந்து", "மன்னிப்புக்", "கேட்டு", "தப்பியது"), "The mouse begged for mercy and escaped"),
            ReadAloudSentence("s3_5", "சில நாட்கள் கழித்து சிங்கம் வலையில் சிக்கியது", listOf("சில", "நாட்கள்", "கழித்து", "சிங்கம்", "வலையில்", "சிக்கியது"), "Days later the lion got trapped in a net"),
            ReadAloudSentence("s3_6", "எலி தன் கூர்மையான பற்களால் வலையைக் கடித்தது", listOf("எலி", "தன்", "கூர்மையான", "பற்களால்", "வலையைக்", "கடித்தது"), "The mouse bit the net with sharp teeth"),
            ReadAloudSentence("s3_7", "சிங்கம் விடுதலையாகி எலிக்கு நன்றி கூறியது", listOf("சிங்கம்", "விடுதலையாகி", "எலிக்கு", "நன்றி", "கூறியது"), "The lion became free and thanked the mouse")
        )
    ),
    ReadAloudStory(
        id = "story_fox_grapes",
        titleTamil = "நரியும் திராட்சைப் பழமும்",
        titleEnglish = "The Fox and the Grapes",
        gradeLevel = "Grade 2",
        iconEmoji = "🦊",
        description = "A hungry fox learns that making excuses doesn't satisfy hunger.",
        sentences = listOf(
            ReadAloudSentence("s4_1", "ஒரு பசியுள்ள நரி அழகான தோட்டத்திற்கு வந்தது", listOf("ஒரு", "பசியுள்ள", "நரி", "அழகான", "தோட்டத்திற்கு", "வந்தது"), "A hungry fox came to a beautiful garden"),
            ReadAloudSentence("s4_2", "அங்கே கொடியில் சுவையான திராட்சைப் பழங்கள் தொங்கின", listOf("அங்கே", "கொடியில்", "சுவையான", "திராட்சைப்", "பழங்கள்", "தொங்கின"), "Delicious grapes were hanging on the vine there"),
            ReadAloudSentence("s4_3", "நரி பலமுறை உயரமாகக் குதித்துப் பார்த்தது", listOf("நரி", "பலமுறை", "உயரமாகக்", "குதித்துப்", "பார்த்தது"), "The fox jumped high many times"),
            ReadAloudSentence("s4_4", "பழங்களை எட்ட முடியாமல் நரி களைப்படைந்தது", listOf("பழங்களை", "எட்ட", "முடியாமல்", "நரி", "களைப்படைந்தது"), "Unable to reach the fruit the fox grew tired"),
            ReadAloudSentence("s4_5", "இந்த திராட்சைப் பழங்கள் புளிக்கும் என்று கூறிச் சென்றது", listOf("இந்த", "திராட்சைப்", "பழங்கள்", "புளிக்கும்", "என்று", "கூறிச்", "சென்றது"), "It left saying these grapes are sour")
        )
    ),
    ReadAloudStory(
        id = "story_clever_crow",
        titleTamil = "அறிவாளி காகமும் தந்திர நரியும்",
        titleEnglish = "The Clever Crow and Sly Fox",
        gradeLevel = "Grade 3",
        iconEmoji = "🧀",
        description = "A smart crow outsmarts a flattering fox attempting to steal its food.",
        sentences = listOf(
            ReadAloudSentence("s5_1", "ஒரு காகம் மரக்கிளையில் அமர்ந்து வடை தின்றது", listOf("ஒரு", "காகம்", "மரக்கிளையில்", "அமர்ந்து", "வடை", "தின்றது"), "A crow sat on a branch eating a vada"),
            ReadAloudSentence("s5_2", "ஒரு தந்திரமான நரி அந்த வடையைப் பறிக்க நினைத்தது", listOf("ஒரு", "தந்திரமான", "நரி", "அந்த", "வடையைப்", "பறிக்க", "நினைத்தது"), "A sly fox wanted to snatch that vada"),
            ReadAloudSentence("s5_3", "நரி காகத்தின் இனிமையான குரலைப் புகழ்ந்து பேசியது", listOf("நரி", "காகத்தின்", "இனிமையான", "குரலைப்", "புகழ்ந்து", "பேசியது"), "The fox praised the crow's sweet voice"),
            ReadAloudSentence("s5_4", "எனக்காக ஒரு பாட்டுப் பாடு என்று நரி கேட்டது", listOf("எனக்காக", "ஒரு", "பாட்டுப்", "பாடு", "என்று", "நரி", "கேட்டது"), "The fox asked it to sing a song"),
            ReadAloudSentence("s5_5", "காகம் வடையைக் காலடியில் கெட்டியாகப் பிடித்துக் கொண்டது", listOf("காகம்", "வடையைக்", "காலடியில்", "கெட்டியாகப்", "பிடித்துக்", "கொண்டது"), "The crow firmly held the vada under its foot"),
            ReadAloudSentence("s5_6", "காகம் தைரியமாக கா கா என்று சத்தமிட்டது", listOf("காகம்", "தைரியமாக", "கா", "கா", "என்று", "சத்தமிட்டது"), "The crow cawed bravely kraa kraa"),
            ReadAloudSentence("s5_7", "நரியின் தந்திரம் தோற்று ஏமாற்றத்துடன் ஓடியது", listOf("நரியின்", "தந்திரம்", "தோற்று", "ஏமாற்றத்துடன்", "ஓடியது"), "The fox's trick failed and it ran away disappointed")
        )
    ),
    tamilStory("story_my_cat", "என் பூனை", "My Cat", 1, "🐈",
        "எனக்கு ஒரு பூனை உண்டு. அது மிகவும் சிறியது. அது பால் குடிக்கும். அது பந்து விளையாடும். இரவில் நன்றாகத் தூங்கும்."),
    tamilStory("story_mango_tree", "மாமரம்", "The Mango Tree", 1, "🥭",
        "வீட்டின் அருகில் மரம். மரத்தில் நிறைய மாம்பழம். கிளி பழம் தின்னும். லதா கிளியைப் பார்த்தாள். கிளி பறந்து போனது."),
    tamilStory("story_rain", "மழை வந்தது", "The Rain Came", 1, "🌧️",
        "கருமேகம் வானில் வந்தது. சடசட என மழை. ஜான் குடை எடுத்தான். தவளை வெளியே குதித்தது. எல்லோரும் மகிழ்ச்சி அடைந்தனர்."),
    tamilStory("story_dosai", "பாட்டியின் தோசை", "Grandma's Dosa", 1, "🫓",
        "பாட்டி தோசை சுடுவாள். தோசை வட்டமாக இருக்கும். அதன் மேல் நெய். நான் தோசை தின்பேன். பாட்டி பார்த்துச் சிரிப்பாள்."),
    tamilStory("story_cycle", "மீனாவின் மிதிவண்டி", "Meena's Bicycle", 2, "🚲",
        "மீனாவுக்கு ஒரு புதிய மிதிவண்டி கிடைத்தது. அதன் நிறம் அழகான நீலமாக இருந்தது. முதல் நாள் அவள் இரண்டு முறை விழுந்தாள். அப்பா பின்னால் இருந்து வண்டியைப் பிடித்தார். அவள் தினமும் மாலையில் நன்றாகப் பழகினாள். ஒரு நாள் அவள் தனியாகவே ஓட்டினாள். இப்போது அவள் தம்பிக்கும் சொல்லித் தருகிறாள்."),
    tamilStory("story_market", "சந்தைக்குப் போனோம்", "A Trip to the Market", 2, "🧺",
        "சல்மா தன் அம்மாவுடன் சந்தைக்குப் போனாள். அங்கே சிவப்புத் தக்காளி நிறைய இருந்தது. அம்மா கொஞ்சம் உருளைக்கிழங்கும் வெங்காயமும் வாங்கினாள். சல்மா பையைத் தூக்க உதவி செய்தாள். அங்கே ஒரு தாத்தாவின் ஆப்பிள் கீழே விழுந்தது. சல்மா அவை எல்லாவற்றையும் எடுத்துக் கொடுத்தாள். தாத்தா அவளுக்கு ஒரு இனிய பழம் தந்தார்."),
    tamilStory("story_ant_dove", "எறும்பும் புறாவும்", "The Ant and the Dove", 2, "🐜",
        "ஒரு எறும்பு குளத்தில் தவறி விழுந்தது. மரத்தில் இருந்த புறா அதைப் பார்த்தது. புறா ஒரு இலையைப் பறித்துப் போட்டது. எறும்பு அந்த இலையில் ஏறிக் கொண்டது. பிறகு அது பத்திரமாகக் கரைக்கு வந்தது. ஒரு நாள் வேடன் அங்கே வந்தான். எறும்பு அவன் காலைக் கடித்துப் புறாவைக் காத்தது."),
    tamilStory("story_school_day", "பள்ளியில் ஒரு நாள்", "A Day at School", 2, "🏫",
        "அருண் காலையில் சீக்கிரம் எழுந்து கிளம்பினான். அவன் பையில் புத்தகமும் பேனாவும் வைத்தான். வகுப்பில் ஆசிரியர் ஒரு புதிய கதை சொன்னார். எல்லாக் குழந்தைகளும் அமைதியாகக் கதை கேட்டார்கள். பிறகு அவர்கள் ஒரு பெரிய படம் வரைந்தார்கள். அருண் ஒரு அழகான மயில் படம் வரைந்தான். ஆசிரியர் அதைப் பார்த்து அவனைப் பாராட்டினார்."),
    tamilStory("story_lost_key", "தொலைந்த சாவி", "The Lost Key", 2, "🔑",
        "ரவியின் அப்பா சாவியைத் தேடிக் கொண்டிருந்தார். அவர் மேசை மேலும் கீழும் பார்த்தார். ரவியும் அவன் தங்கையும் உதவி செய்தார்கள். அவர்கள் கட்டில் அடியில் நன்றாகத் தேடினார்கள். அங்கே ஒரு பழைய பொம்மை மட்டும் இருந்தது. கடைசியில் தங்கை பூந்தொட்டி அருகே சாவியைக் கண்டாள். அப்பா சிரித்து அவளுக்கு நன்றி சொன்னார்."),
    tamilStory("story_pot_plant", "பானையில் ஒரு செடி", "The Plant in the Pot", 3, "🪴",
        "அனிதா வீட்டு முற்றத்தில் ஒரு பழைய மண் பானை இருந்தது. அந்தப் பானை உடைந்ததால் அதில் யாரும் தண்ணீர் நிரப்பவில்லை. ஒரு நாள் அனிதா அந்தப் பழைய பானையில் கொஞ்சம் மண் போட்டாள். பிறகு அவள் அந்த மண்ணில் ஒரு சிறிய சாமந்தி விதையை நட்டாள். அவள் தினமும் பள்ளிக்குப் போகும் முன் அதற்குத் தண்ணீர் ஊற்றினாள். பல நாட்கள் ஆன பிறகும் அந்தப் பானையில் எதுவும் தெரியவில்லை. இனி அதில் எதுவும் முளைக்காது என்று அவள் தம்பி சிரித்தான். ஆனாலும் அனிதா அந்தப் பானைக்குத் தண்ணீர் ஊற்றுவதை நிறுத்தவே இல்லை. ஒரு காலை மண்ணிலிருந்து இரண்டு சிறிய பச்சை இலைகள் வெளியே வந்தன. சில வாரங்களில் அந்தச் சிறிய செடியில் ஒரு மஞ்சள் பூ பூத்தது. பொறுமையாகச் செய்த வேலை எப்போதும் நல்ல பலன் தரும் என்றாள் பாட்டி."),
    tamilStory("story_library_book", "நூலகப் புத்தகம்", "The Library Book", 3, "📚",
        "டேவிட் நூலகத்திலிருந்து விலங்குகள் பற்றிய ஒரு பெரிய புத்தகம் கொண்டு வந்தான். அதில் ஒட்டகம் முதலை ஆந்தை ஆகியவற்றின் வண்ணப் படங்கள் இருந்தன. அவன் வீட்டுக்குப் போய் நீண்ட நேரம் அந்தப் புத்தகத்தைப் படித்தான். மறுநாள் காலை பால் கொட்டி அந்தப் புத்தகத்தின் ஒரு பக்கம் நனைந்தது. டேவிட் பயந்து போய் அந்தப் புத்தகத்தைத் தன் பையில் ஒளித்தான். அன்று இரவு அவனுக்குச் சரியாகத் தூக்கம் கூட வரவே இல்லை. அடுத்த நாள் அவன் நடந்த எல்லாவற்றையும் ஆசிரியரிடம் உண்மையாகச் சொன்னான். உண்மை பேசுவது மிகவும் நல்ல பழக்கம் என்று ஆசிரியர் அவனிடம் சொன்னார். இருவரும் சேர்ந்து நனைந்த பக்கத்தை வெயிலில் கவனமாகக் காய வைத்தார்கள். இனி புத்தகத்தின் அருகில் எதுவும் குடிக்க மாட்டேன் என்று டேவிட் முடிவு செய்தான்."),
    tamilStory("story_village_fair", "ஊர்த் திருவிழா", "The Village Fair", 3, "🎈",
        "இந்த முறை எங்கள் ஊர்த் திருவிழாவில் நிறைய புதிய கடைகள் வந்திருந்தன. சிரி தன் தாத்தாவுடன் காலையிலேயே நடந்து அங்கே போய்ச் சேர்ந்தாள். அவள் கையில் தான் சேமித்த இருபது ரூபாயை இறுக்கமாகப் பிடித்திருந்தாள். ஒரு பெரிய வண்ண பலூன் வாங்க வேண்டும் என்று அவள் முன்பே நினைத்தாள். வழியில் ஒரு ஓரத்தில் அழுது கொண்டிருந்த ஒரு சிறுவனை அவள் பார்த்தாள். அவன் அந்தப் பெரிய கூட்டத்தில் தன் அம்மாவைத் தொலைத்து விட்டு நின்றான். சிரியும் தாத்தாவும் உடனே அவனைத் திருவிழா அலுவலகத்துக்கு அழைத்துச் சென்றார்கள். அங்கிருந்து பெரிய சத்தத்தில் அந்தச் சிறுவனின் பெயரை அறிவித்துச் சொன்னார்கள். கொஞ்ச நேரத்தில் அவன் அம்மா ஓடி அந்த அலுவலகத்தின் அருகே வந்தாள். அவள் கண்ணீருடன் இருவருக்கும் மீண்டும் மீண்டும் நன்றி என்று சொன்னாள். சிரி பலூன் வாங்கவில்லை ஆனால் அன்று அவள் மிகவும் மகிழ்ச்சியாக இருந்தாள்."),
    tamilStory("story_water_drop", "ஒவ்வொரு துளி நீரும்", "Every Drop of Water", 3, "💧",
        "ரஹீமின் பள்ளியில் ஒரு நாள் தண்ணீரைச் சேமிப்பது பற்றி எல்லோரும் பேசினார்கள். ஒவ்வொரு துளி தண்ணீரும் மிகவும் விலை மதிப்புள்ளது என்று ஆசிரியர் குழந்தைகளிடம் சொன்னார். ரஹீம் வீட்டுக்கு வந்து முற்றத்தில் இருந்த பழைய குழாய் ஒழுகுவதைக் கவனித்தான். அவன் உடனே அந்தக் குழாயின் கீழே ஒரு பெரிய காலி வாளியை வைத்தான். மாலை நேரத்தில் அந்த வாளி பாதிக்கு மேல் நிறைய நிரம்பி இருந்தது. அதைப் பார்த்து ரஹீம் உண்மையிலேயே மிகவும் மிகவும் ஆச்சரியம் அடைந்தான். அவன் அந்தத் தண்ணீரை ரோஜாச் செடிக்கும் துளசிச் செடிக்கும் கவனமாக ஊற்றினான். பிறகு பழுதான குழாயை உடனே சரி செய்யுங்கள் என்று அப்பாவிடம் கேட்டான். மறுநாள் காலை அப்பா அந்தக் குழாயில் ஒரு புதிய பாகம் பொருத்தினார். இப்போது ரஹீம் பல் தேய்க்கும் போது கூடக் குழாயைத் தவறாமல் மூடுகிறான். அவன் சிறிய தங்கையும் இப்போது அண்ணனைப் பார்த்து அப்படியே செய்கிறாள்."),
    tamilStory("story_banyan", "ஆலமரத்து நண்பர்கள்", "Friends of the Banyan Tree", 3, "🌳",
        "எங்கள் ஊரின் நடுவில் ஒரு மிகப் பெரிய பழைய ஆலமரம் நிற்கிறது. அதன் கிளைகளில் காகம் கிளி அணில் எனப் பலர் வாழ்கிறார்கள். ஒரு கோடைக் காலத்தில் குளத்தில் இருந்த தண்ணீர் முழுவதும் வற்றிப் போனது. பறவைகள் எல்லாம் தாகத்தால் மிகவும் சோர்ந்து போய் அமர்ந்து இருந்தன. அதைப் பார்த்த கவின் தன் பாட்டியிடம் ஓடிப் போய்ச் சொன்னான். பாட்டி அவனுக்குச் சில அகலமான பழைய மண் சட்டிகளைக் கொடுத்தாள். கவின் அவற்றை மரத்தின் கீழே வைத்து நல்ல தண்ணீர் ஊற்றினான். அவனுடைய நண்பர்களும் தங்கள் வீடுகளிலிருந்து கொஞ்சம் தானியம் கொண்டு வந்தார்கள். மறுநாள் காலை மரத்தடியில் நிறையப் பறவைகள் கூடிச் சத்தம் போட்டன. அன்று முதல் குழந்தைகள் தினமும் முறை வைத்துத் தண்ணீர் ஊற்றுகிறார்கள்.")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReadAloudScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenLesson: ((String) -> Unit)? = null,
    readingPosition: Int = 0,
    onReadingPositionChange: (Int) -> Unit = {},
    stories: List<ReadAloudStory>,
    /** The stories have a title and a summary for the interface language (only the built-in Tamil ones do). */
    hasEnglishText: Boolean,
    reviewStatus: String = "approved",
    speechLocale: String = "ta-IN",
    progress: ProgressState = ProgressState(),
    /** The story the saved position and stats belong to. */
    resumeStoryId: String? = null,
    onResumeStoryChange: (String) -> Unit = {},
    readingStats: ReadingStats = ReadingStats(),
    onReadingStatsChange: (ReadingStats) -> Unit = {},
    onStoryCompleted: (storyId: String, stars: Int) -> Unit = { _, _ -> }
) {
    val storyLibrary = stories
    var selectedStory by rememberSaveable(stateSaver = androidx.compose.runtime.saveable.Saver(
        save = { it?.id },
        restore = { id -> storyLibrary.find { it.id == id } }
    )) { mutableStateOf<ReadAloudStory?>(null) }

    var gradeFilter by remember { mutableStateOf("All") }

    NestedBackHandler(enabled = selectedStory != null) {
        selectedStory = null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .kidsSky()
            .padding(16.dp)
    ) {
        // The top bar already names the screen, so only an open story needs a title
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                selectedStory?.let {
                    LearningDirection { Text(text = it.titleTamil, style = BoliText.tamilTitle, modifier = Modifier.fillMaxWidth()) }
                }
                if (selectedStory == null || needsInterfaceLine()) {
                    Text(
                        text = when {
                            selectedStory != null -> storyTitle(selectedStory!!)
                            hasEnglishText -> stringResource(R.string.ui_story_pick_grade)
                            else -> stringResource(R.string.ui_story_pick)
                        },
                        fontSize = 14.sp,
                        color = BoliTextSecondaryLight
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (selectedStory == null) {
            if (reviewStatus != "approved") {
                Text(
                    text = stringResource(R.string.ui_draft),
                    fontSize = 14.sp,
                    color = BoliTextSecondaryLight
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            // Grade Filter Chips
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val grades = listOf("All", "Grade 1", "Grade 2", "Grade 3")
                grades.forEach { grade ->
                    val isSelected = gradeFilter == grade
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) BoliPurple else BoliPurpleContainer,
                        modifier = Modifier.clickable { gradeFilter = grade }
                    ) {
                        Text(
                            text = gradeLabel(grade),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else BoliPurpleDark,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val filteredStories = remember(gradeFilter, storyLibrary) {
                if (gradeFilter == "All") storyLibrary else storyLibrary.filter { it.gradeLevel == gradeFilter }
            }

            if (filteredStories.isEmpty()) {
                Text(
                    text = stringResource(R.string.ui_no_content),
                    color = BoliTextSecondaryLight,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(1),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredStories, key = { it.id }) { story ->
                        StoryCard(
                            story = story,
                            progress = PathProgress.activity(progress, ActivityKeys.story(story.id)),
                            onClick = {
                                // A different story starts from the top with a clean score.
                                if (story.id != resumeStoryId) {
                                    onResumeStoryChange(story.id)
                                    onReadingPositionChange(0)
                                    onReadingStatsChange(ReadingStats())
                                }
                                selectedStory = story
                            }
                        )
                    }
                }
            }
        } else {
            ReadAlongPlayer(
                sentences = selectedStory!!.sentences,
                onFinished = {
                    onReadingPositionChange(0)
                    onReadingStatsChange(ReadingStats())
                    selectedStory = null
                },
                initialStats = readingStats,
                onStatsChanged = onReadingStatsChange,
                onStarsEarned = { stars -> onStoryCompleted(selectedStory!!.id, stars) },
                onOpenLesson = onOpenLesson,
                initialPosition = readingPosition,
                onPositionChanged = onReadingPositionChange,
                speechLocale = speechLocale,
                modifier = Modifier.fillMaxWidth().weight(1f)
            )
        }
    }
}

@Composable
private fun StoryCard(
    story: ReadAloudStory,
    progress: ItemProgress,
    onClick: () -> Unit
) {
    KidsStage(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                color = BoliChipIdle
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(story.iconEmoji, fontSize = 32.sp)
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BoliChipIdle
                    ) {
                        Text(
                            text = gradeLabel(story.gradeLevel),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = BoliTextSecondaryLight,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.ui_sentence_count, story.sentences.size),
                        fontSize = 14.sp,
                        color = BoliTextSecondaryLight
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LearningDirection {
                    Text(
                        text = story.titleTamil,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = BoliTextPrimaryLight,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (needsInterfaceLine()) {
                    Text(
                        text = storyTitle(story),
                        fontSize = 14.sp,
                        color = BoliTextSecondaryLight,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = storyAbout(story),
                    fontSize = 14.sp,
                    color = BoliTextSecondaryLight
                )

                Spacer(modifier = Modifier.height(8.dp))

                KidsStarRow(progress.stars, starSize = 20.dp)
            }
            if (progress.done) {
                Spacer(modifier = Modifier.width(8.dp))
                KidsDoneTick(size = 28.dp)
            }
        }
    }
}

/** "All" and "Grade 2" are the filter keys; this is what the child sees. */
@Composable
private fun gradeLabel(grade: String): String =
    if (grade == "All") stringResource(R.string.ui_filter_all)
    else stringResource(R.string.ui_grade, grade.removePrefix("Grade "))

/** The story's name in the interface language. */
@Composable
private fun storyTitle(story: ReadAloudStory): String = when (story.id) {
    "story_crow_pitcher" -> stringResource(R.string.ui_story_crow_pitcher)
    "story_hare_tortoise" -> stringResource(R.string.ui_story_hare_tortoise)
    "story_lion_mouse" -> stringResource(R.string.ui_story_lion_mouse)
    "story_fox_grapes" -> stringResource(R.string.ui_story_fox_grapes)
    "story_clever_crow" -> stringResource(R.string.ui_story_clever_crow)
    else -> if (story.titleEnglish == story.gradeLevel) gradeLabel(story.gradeLevel) else story.titleEnglish
}

@Composable
private fun storyAbout(story: ReadAloudStory): String = when (story.id) {
    "story_crow_pitcher" -> stringResource(R.string.ui_story_crow_pitcher_about)
    "story_hare_tortoise" -> stringResource(R.string.ui_story_hare_tortoise_about)
    "story_lion_mouse" -> stringResource(R.string.ui_story_lion_mouse_about)
    "story_fox_grapes" -> stringResource(R.string.ui_story_fox_grapes_about)
    "story_clever_crow" -> stringResource(R.string.ui_story_clever_crow_about)
    else -> story.description
}
