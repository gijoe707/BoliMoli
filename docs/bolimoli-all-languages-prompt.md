You are expanding the learning content of the Android app BoliMoli (Jetpack Compose, Kotlin, package `com.openpaperlabs.bolimoli`). Work through all the parts below without stopping for approval between them.

## Goal

1. Children can learn all 22 official (Eighth Schedule) languages of India. Five exist now: `ta hi te kn ml`. Add the other 17: `as bn brx doi gu kok ks mai mni mr ne or pa sa sat sd ur`.
2. Every section of the learning path has enough lessons and exercises to reach the end of Grade 3 reading, in all 22 languages, including the five that exist.
3. The format stays the same: same seven stops, same screens, same lesson steps, same look.

"Grade 3" here means reading and speaking the language. Do not add maths, science or grammar lessons.

## What is there now (checked in the code; confirm before you change it)

- Packs are in `app/src/main/assets/curriculum/<id>/`. The contract is in `docs/language-pack-contract.md` and the steps are in `docs/adding-a-language.md`.
- Tamil is rich, and most of it is Kotlin: 247 letters, 10 vocabulary categories, about 147 quiz words, 5 stories, 17 reading groups.
- Hindi, Telugu, Kannada and Malayalam are nearly empty: letters, 6 words, 1 one-sentence story, 1 or 2 reading groups.
- Lessons outside Tamil are weaker, in ways that more JSON alone will not fix:
  - `LessonScreen` gives pack letters **one answer option** in the listening and word steps, so the child cannot be wrong.
  - The word step shows the letter itself, not a word.
  - `transliteration` is empty, so the sound shows as `//`.
  - Consonants open a single lesson. There is no family page (consonant plus vowel signs) as in Tamil.
  - `LessonCategories` knows only Tamil ids, so other languages have no Next or Random lesson.
  - All words sit in one category, "Words in this language".
- Errors to correct:
  - The Malayalam letter list contains a Gujarati letter, `ઠ` (U+0AA0). It must be `ഠ` (U+0D20).
  - Telugu lacks `ళ`; Kannada lacks `ಳ`. Check every existing letter list against a published primer.
  - `AppAudioEngine.onInit` falls back to the phone's default voice when a language has no voice, so an English voice may read Santali.
  - `VocabularySpeechScreen` speaks a hard-coded English "Great job!" for pack languages.
  - Word meanings are always English, even when the interface is in another language.
  - Sentence splitting (`PackExerciseContent.stories`, `ReadAlongText`) does not know `۔` (Urdu, Kashmiri), `؟` (Urdu, Kashmiri, Sindhi), `᱾` (Santali) or `꯫` (Manipuri).

## Decisions already made: keep them

- **Pronunciation.** Never add a helper vowel in front of a sound, except when a Tamil mei letter is spoken completely alone (`SpeechTextRules.forSpeech`). Syllables and words are spoken exactly as written. Other languages keep `loneConsonantCarrier: null`.
- **Interface language.** Every interface text the child or parent sees follows the chosen interface language. Any new interface text goes in the string resources and is translated in all 22 languages in the same change. No English in Kotlin. `InterfaceLanguageTest` must keep passing.
- **Learning path.** Icon and text share one bubble: bold place name, then the learning-language line and the interface line in the same normal size. Finished stops are green. Only the first unfinished stop bounces. No Kili on the path. The road mirrors in right-to-left languages.
- **Done marks and stars** follow `docs/bolimoli-done-marks-prompt.md`. "I said it!" counts as finished, capped at 2 stars.
- "Boli & Moli" stays in Latin letters.
- **Saved progress.** Keep every existing id. Correct a wrong letter's text without changing its id. New content may turn a finished *stop* back to unfinished, because there is more to do, but a finished letter, word or story stays finished and keeps its stars. Add a test with old saved data, including the old `pack-vocabulary` category.
- Stay offline. No new Gradle dependency. No accounts, no network.

## Languages

