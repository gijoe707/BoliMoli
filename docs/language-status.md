# Language status

What each language has, how sure we are of it, and what a reviewer should look at first. Last updated 2026-12-28.

**Everything is an AI draft that no native speaker has approved**, except the Tamil song lyrics, which came from the app's owner. Every `pack.json` says `draft`. Full texts and doubts are in `review/<id>.md`, written for reviewers who do not code.

## Review first

1. **Santali, Kashmiri, Bodo, Manipuri, Dogri.** Least certain. Story grammar and labels were not checked. 44 stories added on 2026-12-24 to reach 5 per grade were not checked against any source.
2. **Konkani, Sindhi, Maithili** (low confidence) and **Sanskrit** (story grammar).
3. The other languages, including Tamil's newer words and stories.

The six onboarding texts added on 2026-12-24 (`strings_onboarding.xml`) are also AI drafts in all 22 languages.

## Content

Words and stories are per Grade 1/2/3. The minimums are in [language-pack-contract.md](language-pack-contract.md#minimum-content). All 22 packs meet them, except that Konkani, Maithili, Sindhi, Santali, Manipuri, Kashmiri, Bodo and Dogri record `shortfalls` for reading words (where under 700), stories, songs and phrases. Those eight were given no new sentences, because their words and grammar could not be checked.

| Language | Letters | Words | Reading groups | Stories | Songs | Phrases | Notes |
|---|---|---|---|---|---|---|---|
| Tamil (ta) | 247 | minimums met | minimums met | minimums met | 13 | 24 | Letters, words and stories are in Kotlin |
| Hindi (hi) | 331 | 86/98/104 | 8/8/13 (820 words) | 6/7/6 | 13 | 24 | |
| Telugu (te) | 403 | 87/97/108 | 8/8/13 (890 words) | 6/7/6 | 13 | 24 | |
| Kannada (kn) | 403 | 89/98/105 | 8/8/16 (901 words) | 6/7/6 | 13 | 24 | |
| Malayalam (ml) | 430 | 90/102/108 | 8/8/17 (939 words) | 6/7/6 | 13 | 24 | Chillu letters are special signs |
| Bengali (bn) | 338 | 88/100/106 | 8/8/15 (861 words) | 6/7/6 | 13 | 24 | |
| Marathi (mr) | 370 | 90/103/105 | 8/8/18 (970 words) | 6/7/6 | 13 | 24 | |
| Gujarati (gu) | 337 | 87/102/105 | 8/8/18 (967 words) | 6/7/6 | 13 | 24 | |
| Punjabi (pa) | 346 | 88/104/107 | 8/8/14 (819 words) | 6/7/6 | 13 | 24 | |
| Odia (or) | 358 | 87/99/107 | 8/8/16 (868 words) | 6/7/6 | 13 | 24 | |
| Assamese (as) | 349 | 87/101/105 | 8/8/17 (914 words) | 6/7/6 | 13 | 24 | Own ৰ ৱ; inherent vowel written "o" |
| Nepali (ne) | 328 | 86/99/108 | 8/8/18 (950 words) | 6/7/6 | 13 | 24 | Without ड़ ढ़ ऑ; Bikram Sambat months |
| Urdu (ur) | 493 | 86/103/121 | 8/8/9 (817 words) | 6/7/6 | 13 | 24 | Right to left; vowels are alif plus marks; ھ aspirates count as letters; وُ وُو یِ یِی left out as unused |
| Sanskrit (sa) | 359 | 85/98/106 | 8/8/18 (999 words) | 6/7/6 | 13 | 24 | No schwa deletion; lunar months |
| Konkani (kok) | 337 | 85/90/102 | 8/8/14 (840 words) | 5/5/5 | 6 | 23 | Includes ळ |
| Maithili (mai) | 328 | 85/99/106 | 8/8/12 (759 words) | 5/5/5 | 8 | 24 | |
| Sindhi (sd) | 539 | 83/95/110 | 8/8/10 (696 words) | 5/5/5 | 5 | 23 | Right to left, Perso-Arabic |
| Santali (sat) | 156 | 82/81/81 | 8/8/7 (387 words) | 5/5/5 | 4 | 10 | |
| Manipuri (mni) | 183 | 82/82/81 | 8/8/7 (468 words) | 5/5/5 | 4 | 18 | Lonsum finals; signs sit on the carrier ꯑ |
| Kashmiri (ks) | 656 | 83/90/123 | 8/8/7 (533 words) | 5/5/5 | 3 | 13 | Right to left |
| Bodo (brx) | 324 | 81/81/84 | 8/8/7 (456 words) | 5/5/5 | 5 | 16 | |
| Dogri (doi) | 335 | 86/95/98 | 8/8/9 (578 words) | 5/5/5 | 8 | 22 | Most words could not be checked against a source |

## Known gaps

- **Letters without a song:** Santali ᱮ ᱳ; Manipuri ꯑꯥ ꯑꯦ ꯑꯣ ꯑꯧ; Kashmiri اِ اِی اُ اوٗ اےٚ اے اۆ او اۄ ٲ إ اٟ.
- **Letters only in a recap song:** ta ஔ; hi ऋ; te ఋ ఔ; kn ಋ ಔ; ml ഋ ഔ; bn ঋ ঔ; mr ऋ औ; gu ઋ ઐ ઔ; pa ਔ; or ଈ ଊ ଋ ଐ ଔ; as ঊ ঋ ঐ ঔ; ne ऋ औ; sa ई ऊ ऋ ऐ औ; kok अ ई ऋ ऐ ओ औ; mai ऋ ऐ ओ औ; sd اِي اُو اي اَي او اَو; brx इ ई उ ऊ ऐ औ; doi ई ऋ ऐ औ.
- **Letters without a word that starts with them** are marked `containsOnly` in `units.json`. Some of them can start a word, so the marks are not final. The gaps are largest in Bodo (for example क, च), Kashmiri, Manipuri, Santali and Sindhi.
- **Manipuri** ꯑ꯬ and ꯑ꯭ have no example word.
- **No recordings and no stroke data** in any pack. Only Tamil அ, ஆ and க have guided tracing, in Kotlin.

## Interface texts

English is the source. All 22 languages have every text, as AI drafts. `InterfaceLanguageTest` fails when a text is missing or still English. Check these first: language names in Dogri, Sanskrit, Manipuri, Santali, Kashmiri and Bodo (`strings_languages.xml`), and land names in Odia and Assamese (`strings_lands.xml`).

## Checked on screen (emulator, 2026-12-24)

- All 22: learning path and the first screen of a vowel lesson (for Urdu the whole lesson), no crashes.
- Urdu, Santali, Manipuri: consonants, a family, reading practice, vocabulary, stories, quiz, menu and picker.
- Not done: a full vowel lesson in most languages, every screenshot, and the full set of screens for Hindi and Bengali on the final content.

Voices on the test device with the network off: only Hindi, Kannada, Malayalam, Tamil and Telugu were installed. The speech engine lists all 22 languages, but the other 17 were not heard. Speech recognition support could not be determined (error 14).

## Sources and content decisions

- **Letters:** Unicode CLDR exemplar characters (`github.com/unicode-org/cldr`, `common/main/<lang>.xml`; Manipuri `mni_Mtei.xml`), in the usual primer order. Signs a language rarely uses, such as ृ, get no family forms.
- **Difficulty:** NIPUN Bharat goals. Grade 1 sentences of 4 to 5 words, Grade 2 texts of 8 to 10 sentences, Grade 3 about 60 words a minute.
- **Word checks:** Santali, Manipuri and Kashmiri against English Wiktionary extracts (kaikki.org); Bodo and Dogri against Wikimedia Incubator and English Wiktionary; day and month names from CLDR. Words not found are at the top of each review sheet.
- **Shared word list:** `review/concepts.tsv`. A language may drop a concept that does not fit. The category `phrases` (its title means "proverbs") is not used in the 21 JSON packs.
- **Quiz level** (`difficulty`) follows grade, then word length.
- The tool that built the packs is not in the project. The packs are complete without it.
