You are writing the learning content of the Android app BoliMoli: all 22 official (Eighth Schedule) languages of India, up to the end of Grade 3 reading. This is part 2 of 2: **data files only**. Keep working until all 22 languages are complete.

## Do not stop until everything is done

- Go from each step straight to the next. Do not stop to ask for approval, to offer options, to give a status report, or because the work is long.
- When something is unclear, choose the option that best fits this prompt and the existing code, write the choice in `docs/all-languages-progress.md`, and go on.
- When something fails, find the cause and fix it. If it still fails after three different attempts, write down what you tried, go on with everything that does not depend on it, and come back to it at the end.
- Update `docs/all-languages-progress.md` after every step. If your session ends or your context is cut, read that file and the working files first, then continue from the first unfinished item. Do not start again and do not redo finished work.
- Never finish by cutting corners: no skipped or weakened tests, no placeholder text, no made-up content, no item marked done that was not checked.
- Stop early only if going on would need something you must not do: commit, push, delete the user's work, spend money, or use an account. Even then, finish everything else first.
- You are done only when all 22 languages are written, listed in `index.json`, have a review sheet, and pass every test and on-screen check below. An honest `shortfalls` entry counts as complete; an empty section does not. An item you could not fix after coming back to it must be listed as unfinished in the report, with the reason. Before your final report, go through this prompt from top to bottom and check each item against the real files. If anything is missing, do it, then check again.

## Before you start

Part 1, `docs/bolimoli-languages-1-architecture-prompt.md`, must be finished. Check that `app/src/main/assets/curriculum/index.json` exists and all tests pass. If not, complete part 1 first by following that prompt, then continue here.

Read `docs/language-pack-contract.md` for the file format. It wins over this prompt if they differ. It also has the script names, the `shortfalls` keys and the rule for `concept` keys, and says that a Manipuri final letter is a `SYLLABLE` with a `base` and no `vowel`.

Once part 1 is finished, **do not change Kotlin**, except Tamil's own content data (see "Tamil"). If the format cannot express something a language needs, write it in the progress file and go on with the rest.

## Goal

Five languages exist: `ta hi te kn ml`. Expand them, and add the other 17.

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

"Grade 3" means reading and speaking the language. Do not add maths, science or grammar lessons.

Use the goals of India's Foundational Stage curriculum (NCF-FS 2022), the NIPUN Bharat goals for Grades 1 to 3, and state or NCERT reading outcomes to set the *difficulty*. Look them up; do not rely on memory. **Write all content yourself. Never copy text, stories or exercises from a textbook.** Traditional folk tales may be retold in your own words.

## Minimum per language

| Section | Grade 1 | Grade 2 | Grade 3 |
|---|---|---|---|
| Letters | Every vowel, special sign and consonant, and each consonant's vowel-sign forms | – | – |
| Reading practice | 8 groups: letters, then 2- and 3-letter words without signs | 8 groups: one or two vowel signs each | 6 groups: joined and doubled letters, longer words, look-alike sounds |
| Vocabulary | 80 words | 80 words | 80 words |
| Stories | 5 stories of 4–6 sentences, 3–5 words each | 5 stories of 6–10 sentences, 5–8 words each | 5 stories of 10–15 sentences, 7–12 words each |

Spread the words over quiz levels 1 to 7 (`difficulty`), at least 10 per level, easy to hard. "Your own text" needs no content.

## Rules for each kind of content

**Letters**
- Take each letter list from a published primer or the Unicode/CLDR data for that language, and name the source in the progress file. Check the five existing lists too.
- Do not copy the Hindi list into other Devanagari languages. Marathi and Konkani have ळ, for example.
- Every letter and syllable has a transliteration that shows its sound.
- Never change or reuse an existing id. Children's saved stars depend on them.
- Do not add a helper vowel in front of any letter or sound. `loneConsonantCarrier` stays `null` for every language except Tamil.
- Scripts that do not work like Devanagari:
  - Urdu, Kashmiri, Sindhi: vowels are the vowel letters and marks. A consonant's family is that letter with each vowel. Give its first, middle and last forms in `sampleForms`.
  - Santali: vowels and consonants are separate full letters, so a family is the consonant followed by each vowel.
  - Manipuri: include the final-consonant letters (lonsum) with their parent letter.
  - Leave out any combination the language does not use.

**Vocabulary**
- Write one shared concept list first, about 240 everyday things sorted by grade and category. Every language uses it, because the same `concept` also supplies the meanings shown in other interface languages.
- Replace a concept that does not fit a language; do not force it. `months` holds each language's own months.
- Every letter that can start a word has at least one word starting with it. Mark the others `containsOnly`, with a word that contains them where one exists.

**Stories**
- Write natural sentences in each language, not a word-for-word translation of another language's story. Plots may be reused.
- Use mostly words the child has met by that grade.
- Kind, and suitable for ages 5 to 9, with a mix of names, regions and family types. No religious teaching, politics or brands.

**Labels**
- Fill every key of `labels.json` in the learning language. "Boli & Moli" stays in Latin letters.

**Tamil**
- Tamil keeps all it has and is topped up to the same minimums, where its content lives now: Kotlin data for letters, words and stories, JSON for reading practice. Change data only, not logic.

## Quality

- All new content is `reviewStatus: "draft"`. Never mark anything reviewed, and never claim recordings or stroke data.
- Use only words you are confident are real, common and correctly spelled. A shorter correct list is better than a full list with guesses. If you cannot reach a minimum honestly, record the real count in `shortfalls` and go on to the next section or language.
- Expect Bodo, Dogri, Kashmiri, Manipuri and Santali to be the least certain. Check their words against a published dictionary or primer.
- For each language write `docs/review/<id>.md`: the items you were unsure about first, then every word with its meaning and every story. A native speaker who does not code must be able to use it.

## Order of work

In `docs/all-languages-progress.md`, keep for each language: what is done, counts, sources and shortfalls. Finish one language completely before starting the next.

1. The concept list.
2. Hindi in full, as the model. Check it in the emulator before going on.
3. Telugu, Kannada, Malayalam, and the Tamil top-up.
4. Bengali, Marathi, Gujarati, Punjabi, Odia, Assamese, Nepali, Urdu.
5. Sanskrit, Konkani, Maithili, Sindhi.
6. Dogri, Bodo, Kashmiri, Manipuri, Santali.

For each language: write the files, set `complete: true`, add it to `index.json`, run the pack tests and fix what fails before going on. (The tests fail for a folder that is not listed.) After each step, build and run all tests. Never weaken a test to make content pass.

## Check on screen

In the emulator, for Hindi, Bengali, Urdu, Santali and Manipuri: the path, a vowel lesson from start to finish, a consonant family, reading practice, one vocabulary category, a Grade 3 story, the quiz and the language picker. For every other language: the path and one lesson. Look for empty boxes instead of letters, cut-off text, leftover Tamil or English, and wrong direction.

## When you finish

Do not commit or push. Report in plain words, naming anything unfinished first: counts per language and section, shortfalls, which languages had a voice and speech recognition on the test device, what you did not check, and which languages most need a native reviewer.
