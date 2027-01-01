# Language Pack Contract v1

A pack is a folder of JSON files, `app/src/main/assets/curriculum/<language-id>/`. Adding a language, or more lessons, means adding or changing these files only. No Kotlin change is needed.

The tests in `app/src/test/java/com/openpaperlabs/bolimoli/content/` loop over the folders and check every rule below. Small working examples are in `app/src/test/resources/sample-packs/` (Hindi, Urdu, Santali, Manipuri). Those are for tests only.

All files are UTF-8, NFC-normalised, and have `"schemaVersion": 1`. JSON must not contain code, callbacks or class names. A field marked *optional* may be left out.

## Adding a language

1. Write the files below in a new folder. Take letters from a published primer or Unicode CLDR data, and do not copy another language's list, even when the script is the same.
2. Mark everything `draft`. Never claim recordings or stroke data that do not exist. Write stories and songs yourself; do not copy from textbooks, film songs or existing rhymes.
3. Set `complete: true` when the minimums are met. Record an honest shortfall instead of filling gaps with guesses.
4. Add the language to `index.json` and run `./gradlew :app:testDebugUnitTest --rerun`. Never weaken a test to make content pass.
5. Check on screen: path, a lesson, a family, reading practice, words, a Grade 3 story, quiz. Look for empty boxes, cut-off text and wrong direction. Try it with the network off.
6. Write `docs/review/<id>.md` for a native speaker, with the doubtful items first, and add the language to `docs/language-status.md`.

A new interface language also needs a `values-*` folder with every text, and an entry in `locales_config.xml`. `tools/sync_locale_strings.py` only copies missing keys of `strings.xml` in English; `InterfaceLanguageTest` fails until they are translated.

## Minimum content

Enforced by `PackMinimums` when `complete` is true.

| Section | Grade 1 | Grade 2 | Grade 3 |
|---|---|---|---|
| Reading groups | 8: letters, then short words without signs | 8: one or two vowel signs each | 6: joined letters, longer words, look-alike sounds |
| Words | 80 | 80 | 80 |
| Stories | 5 of 4 to 6 sentences, 3 to 5 words each | 5 of 6 to 10 sentences, 5 to 8 words each | 5 of 10 to 15 sentences, 7 to 12 words each |

Also at least 10 words for each quiz level 1 to 7, a transliteration for every letter, and, to match Tamil: 700 reading-practice words, 19 stories in all, 13 songs and 24 phrases. Songs have 4 to 8 lines, every letter should be in one, and phrases use the same concepts as Tamil.

## `index.json` (in `curriculum/`)

```json
{"languages": ["ta", "hi", "te", "kn", "ml"]}
```

The order is the order in the language picker. A language appears in the app only when it is listed here. Every folder must be listed, so do not leave a half-written folder there when you run the tests: finish it, list it, then run them.

## `pack.json`

| Field | Meaning |
|---|---|
| `id` | Same as the folder name: `as bn brx doi gu hi kn kok ks mai ml mni mr ne or pa sa sat sd ta te ur` |
| `nativeName`, `englishName` | `nativeName` is written in the pack's own script and shown in the picker |
| `script` | A Unicode script name: `Devanagari`, `Tamil`, `Telugu`, `Kannada`, `Malayalam`, `Bengali`, `Gujarati`, `Gurmukhi`, `Oriya`, `Arabic`, `Ol Chiki`, `Meetei Mayek`. Also accepted: `Assamese`, `Odia`, `Perso-Arabic` |
| `direction` | `ltr` or `rtl` |
| `ttsLocale`, `sttLocale` | For example `hi-IN`. The app asks the phone at run time whether it has them |
| `reviewStatus` | `draft` or `reviewed`. Only a native reviewer's approval makes it `reviewed` |
| `speechRules` | *Optional.* `loneConsonantCarrier` is `"இ"` for Tamil and `null` for every other language. `virama` is the vowel-cancelling sign, or `null` |
| `unitCount` | Number of records in `units.json` |
| `complete` | *Optional*, default `false`. `true` when the pack claims the full Grade 3 content. The minimum counts are enforced only then |
| `shortfalls` | *Optional.* Minimums honestly not reached, with the real count, for example `{"vocabulary.3": 62}` |

Keys for `shortfalls`: `reading.1` to `reading.3` (groups), `vocabulary.1` to `vocabulary.3` (words), `stories.1` to `stories.3` (stories of the right length), `difficulty.1` to `difficulty.7` (words per quiz level), and the totals `reading.words`, `stories`, `songs` and `phrases`. The number must be the real count. An entry for a minimum that is reached is an error. The minimums are under "Minimum content" below.

In a story, a sentence ends at `. ! ? … । ॥ ۔ ؟ ᱾ ᱿ ꯫`, and words are counted between spaces.

## `units.json`: letters

`{"schemaVersion": 1, "units": [ ... ]}`. The order in the file is the teaching order.

