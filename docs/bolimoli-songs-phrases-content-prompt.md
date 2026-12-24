# Content prompt: letter songs and everyday phrases for all languages

Add `songs.json` and `phrases.json` to every language pack in `app/src/main/assets/curriculum/index.json` except Tamil, which already has them. This is part 2 of 2: **data files only, no Kotlin changes**. If the format cannot express something a language needs, note it and go on.

## Before you start

Part 1, `docs/bolimoli-songs-phrases-prompt.md`, must be finished and all tests passing. Read `docs/language-pack-contract.md`; it wins over this prompt if they differ. Use the Tamil files as the model.

Work through all languages without stopping for approval. Keep progress in `docs/songs-phrases-progress.md` and read it first if your session is resumed. Do not commit or push.

## Songs

- One short song for each letter the pack's `units.json` marks as `VOWEL`, in that order. A letter that cannot start a word may share a recap song.
- One or two recap songs.
- 4 to 8 lines, 2 to 6 words a line, with a repeating rhythm. Most lines start with a word beginning with the song's letter.
- Write original songs in each language. Do not translate the Tamil ones, and do not copy existing rhymes, film songs or textbooks.
- List everyday spellings that a speech recognizer may write differently in `writtenForms`.
- Everyday, cheerful topics for ages 5 to 9: family, animals, food, play.

## Phrases

- The same five groups and, as far as they fit, the same concepts as `ta/phrases.json`, so that meanings work between any two languages. Replace a phrase that does not fit the culture or language.
- `spoken` is how people really say it at home today, not a textbook sentence. Use a widely understood variety and name it in the review sheet.
- Fill `written` only where the everyday form differs from the book form.
- Fill `englishMeaning` and `concept` for every phrase.
- Where the phone voice is likely to mispronounce a spoken form, add `say`.

## Quality

- Everything is `reviewStatus: "draft"`.
- Use only words and forms you are confident are real and natural. Fewer correct songs or phrases are better than filling gaps with guesses; record every gap.
- Colloquial speech is where mistakes are most likely, and Bodo, Dogri, Kashmiri, Maithili, Manipuri, Sanskrit and Santali are the least certain. For Sanskrit, use simple conversational Sanskrit.
- Add to `docs/review/<id>.md` two sections for a native speaker who does not code: the unsure items first, then every song and phrase with its meaning.

## Order of work

1. Hindi, then check both screens in the emulator, including with an English and a Tamil interface.
2. Telugu, Kannada, Malayalam.
3. Bengali, Marathi, Gujarati, Punjabi, Odia, Assamese, Nepali, Urdu.
4. Sanskrit, Konkani, Maithili, Sindhi.
5. Dogri, Bodo, Kashmiri, Manipuri, Santali.

Run the pack tests after each language.

## Done when

- All tests pass without weakening any.
- Checked on screen for Hindi, Bengali, Urdu (right to left), Santali and Manipuri.
- The final report gives song and phrase counts per language, gaps, which languages had a voice and speech recognition on the test device, and which most need a native reviewer.