| id | Language | Script | Direction |
|---|---|---|---|
| as | Assamese | Assamese (own ৰ, ৱ) | ltr |
| bn | Bengali | Bengali | ltr |
| brx | Bodo | Devanagari | ltr |
| doi | Dogri | Devanagari | ltr |
| gu | Gujarati | Gujarati | ltr |
| kok | Konkani | Devanagari | ltr |
| ks | Kashmiri | Perso-Arabic | rtl |
| mai | Maithili | Devanagari | ltr |
| mni | Manipuri | Meetei Mayek | ltr |
| mr | Marathi | Devanagari | ltr |
| ne | Nepali | Devanagari | ltr |
| or | Odia | Odia | ltr |
| pa | Punjabi | Gurmukhi | ltr |
| sa | Sanskrit | Devanagari | ltr |
| sat | Santali | Ol Chiki | ltr |
| sd | Sindhi | Perso-Arabic | rtl |
| ur | Urdu | Perso-Arabic | rtl |

These match the scripts of the interface translations. Do not copy the Hindi letter list into other Devanagari languages: each has its own letters (Marathi and Konkani ळ, for example). Take each list from a published primer or the Unicode/CLDR data for that language, and name the source in the progress file.

## How each section grows

Use the learning goals of India's Foundational Stage curriculum (NCF-FS 2022), the NIPUN Bharat goals for Grades 1 to 3, and the state or NCERT reading outcomes to set the *difficulty*. Look them up; do not rely on memory. **Write all content yourself. Never copy text, stories or exercises from a textbook.** Traditional folk tales may be retold in your own words.

Minimum per language:

| Section | Grade 1 | Grade 2 | Grade 3 |
|---|---|---|---|
| 1. Vowels | Every vowel and special sign | – | – |
| 2. Consonants | Every consonant, each with a family page of its vowel-sign forms | – | – |
| 3. Reading practice | 8 groups: letters, then 2- and 3-letter words without signs | 8 groups: one or two vowel signs each | 6 groups: joined and doubled letters, longer words, look-alike sounds |
| 4. Vocabulary | 80 words | 80 words | 80 words |
| 5. Stories | 5 stories of 4–6 sentences, 3–5 words each | 5 stories of 6–10 sentences, 5–8 words each | 5 stories of 10–15 sentences, 7–12 words each |
| 6. Test Your Knowledge | Words spread over the existing 7 levels, at least 10 per level, easy to hard across the grades | | |
| 7. Your own text | No new content; check that it works in the new script | | |

Tamil keeps all it has and is topped up to the same numbers, in the place its content lives now. Do not move Tamil to JSON as part of this work.

**Scripts that do not work like Devanagari.** Keep the same screens and fill them with what the script really has:

- Urdu, Kashmiri, Sindhi: vowels are the vowel letters and marks. A consonant's family is that letter with each vowel. Show the first, middle and last forms of a letter as example words.
- Santali: vowels and consonants are separate full letters, so a family is the consonant followed by each vowel.
- Manipuri: include the final-consonant letters (lonsum) with their parent letter.
- Leave out any combination the language does not use.

**Lessons.** Pack letters get the same step order as Tamil, with real choices:

- Listening: 3 letters, one correct, the others similar.
- Word step: up to 4 real words, one starting with the letter. If no word starts with it (ङ, ञ), ask which word *contains* it. If there is none, leave the step out.
- Every letter has a transliteration.
- Guided tracing uses the existing behaviour for letters without stroke data. Never invent stroke data.

**Vocabulary.** Use the ten existing categories, plus food, fruits and vegetables, home, school, nature and weather, vehicles, action words, describing words and opposites. "Tamil Months" becomes each language's own months. Titles of new categories are string resources.

**Meanings in the interface language.** Give each word a shared `concept` key, such as `water`, across all packs. The meaning shown is the word with the same `concept` in the interface language's pack, or `englishMeaning` when there is none. Reuse one concept list for every language, but replace a concept that does not fit a language instead of forcing it.

**Stories.** Each language gets natural sentences, not a word-for-word translation of another language's story. The same plots may be reused. Keep them kind and suitable for ages 5 to 9, with a mix of names, regions and family types. No religious teaching, politics or brands.

## Code changes

Do these first. Content depends on them.

