# Languages, part 2 (content): progress

Prompt: `docs/bolimoli-languages-2-content-prompt.md`. Continue from the first unfinished language.

## How it is built
- The build tool and one source file per language are in the session scratchpad (`lang/build.py`, `lang/src/<id>.txt`). If the scratchpad is gone, the packs in `assets/curriculum` are complete on their own: finished languages need no rebuild.
- Concept list: `docs/review/concepts.tsv` (268 concepts, so a language can drop some).

## Sources
- Letters: Unicode CLDR exemplar characters (`github.com/unicode-org/cldr`, `common/main/<lang>.xml`; Manipuri `mni_Mtei.xml`), with the usual primer order.
- Difficulty goals: NIPUN Bharat (Grade 1 sentences of 4–5 words, Grade 2 texts of 8–10 sentences, Grade 3 about 60 words a minute), from a web search on 2026-12-24.

## Decisions
- The `phrases` category is left out: its title means "proverbs" and proverbs are not Grade 1–3 everyday words.
- `difficulty` 1–7 is set by grade, then word length.
- Vowel signs that a language rarely uses (such as ृ) get no family forms.

## Languages

Words and stories are per Grade 1/2/3; minimums are 80 words and 5 stories per grade, reading groups 8/8/6. All content is draft. Review sheets: `docs/review/<id>.md`.

| Language | Letters | Words | Reading | Stories | Shortfalls | Notes |
|---|---|---|---|---|---|---|
| hi | 331 | 86/98/104 | 8/8/6 | 5/5/5 | none |  |
| te | 403 | 87/97/108 | 8/8/6 | 5/5/5 | none |  |
| kn | 403 | 89/98/105 | 8/8/6 | 5/5/5 | none |  |
| ml | 430 | 90/102/108 | 8/8/6 | 5/5/5 | none | chillu letters added as special signs |
| bn | 338 | 88/100/106 | 8/8/6 | 5/5/5 | none |  |
| mr | 370 | 90/103/105 | 8/8/6 | 5/5/5 | none |  |
| gu | 337 | 87/102/105 | 8/8/6 | 5/5/5 | none |  |
| pa | 346 | 88/104/107 | 8/8/6 | 5/5/5 | none |  |
| or | 358 | 87/99/107 | 8/8/6 | 5/5/5 | none |  |
| as | 349 | 87/101/105 | 8/8/6 | 5/5/5 | none | own ৰ ৱ; inherent vowel written "o" |
| ne | 328 | 86/99/108 | 8/8/6 | 5/5/5 | none | own list without ड़ ढ़ ऑ; Bikram Sambat months |
| ur | 493 | 86/103/121 | 8/8/6 | 5/5/5 | none | right to left; vowels are alif plus marks; aspirates with ھ counted as letters; وُ وُو یِ یِی left out as unused; Gregorian months (CLDR) |
| sa | 359 | 85/98/106 | 8/8/6 | 5/5/5 | none | no schwa deletion; lunar months; story grammar most needs checking |
| kok | 337 | 85/90/102 | 8/8/7 | 5/5/5 | none | includes ळ; low confidence |
| mai | 328 | 85/99/106 | 8/8/6 | 5/5/5 | none | low confidence |
| sd | 539 | 83/95/110 | 8/8/6 | 5/5/5 | none | right to left, Perso-Arabic; low confidence |
| sat | 156 | 82/81/81 | 8/8/6 | 5/5/5 | none | story grammar and labels unchecked |
| mni | 183 | 82/82/81 | 8/8/6 | 5/5/5 | none | lonsum finals; story grammar and labels unchecked |
| ks | 656 | 83/90/123 | 8/8/6 | 5/5/5 | none | right to left; story grammar and labels unchecked |
| brx | 324 | 81/81/84 | 8/8/6 | 5/5/5 | none | story grammar and labels unchecked |
| doi | 335 | 86/95/98 | 8/8/6 | 5/5/5 | none | story grammar and labels unchecked; most words could not be checked against a source |

Tamil (ta) top-up: vocabulary, 14 stories, 7 reading groups, 9 long quiz words; vowel-series groups marked Grade 2; months and proverbs marked Grade 3. No shortfalls.

Public sources used to check words for the five languages the writer knows least (2026-12-24): Santali, Manipuri, Kashmiri from English Wiktionary extracts at https://kaikki.org/dictionary/ ; Bodo and Dogri from Wikimedia Incubator (https://incubator.wikimedia.org, Wt/brx, Wp/dgo) and English Wiktionary; day and month names from CLDR. Words not found are listed at the top of each review sheet. A native speaker is needed before release.

44 stories were added later for these five (2026-12-24) to reach 5 per grade. They reuse the sentence patterns of the earlier stories, have not been checked against any source, and each review sheet lists them to be checked first.

## Cannot be expressed without logic changes
- The app treats all Tamil stories as approved (`LanguageContent.storyReviewStatus`), so the new Tamil stories show no draft notice.

## Test changes made because old tests pinned placeholder data
- `PackJsonParserTest`: expected letter counts.
- `PackExerciseContentTest`: a pack now has many categories and stories; the test checks all words and titles come from the pack.
- `LanguagePackFilesTest.theMinimumsAreReallyChecked`: blanks Hindi sound spellings itself instead of relying on them being empty.
- `PackValidatorTest.allBundledLanguagePacksAreAvailableByDefault`: the expected list is now all 22 languages.
- `OldProgressTest.progressOfTodaysPacksIsUntouched`: a word can now appear both with and without a category, so it looks for the one without.

## Checks

- Unit tests must be run with `--rerun`; after a change to asset files only, Gradle can reuse old results.
- The unit tests do not run the app's own `PackValidator` on the bundled packs. A wrong category id passed every test and crashed the app. All 22 packs were then checked with a temporary test that loads each through the app's loader. A permanent test of this kind is recommended.

## On-screen checks (2026-12-24)

Done on a headless emulator (540x1200):

- All 22 languages: learning path opened; a vowel lesson's first screen (for Urdu, the vowel screen and lesson); no crashes. Screenshots looked at for most, not every one.
- Urdu, Santali, Manipuri: consonants, one family, reading practice, vocabulary, animals, stories, a Grade 3 story, quiz, menu and language picker; no crashes. A sample of these screenshots was looked at.
- Hindi and Bengali: most of these screens were opened earlier, before later content changes.
- Fixed from the checks: two Manipuri sign tiles were blank; Manipuri signs now sit on the carrier letter ꯑ. As a result the ꯑ꯬ and ꯑ꯭ tiles have no example word.
- Seen and left: Bengali, Assamese and Odia signs show on a dotted circle, and the top of the Bengali candrabindu is slightly clipped. A carrier letter would leave them with no example words.

## Letters still without a word that starts with them

The prompt asks for a starting word for every letter that can start a word. Many letters without one cannot start a word, but some can, so this is not complete. Known gaps are largest in Bodo (for example क, च), Kashmiri, Manipuri, Santali and Sindhi. Each affected letter is marked `containsOnly` in that language's `units.json`.

Not done, to be checked by hand (the walkthrough was stopped at the owner's request):

- A vowel lesson played from start to finish, in any language.
- A look at every captured screenshot, and the full set of screens for Hindi and Bengali on the final build.

## Voice and speech recognition on the test device (network off)

- Offline voice installed: Hindi, Kannada, Malayalam, Tamil, Telugu.
- The speech engine reports all 22 languages as available, but the other 17 had no offline voice. Whether they actually speak was not tested.
- Speech recognition: not determined. The support query failed with error 14 (cannot check support).