| Field | Meaning |
|---|---|
| `id` | `<language-id>:<name>`, for example `hi:c_ka`. **Never change or reuse an id**: children's stars are saved under it. A wrong letter keeps its id when the text is corrected; a new letter gets a new id |
| `text` | The letter |
| `kind` | `VOWEL`, `CONSONANT`, `SYLLABLE` or `SPECIAL` (अं, अः, ஃ and so on; shown with the vowels) |
| `transliteration` | The sound in Latin letters. Required when `complete` is true. While it is empty the lesson hides the sound line |
| `difficulty` | 1 or more |
| `base` | `SYLLABLE` only: the id of the consonant it belongs to |
| `vowel` | `SYLLABLE` only: the id of the vowel. Leave it out for a form that has none, such as a Manipuri final letter (lonsum) |
| `sampleForms` | *Optional.* The shapes of a letter that changes with its place, for example `["بـ", "ـبـ", "ـب"]` |
| `containsOnly` | *Optional.* `true` when no word starts with this letter. The lesson then asks which word contains it |

A consonant with syllables opens a family page: the consonant first, then its syllables in file order. A consonant without syllables opens its lesson directly.

The word step of a lesson is made from `words.json`: one word that starts with the letter (or contains it) and up to three others that do not. "Starts with" goes by whole letters, so क्षमा starts with क्ष, not क. When there is no such word, or no wrong answer, the step is left out.

These are *optional* too:

| Field | Meaning |
|---|---|
| `words` | Texts of the `lessonWords` this letter shows, in order. `[]` means none. Left out, the app takes words from `words.json` that start with the letter |
| `meaning` | The letter as a word of its own: `text` (the meaning in this language), `english`, `transliteration`, `concept` |
| `apart` | `true` for a letter that stands on the vowels page but is never a wrong answer for a vowel, such as ஃ |
| `savedId` | The id progress is saved under when it is not `id`. Only Tamil needs it, because its letters were once written in Kotlin. Never change one |

`units.json` may also have `lessonWords`: words with pictures that appear in lessons only, each with `text`, `englishMeaning`, `transliteration`, `syllables`, `imageKey` and `concept`.

### `stroke-guides.json` (optional)

Tracing shapes, `{"schemaVersion": 1, "reviewStatus": "draft", "guides": {"<unit id>": [[[x, y], ...], ...]}}`: a list of strokes per letter, each a list of points from 0 to 1. Letters without a guide use free tracing. Add a guide only when a native reader has checked the stroke order.

## `words.json`

*Optional:* a word may have an `icon` (an emoji) of its own. A `quizWords` list (`text`, `meaning` in this language, `englishMeaning`, `transliteration`, `imageKey`, `audioAssetKey`, `concept`) replaces the vocabulary as the questions of the quiz; how hard such a word is goes by its length.

`{"schemaVersion": 1, "reviewStatus": "draft", "words": [ ... ]}`

| Field | Meaning |
|---|---|
| `id` | `<language-id>:<name>`, never changed or reused |
| `text`, `transliteration`, `englishMeaning` | The word, its sound, its meaning |
| `difficulty` | 1 to 7: the quiz level |
| `imageKey`, `audioAssetKey` | `""` when there is none |
| `grade` | *Optional*, 1 to 3, default 1. Words of a category are shown in this order |
| `category` | *Optional.* One of the ids below. Words without one stay together in "Words in this language" (`pack-vocabulary`) |
| `concept` | *Optional.* A shared English key, for example `water` |

Category ids, in the order shown: `numbers days months body_parts family animals colors flowers greetings phrases food fruits_vegetables home school nature vehicles actions describing opposites`. A category without words is not shown. The same word may not be twice in one category.

**Concepts.** When the interface is in another language that has a pack, a word's meaning is the word with the same `concept` in that pack. Otherwise `englishMeaning` is shown. Write a concept in lower case with underscores (`body_parts` style): `water`, `ice_cream`. Tamil's Kotlin words get theirs from the English meaning: the part before `/` or `(`, lower case, everything else turned into `_`. "Crow / Raven" is `crow`. Use the same key to match them.

## `reading-practice.json`

```json
{
  "schemaVersion": 1,
  "reviewStatus": "draft",
  "sections": [
    {
      "id": "ur:letters",
      "title": "حروف",
      "titleEnglish": "Letters",
      "groups": [
        {
          "id": "ur:group_1",
          "title": "پہلا گروہ",
          "titleEnglish": "Group 1",
          "grade": 1,
          "letters": "ا ب پ ت",
          "words": "آپ بابا"
        }
      ]
    }
  ]
}
```

`title` is the title in the learning language, whichever that is; the name is kept from the Tamil file. `letters` and `words` are separated by spaces, and both are needed. `grade` is optional, default 1. `showHandwrittenReference` is optional and only for Tamil. Group ids are saved with progress: unique in the file, never changed.

The first format, a `groups` list with `title` and `items`, still loads. Do not write new files in it.

## `stories.json`