1. Extend the pack format with optional fields: `grade`, `category` and `concept` on words, `grade` on reading groups, and the consonant and vowel index on syllables. Old files must still load. Update the parser, the validator and `docs/language-pack-contract.md`.
2. Build pack lessons with the same rules as `CurriculumRepository.buildUnitExercises`, instead of the single-option list in `LessonScreen`. Share the code; do not copy it.
3. Open family pages for pack consonants, and make Next and Random work in every language. The consonant stop is done when every family is done, as in Tamil.
4. Pack reading practice supports sections and groups that have both `letters` and `words`, like Tamil's file.
5. Replace per-language tables that only know five languages: `LanguageIds.learningOrder`, `LanguageRegistry`, `SCRIPT_STOPS`, `SCRIPT_LETTERS`, `LEARNING_LABELS`, and `LEARNING` in `ParentCopy`. Fill in all 22. Nothing may silently fall back to Tamil.
6. Split text into letters correctly for every script. `TamilTextSegmenter` and `WordMatching` use Tamil rules; check joined letters (क्ष, ക്ക), Urdu vowel marks and Ol Chiki. Tamil results must not change.
7. Add the missing sentence endings listed above.
8. Right to left: learning text in Urdu, Kashmiri and Sindhi runs right to left even when the interface is left to right, and the reverse.
9. The language picker lists 22 languages. It must scroll, show each name in its own script plus the interface-language name, and stay easy to tap.
10. Load only the active language's pack, plus the interface language's word list for meanings. Do not load packs on the main thread.

**When the phone has no voice or speech recognition for a language.** Many phones lack several of these. Ask the phone at run time; do not assume.

- No voice: never read the text with another language's voice. Show one short, translated note that this phone has no voice for the language. Leave out the listening step, because it cannot be answered without sound. Everything else still works.
- No recognition: "I said it!" is the way to finish, as now.

## Quality of the content

- All new content is `reviewStatus: "draft"`. Never mark anything reviewed.
- Use only words you are confident are real, common and correctly spelled. A shorter correct list is better than a full list with guesses. If you cannot reach a minimum honestly, stop there and record the shortfall.
- Expect Bodo, Dogri, Kashmiri, Manipuri and Santali to be the least certain. Check their words against a published dictionary or primer.
- For each language write `docs/review/<id>.md`: every word with its meaning, every story, and the items you were unsure about first. A native speaker who does not code must be able to use it.

## Order of work

Keep `docs/all-languages-progress.md` up to date: what is done, counts per section, sources, shortfalls. If you are interrupted, continue from it.

1. Code changes, letter-list corrections and tests.
2. Hindi in full, as the model. Check it in the emulator before going on.
3. Telugu, Kannada, Malayalam, and the Tamil top-up.
4. Bengali, Marathi, Gujarati, Punjabi, Odia, Assamese, Nepali, Urdu.
5. Sanskrit, Konkani, Maithili, Sindhi.
6. Dogri, Bodo, Kashmiri, Manipuri, Santali.

Add a language to the picker only when its pack is complete and passes the tests. Build and run all tests after each step, and fix failures before moving on. Keep commands short, and run independent checks at the same time.

## Tests to add

For every language folder, not a fixed list:

- It is registered, loads, and has text in every per-language table.
- It meets the minimum counts, or the shortfall is listed in the progress file.
- Every letter, word and story uses only its own script, plus shared punctuation and digits. This must catch the `ઠ` in Malayalam.
- Ids are unique and start with the language id. No existing id has disappeared.
- Every lesson has exactly one correct answer, and at least two options in each choice step. No repeated options.
- Every letter has a transliteration. No repeated words within a category.
- Story sentence counts and lengths fit their grade.
- Old saved progress still loads, with the same finished letters and stars.
- The existing Tamil tests pass unchanged.

## Check on screen

In the emulator, for Hindi, Bengali, Urdu, Santali and Manipuri: the path, a vowel lesson from start to finish, a consonant family, reading practice, one vocabulary category, a Grade 3 story, the quiz and the language picker. For every other language: the path and one lesson. Look for empty boxes instead of letters, cut-off text, leftover Tamil or English, and wrong direction. Try one language with no voice installed.

## When you finish

Do not commit or push. Report in plain words: counts per language and section, shortfalls, which languages had a voice and speech recognition on the test device, what you did not check, and which languages most need a native reviewer.
