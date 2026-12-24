# Build prompt: letter songs and everyday spoken phrases

Add two sections to BoliMoli (Kotlin, Jetpack Compose): **Letter Songs** and **Everyday Talk**. This is part 1 of 2: the code, with Tamil content. Part 2, `bolimoli-songs-phrases-content-prompt.md`, adds the other languages as data only, so nothing in the code may assume Tamil.

## Learning language and interface language

The two are chosen independently and must stay so.

- **Follows the learning language** (from the pack): song titles and lyrics, spoken and written phrases, group titles, TTS and speech-recognition locale, text direction of that content.
- **Follows the interface language**: menu entries, screen titles, buttons, hints, the draft note (string resources), phrase meanings, and a second line under each group title.

Changing the interface language must never change the songs or phrases being learned.

## Read first

- `docs/language-pack-contract.md`, `docs/ui-design-system.md`
- `feature/readaloud/`: `ReadAloudScreen.kt`, `ReadAlongUi.kt` (`ReadAlongPlayer`), `ReadAlongController.kt`, `ReadAlongTracker.kt`
- `core/audio/AppAudioEngine.kt`, `core/audio/PhoneVoice.kt`
- `ui/nav/AppMenu.kt`, `MainActivity.kt` (`AppScreen`), `LearningPathScreen.kt`

Reuse the story reader's mic, word highlighting, Kili help and stars. Extend `ReadAlongPlayer` with parameters where needed; do not copy it.

## Data

Two new optional files per pack, in `app/src/main/assets/curriculum/<id>/`. A section is hidden when the active pack has no file for it.

`songs.json`

```json
{
  "schemaVersion": 1,
  "reviewStatus": "draft",
  "songs": [
    {"id": "ta:song_a", "letters": ["அ"], "title": "...", "audioAssetKey": "", "lines": ["...", "..."]}
  ]
}
```

`phrases.json`

```json
{
  "schemaVersion": 1,
  "reviewStatus": "draft",
  "groups": [
    {"id": "ta:talk_home", "key": "home", "title": "வீட்டில்", "phrases": [
      {"id": "ta:p_ate", "concept": "did_you_eat", "spoken": "சாப்டியா?", "written": "சாப்பிட்டாயா?", "englishMeaning": "Did you eat?"}
    ]}
  ]
}
```

- `key` is one of `home play school greetings feelings`. Each has a string resource, shown in the interface language under the pack's `title`.
- `concept` links the same phrase across packs, following the contract's rule for concepts (lower-case English, words joined by `_`). The meaning shown is the spoken form of the phrase with that concept in the interface language's pack; if there is none, `englishMeaning`.
- `written` is optional. Leave it out when the language has no separate book form, and hide that line.

Ids are never changed or reused, because progress is saved under them. Add both files to the pack contract doc, the parser and `PackValidator`, with tests (unique ids, no empty lines, NFC text).

## Section 1: Letter Songs

**List screen.** One scrollable list of cards in the order given below. Each card shows the letter large, the song title, and the stars earned. Recap songs show all their letters. Show the draft note when `reviewStatus` is not `approved`, as stories do.

**Song screen.** One line per row. Two actions:

1. **Sing** (Kili). Kili sings the song line by line, the current line is highlighted, and Kili animates. Stop button. Tapping a line sings only that line.
2. **Read** (mic). Same behaviour as story reading: one tap, words turn green, a wrong word turns yellow, tapping Kili helps. Stars are saved under the song id.

The mic is closed while Kili sings, so it does not hear itself.

**Sing-song voice.** Android TTS cannot sing a melody. Do this:

- If `audioAssetKey` names a bundled recording, play it.
- Otherwise chant with TTS: set pitch and speech rate before each `speak` call, following a repeating four-line pattern (for example pitch 1.15, 1.30, 1.15, 1.00; rate 0.75), with a short pause between lines and a longer one between verses. Restore the normal pitch and rate afterwards. Put this in `AppAudioEngine`.
- If the phone has no voice for the language, show the existing no-voice note and keep reading with the mic available.

