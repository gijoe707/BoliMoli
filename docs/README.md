# BoliMoli

An Android app that teaches children to read and speak the 22 scheduled languages of India, up to about Grade 3. It works offline, has no ads and tracks nothing. Tamil is the original and most complete language.

**Status:** not yet on the Play Store. The lessons in all 22 languages are AI drafts waiting for native-speaker review.

## What the app does

- **Letters:** lessons to listen, read, trace and speak each letter, and family pages for a consonant with its vowel signs.
- **Reading practice:** groups of letters, then words made from them.
- **Words:** vocabulary by category, with meanings in the interface language, and a quiz that tests speech and meaning.
- **Stories and own text:** hands-free reading. Words turn green when read correctly and yellow when they need another try. Help goes from letters to syllables to the whole word.
- **Letter Songs and Everyday Talk:** songs for the letters, and phrases as people say them at home.
- **Kili the parrot** helps when a child touches her.
- **Profiles:** each child has their own stars, streak and progress, saved separately for each language.
- **Parent page:** daily goal, weekly chart, weak sounds, letter map and a report to share. No PIN, by decision.
- **Interface language:** English or any of the 22 languages, chosen separately from the learning language.

"I said it!" always lets a child go on when the phone cannot hear or recognise them.

## Documents

| File | Use it for |
|---|---|
| [TASKS.md](TASKS.md) | What is done, what is pending, decisions |
| [language-status.md](language-status.md) | Content and confidence per language |
| [language-pack-contract.md](language-pack-contract.md) | File format, and how to add a language |
| [review/](review/) | One sheet per language for native reviewers |
| [store/](store/) | Play Store icon, feature graphic and phone screenshots |
| [curriculum-design.md](curriculum-design.md) | Teaching method and order |
| [architecture-tech-stack.md](architecture-tech-stack.md) | How the app is built, and the longer-term design |
| [ui-design-system.md](ui-design-system.md) | Colours, fonts, finished marks and stars |
| [ux-flows-wireframes.md](ux-flows-wireframes.md) | Screen flows and wireframes |

## Build and run

1. Clone `https://github.com/gijoe707/BoliMoli.git` and open it in a recent Android Studio. Then run `sh tools/fetch-speech.sh` (the speech library) and `sh tools/fetch-ocr.sh` (the on-demand packs that read photos); Git keeps neither. Packs reach a phone only from a bundle, through Play or [bundletool local testing](offline-speech/indic-test.md).
2. Run the app on a device or emulator with Android 13 (API 33) or later.
3. Allow the microphone. For offline use, install the phone's voice and speech data for the language.

Run the tests with `./gradlew :app:testDebugUnitTest --rerun`. Without `--rerun`, Gradle can reuse old results after a change to the language files only.
