# Improving a language

Every language is a folder of JSON files in `app/src/main/assets/curriculum/<language-id>/`. You can correct or add content with a text editor. No programming is needed.

The fields of each file are in [language-pack-contract.md](language-pack-contract.md). What is known to be doubtful in your language is in `docs/review/<language-id>.md`, and the state of each language is in [language-status.md](language-status.md).

## What you can change

| To change | File |
|---|---|
| Letters, their order and sounds | `units.json` |
| Vocabulary | `words.json` |
| Stories | `stories.json` |
| Reading practice | `reading-practice.json` |
| Songs | `songs.json` |
| Everyday phrases | `phrases.json` |
| Menu and section names | `labels.json` |
| The steps of a lesson, and your own questions | `exercises.json` |
| Tracing shapes | `stroke-guides.json` |

## Rules

1. **Never change or reuse an `id`** (or a `savedId`). A child's stars are saved under it. Correct the text and keep the id.
2. Write stories, songs and examples yourself. Do not copy textbooks, film songs or published rhymes.
3. Do not guess. If you are not sure of a word, a sound or a stroke order, leave it out and say so in your pull request.
4. Keep `reviewStatus` as `draft` unless a native reader of the language has checked that part.
5. Text is UTF-8 and NFC-normalised. Most editors do this by default.

## A small example

To add a word, copy a line of `words.json`, give it a new id and change the text:

```json
{"id": "hi:w_boat", "text": "नाव", "transliteration": "naav", "englishMeaning": "Boat",
 "difficulty": 2, "imageKey": "", "audioAssetKey": "", "grade": 1, "category": "vehicles", "concept": "boat"}
```

`concept` is the shared English name of the thing. It is how the app finds the same word's meaning in another language.

## Sending the change

1. Fork the repository, make a branch, and change only your language's folder.
2. Run the checks, if you can: `./gradlew :app:testDebugUnitTest`. They report repeated ids, letters from another script, missing labels and too little content.
3. Open a pull request. Say which items a native reader has checked and which you are unsure of.

## Checklist for a native reviewer

- [ ] Every letter is the right one for this language, in the order children learn it
- [ ] Sounds in Latin letters are right
- [ ] Each example word is natural, suitable for a child of 5 to 9, and spelled the usual way
- [ ] Stories read naturally aloud
- [ ] Menu words are the ones a child would understand
- [ ] Anything that should not be there is listed

## Questions after a story

A story in `stories.json` may carry `questions`, asked after it has been read. `answer` counts from 0.

```json
"questions": [{"question": "बिल्ली क्या पीती है?", "options": ["पानी", "दूध", "चाय"], "answer": 1}]
```

## Practice steps built from words

By default a lesson gets one step called `puzzle`, picked from whatever the letter's words allow. A `lessonFlow` may name
them instead: `missing_letter`, `find_sound` (needs a voice) and `match_picture` (needs a word with an `imageKey`).