**Grading rules for lyrics.**

- A run of the same letter or syllable (`ஆ ஆ ஆ ஆ`, `ஹா ஹா`, `ஓ ஓ`, `ஐ ஐ`) is shown and sung but never graded.
- Other lone letters (`அ, ஆ, இ, ஈ`) are lenient: never marked wrong, and accepted when the next word is matched.
- A line that is exactly `{repeat}` is a repeat marker: show it as a repeat sign, do not sing or grade it.
- Apply these rules to any script, using the existing letter splitter to tell what one letter is.
- Colloquial forms (`உக்காந்து`, `கேக்கறேன்`) may be transcribed by the recognizer in written form. Do not mark these wrong.
- Songs repeat lines often. Add tracker tests showing that repeated lines advance one at a time and do not jump ahead.

## Section 2: Everyday Talk

One scrollable screen of situation groups, each a list of phrase cards. A card shows:

- the **spoken** form, large (this is what the child hears and says);
- the written form, smaller, labelled as the book form;
- the meaning in the interface language (see `concept` above);
- a speaker button and a mic button. The mic reuses the story reader's matching and accepts **either** the spoken or the written form, because the recognizer often writes colloquial speech in the formal way.

Kili reads phrases in a normal conversational voice, not the chant. A correct phrase gets a tick that is saved per profile.

Test how the `ta-IN` voice pronounces each spoken form. Where it is wrong, add an optional `say` field to that phrase for the text sent to TTS.

## App wiring

- New screens in `AppScreen`, menu entries (Songs under Letters, Everyday Talk under Practice), stops on the home path with their own icons.
- New `MenuLabel` entries need labels in every pack's `labels.json` and strings in every `values-*` folder (see `tools/sync_locale_strings.py`).
- Count time on both screens in the practice timer, the same as stories.
- Follow the existing design system, and support small screens and RTL.

## Done when

- `./gradlew testDebugUnitTest` passes, including the content, locale parity and UI guard tests.
- A debug build runs: one song sings and can be read with the mic, one phrase can be heard and said.
- Packs without the new files show neither section.
- Report what was not tested on a real device, in particular the chant voice and speech recognition.

## Content: songs (`ta`)

Use this text as written. Give each song a short Tamil title.

### ta:song_a (அ)

அம்மா வந்தா இந்தப் பக்கம்
அப்பா வந்தா அந்தப் பக்கம்
நான் வந்தேன் நடுவிலே
தடாம் விழுந்தோம் வழியிலே
ஹா ஹா ஹா ஹா ஹா

### ta:song_aa (ஆ)

ஆ ஆ ஆ ஆ ஆமையம்மா ஆமை
ஆ ஆ ஆ ஆ அசைந்துவரும் ஆமை
ஆ ஆ ஆ ஆ ஆடி ஆடி நடக்கும்
ஆ ஆ ஆ ஆ ஆற்று நீரை குடிக்கும்
ஆ ஆ ஆ ஆ ஆசையாக பார்க்கும்
ஆப்பிள் கொடுத்தா கடிக்கும்
ஆரஞ்சு கொடுத்தா சிரிக்கும்
ஆற்றில் விட்டால் மிதக்கும்.

### ta:song_i (இ)

இரண்டு கண்ணும் பார்க்குமே
இந்த படத்தை பார்க்குமே
இரண்டு காதும் கேட்குமே
இனிய சொல்லை கேட்குமே
இரண்டு காலும் நடக்குமே
இங்கே வர துடிக்குமே
இரண்டு கையும் அணைக்குமே
இதமாக நமக்கு இருக்குமே!

### ta:song_ii (ஈ)

அ, ஆ, இ, ஈ, படித்தேன் நான்
ஈயைப் பார்த்து இளித்தேன் நான்
அ, ஆ, இ, ஈ, படித்தேன் நான்
ஈயை வா வா என்றேன் நான்
அ, ஆ, இ, ஈ, படித்தேன் நான்
ஈயை பார்த்து முறைத்தேன் நான்
அ, ஆ, இ, ஈ, படித்தேன் நான்
ஈயை விரட்டி அடித்தேன் நான்!

