You are preparing the Android app BoliMoli (Jetpack Compose, Kotlin, package `com.openpaperlabs.bolimoli`) to teach all 22 official languages of India up to Grade 3 reading. This is part 1 of 2: **code and file format only**. Part 2, `docs/bolimoli-languages-2-content-prompt.md`, writes the words, stories and letters. Keep working until all of it is complete.

## Do not stop until everything is done

- Go from each step straight to the next. Do not stop to ask for approval, to offer options, to give a status report, or because the work is long.
- When something is unclear, choose the option that best fits this prompt and the existing code, write the choice in `docs/languages-architecture-progress.md`, and go on.
- When something fails, find the cause and fix it. If it still fails after three different attempts, write down what you tried, go on with everything that does not depend on it, and come back to it at the end.
- Update `docs/languages-architecture-progress.md` after every step. If your session ends or your context is cut, read that file and the working files first, then continue from the first unfinished item. Do not start again and do not redo finished work.
- Never finish by cutting corners: no skipped or weakened tests, no placeholder text, no made-up content, no item marked done that was not checked.
- Stop early only if going on would need something you must not do: commit, push, delete the user's work, spend money, or use an account. Even then, finish everything else first.
- You are done only when every change, test and on-screen check below is complete, the app builds and all tests pass. An item you could not fix after coming back to it must be listed as unfinished in the report, with the reason. Before your final report, go through this prompt from top to bottom and check each item against the real files. If anything is missing, do it, then check again.

## Goal

When you finish, adding a language or more lessons means adding data files only, with no Kotlin change. The app looks and behaves as it does now: same seven stops, same screens, same lesson steps.

Do not write new lessons, words, stories or language packs, except the small test data described below.

## What is there now (checked in the code; confirm before you change it)

- Five learning languages: `ta hi te kn ml`. Packs are in `app/src/main/assets/curriculum/<id>/`. The contract is `docs/language-pack-contract.md`.
- Tamil's letters, vocabulary, quiz words and stories are Kotlin; its reading practice is JSON. The other four use JSON packs.
- Lessons outside Tamil are weaker:
  - `LessonScreen` gives pack letters **one answer option** in the listening and word steps, so the child cannot be wrong.
  - The word step shows the letter itself, not a word.
  - `transliteration` is empty, so the sound shows as `//`.
  - Consonants open a single lesson. There is no family page (consonant plus vowel signs) as in Tamil.
  - `LessonCategories` knows only Tamil ids, so other languages have no Next or Random lesson.
  - All words sit in one category, "Words in this language".
- Other errors:
  - The Malayalam letter list has a Gujarati letter, `ઠ` (U+0AA0), instead of `ഠ` (U+0D20). Telugu lacks `ళ`; Kannada lacks `ಳ`.
  - `AppAudioEngine.onInit` falls back to the phone's default voice when a language has no voice, so an English voice may read another language.
  - `VocabularySpeechScreen` speaks a hard-coded English "Great job!" for pack languages.
  - Word meanings are always English, even when the interface is in another language.
  - Sentence splitting (`PackExerciseContent.stories`, `ReadAlongText`) does not know `۔`, `؟`, `᱾` or `꯫`.

## Decisions already made: keep them

- **Pronunciation.** Never add a helper vowel in front of a sound, except when a Tamil mei letter is spoken completely alone (`SpeechTextRules.forSpeech`). Syllables and words are spoken exactly as written.
- **Interface language.** Every interface text follows the chosen interface language. New interface text goes in the string resources and is translated in all 22 languages in the same change. No English in Kotlin. `InterfaceLanguageTest` must keep passing.
- **Learning path.** Icon and text share one bubble: bold place name, then the learning-language line and the interface line in the same normal size. Finished stops are green. Only the first unfinished stop bounces. No Kili on the path. The road mirrors in right-to-left languages.
- **Done marks and stars** follow `docs/bolimoli-done-marks-prompt.md`. "I said it!" counts as finished, capped at 2 stars.
- "Boli & Moli" stays in Latin letters.
- **Saved progress.** Keep every existing id. Correct a wrong letter's text without changing its id. New content may turn a finished *stop* back to unfinished, but a finished letter, word or story stays finished and keeps its stars.
- Stay offline. No new Gradle dependency.

## The pack format

This is what part 2 writes, so build exactly this and document it in `docs/language-pack-contract.md`. If you must differ, update part 2's prompt as well. New fields are optional when reading, so the present files still load.

- `curriculum/index.json`: `{"languages": ["ta", "hi", ...]}`, in picker order. A language appears in the app only when it is listed here.
- `pack.json`: as now, plus
  - `complete`: `true` when the pack claims the full Grade 3 content. Tests enforce the minimum counts only then.
  - `shortfalls`: for example `{"vocabulary.3": 62}`, a minimum honestly not reached, with the real count.