*Optional* per story: `englishTitle`, `icon`, `description`, its own `reviewStatus`, `savedId`, and `sentences` (`id`, `text`, `english`, and `words` where they differ from the text split at spaces) in place of `text`.

`{"schemaVersion": 1, "reviewStatus": "draft", "stories": [{"id", "title", "grade", "text"}]}`. `grade` is `"1"`, `"2"` or `"3"`. `text` is the whole story; the app splits it into sentences and words. Stories are original, or retold in your own words.

## `songs.json` (optional)

Short songs for the letters. A pack without this file has no Letter Songs section.

```json
{
  "schemaVersion": 1,
  "reviewStatus": "draft",
  "writtenForms": {"உக்காந்து": ["உட்கார்ந்து"]},
  "songs": [
    {"id": "ta:song_a", "letters": ["அ"], "title": "அம்மா அப்பா", "audioAssetKey": "", "lines": ["அம்மா வந்தா இந்தப் பக்கம்"]}
  ]
}
```

| Field | Meaning |
|---|---|
| `letters` | One letter, or several for a recap song |
| `lines` | One entry per line. `{repeat}` alone on a line is shown as a repeat sign and never sung or read |
| `audioAssetKey` | A recording in the pack's `audio/` folder, for example `song_a.mp3`. While it is `""`, the phone's voice chants the song |
| `writtenForms` | *Optional.* Everyday spellings in the lyrics, and how a speech recognizer may write them. Both count as right |

How strictly words are judged follows from the text: the same letter or syllable three or more times in a row (`ஆ ஆ ஆ ஆ`) is only sung, and other lone letters are never marked wrong.

## `phrases.json` (optional)

What people really say at home. A pack without this file has no Everyday Talk section.

```json
{
  "schemaVersion": 1,
  "reviewStatus": "draft",
  "groups": [
    {"id": "ta:talk_home", "key": "home", "title": "வீட்டில்", "phrases": [
      {"id": "ta:p_did_you_eat", "concept": "did_you_eat", "spoken": "சாப்டியா?", "written": "சாப்பிட்டாயா?", "englishMeaning": "Did you eat?"}
    ]}
  ]
}
```

| Field | Meaning |
|---|---|
| `key` | `home play school greetings feelings`. The heading in the interface language |
| `concept` | Made from `englishMeaning` by the rule above, and unique in the file. When the interface language has a pack with the same concept, its `spoken` form is shown as the meaning; otherwise `englishMeaning` |
| `written` | *Optional.* The form used in books, when it is different. The microphone accepts both |
| `say` | *Optional.* Given to the voice when it says `spoken` wrongly |

Song and phrase ids are saved with progress: never changed or reused. All text is NFC.

## `labels.json`

Every text the app shows or speaks in the learning language. All keys are required: a missing or empty one fails the tests, and nothing falls back to another language. "Boli & Moli" stays in Latin letters.

| Group | Keys | Used for |
|---|---|---|
| `letters` | `vowel consonant` | The sample letter on the two letter stops, for example अ and क |
| `stops` | `vowels consonants reading vocabulary stories quiz own_text` | Learning path (short) |
| `menu` | `home letters vowels consonants practice vocabulary grouped_reading quiz reading stories custom parents parent_dashboard switch_profile licenses lesson continue said_it practise_words songs talk` | Menus and page titles |
| `parent` | `profiles add switch delete cancel letters_learned needs_attention today_practice weak_sounds mastery_map daily_goal music export share close active_profile new_profile edit_profile save` | Parents' page |
| `categories` | the 19 category ids | Category titles |
| `sections` | `consonant syllables special` | Headings on the letter pages |
| `spoken` | `praise said_right correct accepted try_again test_done` | Short sentences the app shows or says |

## `exercises.json`

`templates` and `activities` are references to the shared screens. Copy them from another pack.

Three *optional* keys change the lesson of a letter. Without them a pack gets the usual lesson.

| Key | Meaning |
|---|---|
| `lessonFlow` | Step names in order. A step left out is not shown |
| `lessonFlowByKind` | A different order for one kind of letter, for example `{"SPECIAL": ["precursor", "speech"]}` |
| `customExercises` | Choose-the-answer steps of your own |

Step names: `precursor`, `listening`, `reading`, `writing_guided`, `writing_freehand`, `speech`, `custom`, `single_letter_meaning`. `custom` is where your own exercises of that letter appear. A step the app cannot build for a letter (no example word, no voice on the phone) is skipped.

```json
{"id": "hi:x_1", "unitId": "hi:unit_v_1", "prompt": "<the question, in this language>",
 "say": "<optional: what the play button reads>", "options": ["अ", "आ"], "correctIndex": 0, "reviewStatus": "draft"}
```

An exercise needs 2 to 4 different options. Its `id` starts with the language id and is never reused.

## Tamil

Tamil is a pack like the others. It uses `savedId`, `lessonWords`, `meaning`, `stroke-guides.json`, its own `quizWords`, and stories written out as `sentences`. Its letters are matched as whole graphemes (`"script": "Tamil"`).