### ta:song_u (உ)

உப்பு மூட்டை தூக்கு அப்பா
உன் கூட வருவேன் நான்
உள்ளே வந்து பாரு அக்கா
உன் படம் வரைஞ்சேன் நான்
உக்காந்து பேசு அண்ணா
உன் கதையை கேக்கறேன் நான்
உன் மடிய காட்டு அம்மா
உடனே வந்து தூங்கறேன் நான்!

### ta:song_uu (ஊ)

ஊர்வசியக்கா ஊர்வசியக்கா
உடனே வா ஊர்வசியக்கா
ஊத்தப்பம் நாம் சாப்பிடலாம்
உடனே வா ஊர்வசியக்கா
ஊருக்கு போக நேரமாச்சு
உடனே வா ஊர்வசியக்கா
ஊர்வலம் பார்க்க நேரமில்ல
உடனே வா ஊர்வசியக்கா
ஊட்டிக்கு போக நேரமாச்சு
உடனே வா ஊர்வசியக்கா

### ta:song_e (எ)

எலியம்மா, எலியம்மா,
எனக்கு பிடித்த எலியம்மா
எங்கிருந்து வந்தே எலியம்மா
எப்படி வந்தே எலியம்மா?
என்ன சாப்பிடற எலியம்மா?
என்ன கொஞ்சம் பாரு எலியம்மா
என் கூட பேசமாட்டியா எலியம்மா?
என்ன வேணும் உனக்கு சொல்லம்மா?
எங்கே போகிறாய் எலியம்மா?
{repeat}
எப்போ வருவாய் சொல்லம்மா!

### ta:song_ee (ஏ)

ஏன் அம்மா வரலைன்னு ஏக்கத்துடன் இருந்தேனே
ஏங்கி ஏங்கி அழுத பின் ஏமாந்து தூங்கினேனே
ஏதோ ஒரு கனவில் நானும் ஏழு நாட்கள் கழித்தேனே
ஏணி படி ஏறி போயி என் அம்மாவை கண்டேனே
அம்மா இடுப்பில் ஏறி அமர்ந்து ஏப்பம் விட்டு சாப்பிட்டேனே!

### ta:song_ai (ஐ)

ஐப்பசி மாதம் வந்ததே
ஐந்து பரிசு கிடைத்ததே
ஐநூறு பேர் சேர்ந்தோமே
ஐயாயிரம் பட்டாசு வெடித்தோமே
ஐந்து கோடி கொடுத்தாலும்
ஐப்பசி போல் கிடைக்குமா
ஐப்பசி மாதம் இல்லை என்றால்
தீபாவளி கொண்டாட்டம் இல்லையே!

### ta:song_recap_u_ai (recap: உ ஊ எ ஏ ஐ)

உ, ஊ, எ, ஏ, ஐ என்று
இதுவரை பாடம் படித்தோமே
அ, ஆ, இ, ஈ, முடிந்தவுடன்
உ, ஊ, எ, ஏ படித்தோமே
ஐ, ஐ, ஐ, ஐ, ஐ, என்று
குதித்து பாடி படித்தோமே
மறுபடி ஒருமுறை பாடினால்
மகிழ்ச்சியாக இருக்குமே!

### ta:song_o (ஒ)

ஒன்று போனால் ஒன்று கிடைக்கும் ஒரு நாளும் நீ கலங்காதே
ஒன்றைப்போல ஒன்றில்லை ஒப்பிட்டு நீயும் பார்க்காதே
ஒருவரும் மேலோ கீழோ இல்லை ஒருபோதும் ஏளனம் செய்யாதே
ஒரு முறை உனக்கு தோல்வி என்றால் மறு முறை வெற்றி நிச்சயமே!
ஒழுங்காய் வாழ்க்கை வாழ்வதற்கு ஒரு நிலைப்படுத்து உன் மனதை