- `units.json`: as now. `SYLLABLE` units also have `base` (id of the consonant) and `vowel` (id of the vowel). File order is teaching order. `sampleForms` is an optional list of a letter's shapes, for Perso-Arabic scripts. `containsOnly: true` marks a letter that starts no word.
- `words.json`: as now, plus `grade` (1–3), `category` (an id from the list below), and `concept` (a shared English key such as `water`). `difficulty` stays 1–7 and sets the quiz level.
- `reading-practice.json`: Tamil's `sections` format for every language, plus `grade` on each group. The old `groups` format still loads.
- `stories.json`: as now; `grade` is 1–3.
- `labels.json` (new): the learning-language texts now held in Kotlin tables: `SCRIPT_STOPS`, `SCRIPT_LETTERS`, `LEARNING_LABELS`, and `LEARNING` in `ParentCopy`. Move the existing five languages' texts over unchanged and list every key in the contract.

Category ids: `numbers days months body_parts family animals colors flowers greetings phrases food fruits_vegetables home school nature vehicles actions describing opposites`. Add interface titles for the nine new ones, in all 22 languages. "Tamil Months" becomes "Months". Old words without a category stay in `pack-vocabulary`.

## Changes

1. **Loading.** Update the parser and validator for the format above. `LanguageRegistry` and `LanguageIds.learningOrder` read `index.json` and `pack.json` instead of fixed lists. Load only the active pack, plus the interface language's word list for meanings, and never on the main thread. A missing label is a test failure, never a silent fall back to Tamil.
2. **Lessons.** Build pack lessons with the same rules as `CurriculumRepository.buildUnitExercises`. Share the code; do not copy it.
   - Listening: 3 letters, one correct, the others similar.
   - Word step: up to 4 real words from the pack, one starting with the letter. For a `containsOnly` letter, ask which word contains it. If the pack has too few words, leave the step out rather than show one option.
   - Guided tracing uses the existing behaviour for letters without stroke data. Never invent stroke data.
3. **Consonant families.** When a consonant has syllables, it opens a family page like Tamil's. When it has none, it opens its lesson as now. Next and Random work in every language. The consonant stop is done when every family is done.
4. **Reading practice** shows sections and groups from any pack.
5. **Vocabulary** is grouped by category and ordered by grade. Move old `pack-vocabulary` "said" and "heard" words to their new category, so no finished word is lost.
6. **Meanings.** Show the word with the same `concept` in the interface language's pack, or `englishMeaning` when there is none. Tamil's Kotlin words need `concept` keys too.
7. **Splitting text into letters.** `TamilTextSegmenter` and `WordMatching` use Tamil rules. Make them correct for every script, including joined letters (क्ष, ക്ക), Urdu vowel marks, Ol Chiki and Meetei Mayek. Tamil results must not change.
8. **Sentence endings.** Add the four marks listed above.
9. **Right to left.** Learning text in a right-to-left language runs right to left even when the interface is left to right, and the reverse.
10. **Language picker.** It must hold 22 languages: it scrolls, shows each name in its own script plus the interface-language name, and stays easy to tap.
11. **No voice or speech recognition on the phone.** Ask the phone at run time.
    - No voice: never read the text with another language's voice. Show one short, translated note. Leave out the listening step, because it cannot be answered without sound.
    - No recognition: "I said it!" is the way to finish, as now.
12. **Data corrections.** Fix the three letter errors listed above. New letters get new ids. Replace the hard-coded "Great job!".

## Tests

Loop over the pack folders, not a fixed list of languages:

- Every pack loads and has every label. Every language in `index.json` has a pack.
- Letters, words and stories use only the pack's own script, plus shared punctuation and digits. This must catch the `ઠ` in Malayalam.
- Ids are unique and start with the language id. Compare with a saved list of today's ids: none may disappear.
- Every choice step has exactly one correct answer, at least two options and no repeats.
- Every `base`, `vowel` and `category` exists. No repeated words within a category.
- When `complete` is true: every letter has a transliteration, and counts and story lengths meet the minimums in part 2 or are listed in `shortfalls`.
- Old saved progress, including `pack-vocabulary`, loads with the same finished items and stars.
- The existing Tamil tests pass unchanged.

Put small sample packs for Hindi, Urdu, Santali and Manipuri in the **test** folder, a few letters, words and one story each. Use them to test families, letter splitting, sentence endings and direction. They must not ship in the app.

## Check on screen

In the emulator, temporarily load the sample packs and check the path, a lesson from start to finish, a consonant family, vocabulary, a story, the quiz and the picker. Try one language with no voice. Then check that Tamil and Hindi still look the same, and remove the temporary loading.

## When you finish

Build, and run all tests. Do not commit or push. Report in plain words what changed, what you checked, what you did not check, and any difference from the format above. Name anything unfinished first. Part 2 must not start until all tests pass.
