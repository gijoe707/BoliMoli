# Languages, part 1 (code and file format): progress

Prompt: `docs/bolimoli-languages-1-architecture-prompt.md`. Continue from the first unfinished item.

## Starting state (2026-12-24)
- 61 JVM tests, all passing. Nothing committed or pushed by this work.
- `docs/bolimoli-all-languages-prompt.md` was already deleted before this work started; left as it was.

## Steps
- [x] 1 Pack files: index.json, labels.json, letter corrections, saved list of ids
- [x] 2 Models, parser, validator, registry
- [x] 3 Splitting text into letters, sentence endings
- [x] 4 Shared lesson builder, families, Next and Random
- [x] 5 Vocabulary categories, meanings, saved progress
- [x] 6 Screens: loading, families, reading, right to left, picker, no voice
- [x] 7 New texts in 22 languages (all present; seen on screen in English and Urdu only)
- [x] 8 Tests and sample packs (103 tests, all passing)
- [x] 9 Contract and part 2 prompt
- [x] 10 Emulator check
- [x] 11 Final check against the prompt

## Decisions
- **Tamil** letters, vocabulary, quiz words and stories stay in Kotlin, as part 2 expects.
- `LanguageContent` holds everything the screens need for one language. The last one loaded is kept in memory, so turning the phone does not load it again.
- **SYLLABLE without `vowel`** is allowed, for Manipuri final letters.
- **A letter no word starts with**: the lesson asks which word contains it. This also applies to Tamil, where these steps had empty or useless options before. When no word contains it, the step is left out.
- **Meanings** are English when the interface language is the learning language, or has no pack.
- **Old vocabulary progress**: said and heard words move to their new category. A category whose words were all said already is marked done without giving new stars. Stars of the old category stay in the total. A save that has only the stars of `pack-vocabulary`, without the words, cannot be divided and stays as it is.
- **Titles in the learning language**: vocabulary cards of the other languages now show their own words (शब्द और उच्चारण) from labels.json.
- **Reading group titles** without a translation are shown as grade and number.
- **Own text**: the letter review also works for other scripts than Tamil.
- **Picker** shows a language's own name and its name in the interface language.
- **Script names** `Assamese`, `Odia` and `Perso-Arabic` are accepted as well as the Unicode names.
- **Shortfall keys**: `reading.N`, `vocabulary.N`, `stories.N`, `difficulty.N`.
- **Reading files of te, kn, ml** had the English title "Letters". Replaced by the pack's own word for letters.
- **Tamil words.json** had placeholder meanings ("Letter ..."); replaced by the real ones. Ids are unchanged. "Vengayam" as a meaning became "Onion".
- **Saved list of ids** (`app/src/test/resources/pack-ids-2026-12-24.txt`) also has Tamil's Kotlin ids.

## Needs a native check
- Language names in Dogri, Sanskrit, Manipuri, Santali, Kashmiri and Bodo (`strings_languages.xml`), written by hand.
- The new texts and labels in all languages.

## Problems
- **Fixed, older than this work:** "Create profile" crashed the app (also in the last commit), because the text field label mixed two line height units. One line in `ui/theme/Type.kt`.
- Found and fixed on screen: "/b/ · 5" in mixed order in right-to-left pages; the Urdu "I said it!" cut short; tall letters squeezing the letter card; an empty circle where a word has no picture.

## Emulator check (2026-12-24, Android 37, separate test copies; the installed BoliMoli was not touched)
- Samples: Urdu path, picker, family, one full lesson, vocabulary, reading practice, story, quiz. Santali path, family, start of a lesson. Manipuri path, family, start of a lesson, vocabulary, story. Hindi in an Urdu interface: path, family, lesson up to the word step.
- The test phone has voices for Urdu, Santali and Manipuri. "No voice" was tested by giving the Manipuri sample a language the phone does not know.
- Tamil and Hindi compared with the version before this work, screen by screen. Updating from the old version kept stars and finished stops.
- Not checked: Telugu, Kannada and Malayalam on screen, real speech into the microphone, how the voices sound, a real phone.
- The samples were loaded only in a copy outside the project. Nothing to remove.