### ta:song_oo (ஓ)

ஓ ஓ - ஓ ஓ - ஓ ஓ ஓ
ஓடி பாடி ஆடலாமே
ஓ ஓ - ஓ ஓ - ஓ ஓ ஓ
ஓலை வீட்டில் ஒளியலாமே
ஓ ஓ - ஓ ஓ - ஓ ஓ ஓ
ஓரம் பார்த்து நிற்கலாமே
ஓ ஓ - ஓ ஓ - ஓ ஓ ஓ
ஓசை கேட்டால் வரலாமே!

### ta:song_recap_all (recap: ஒ ஓ ஔ)

ஒ ஓ ஔ - ஓ ஓ ஔ
ஔவை பாட்டி வந்தாரே
அ, ஆ, இ, ஈ, கற்ற பின்
அழகாய் படிக்க வந்ததே
உ, ஊ, எ, ஏ, ஐ என்று
மேலும் கற்று மகிழ்ந்தோமே
ஒ ஓ ஔ கற்றோம் நாம்
இந்த பாடம் முடிந்ததே!

## Content: phrases (`ta`, draft, needs a native speaker's review)

| Group | Spoken | Written | Meaning |
|---|---|---|---|
| வீட்டில் | சாப்டியா? | சாப்பிட்டாயா? | Did you eat? |
| வீட்டில் | பசிக்குது | பசிக்கிறது | I'm hungry |
| வீட்டில் | தண்ணி குடு | தண்ணீர் கொடு | Give me water |
| வீட்டில் | இன்னும் கொஞ்சம் வேணும் | இன்னும் கொஞ்சம் வேண்டும் | I want a little more |
| வீட்டில் | எனக்கு வேணாம் | எனக்கு வேண்டாம் | I don't want it |
| வீட்டில் | தூக்கம் வருது | தூக்கம் வருகிறது | I'm sleepy |
| விளையாட்டு | என்ன பண்ற? | என்ன செய்கிறாய்? | What are you doing? |
| விளையாட்டு | விளையாட வரியா? | விளையாட வருகிறாயா? | Will you come and play? |
| விளையாட்டு | என் கூட வா | என்னுடன் வா | Come with me |
| விளையாட்டு | இது என்னோடது | இது என்னுடையது | This is mine |
| விளையாட்டு | கொஞ்சம் இரு | கொஞ்சம் காத்திரு | Wait a bit |
| விளையாட்டு | பாத்து போ | பார்த்துப் போ | Go carefully |
| பள்ளியில் | புரியல | புரியவில்லை | I don't understand |
| பள்ளியில் | தெரியல | தெரியவில்லை | I don't know |
| பள்ளியில் | இன்னொரு தடவ சொல்லுங்க | இன்னொரு முறை சொல்லுங்கள் | Please say it again |
| பள்ளியில் | பாத்ரூம் போகணும் | கழிவறைக்குப் போக வேண்டும் | I need the toilet |
| பள்ளியில் | முடிச்சிட்டேன் | முடித்துவிட்டேன் | I've finished |
| வணக்கம் | எப்டி இருக்கீங்க? | எப்படி இருக்கிறீர்கள்? | How are you? |
| வணக்கம் | நல்லா இருக்கேன் | நன்றாக இருக்கிறேன் | I'm fine |
| வணக்கம் | போயிட்டு வரேன் | போய் வருகிறேன் | Bye, I'll be back |
| வணக்கம் | அப்புறம் பாக்கலாம் | பிறகு பார்க்கலாம் | See you later |
| உணர்வுகள் | வலிக்குது | வலிக்கிறது | It hurts |
| உணர்வுகள் | பயமா இருக்கு | பயமாக இருக்கிறது | I'm scared |
| உணர்வுகள் | ரொம்ப புடிச்சிருக்கு | மிகவும் பிடித்திருக்கிறது | I like it a lot |
