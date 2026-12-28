# BoliMoli tasks

The only task list. Statuses were checked against the code on 2026-12-24 (136 unit tests, all passing).
`[x]` done, `[~]` partly done, `[ ]` not started.

## What is pending, in short

**First:** the [next update](#next-update): the offline speech download button disappearing, and bringing the other 21 languages up to Tamil's depth.

1. **Play Store:** published. Still to do: upload version code 4 and check offline speech from that install.
2. **Native-speaker review** of the content added on 2026-12-28.
3. **Features still to build:** settings, word meanings in stories, spaced repetition, tablet layouts, voice games.

## Next update

Added 2026-12-28, worked on the same day. Konkani, Maithili, Sindhi, Santali, Manipuri, Kashmiri, Bodo and Dogri need a speaker or a checked source for new stories, songs and phrases; their gaps are in `shortfalls` in each `pack.json`. Do A first, then B. Read [language-pack-contract.md](language-pack-contract.md) and [language-status.md](language-status.md) before starting. Paths starting `feature/` or `core/` are under `app/src/main/java/com/openpaperlabs/bolimoli/`.

### A. Offline speech download

**Reported:** In the Parent section, after switching the learning language to Telugu, the screen says offline speech is not available. Switching back to Tamil no longer shows the download button, and no other language shows it either.

**The bundle is not the problem.** `app/release/bolimoli-1.0.1+3.aab` holds all 22 speech packs, Telugu included. Their compressed total is 3.98 GB. Google Play's limit for on-demand and fast-follow packs is 4 GB, so about 20 MB is left ([Play size limits](https://support.google.com/googleplay/android-developer/answer/9859372)). Play calculates the size itself on upload, so only an upload confirms that it fits.

**Cause, confirmed on 2026-12-28** (moto g67 power 5G, version code 3 installed from Play, logs over wireless debugging): **the app asks Google Play too often and Play throttles it.**
- `OtherDownloads` in `feature/speech/SpeechSetting.kt` calls `SpeechPacks.refresh()` for all 22 languages, one request each, and `PackSetting` adds one for the current language. That is 23 requests, repeated on every learning-language change.
- In the log, the first two rounds succeeded. In the third, 9 requests failed, and every request after that failed. Play Store logged `Asset pack start download throttled: com.openpaperlabs.bolimoli`; the app got `AssetPackException -7 ACCESS_DENIED`.
- Each failure sets `PackState.Unavailable`, which has no button. Further switching sends 23 more requests, so it does not recover while the parent keeps switching.

The merged release manifest and the bundles are fine.

**Faults in the code, whatever the cause**
1. `feature/speech/SpeechSetting.kt`, `PackSetting`: `Unavailable` and `Checking` have no button and no retry. One failed request hides the download until the screen is opened again.
2. `core/speech/SpeechPacks.kt`, `update()`: every unrecognised status, including "unknown", becomes `Unavailable`.
3. `SpeechPacks.refresh()`: if Play's answer does not include the pack, the state stays `Checking` for good.
4. `SpeechSetting` shows either the pack download or the phone's "Download speech data" button, never both. For languages other than Hindi, a parent cannot ask the phone for its own speech data when the pack is unavailable.
5. `core/speech/OnDeviceSpeech.kt`, `check()`: a later failed check can turn `Installed` back into `Missing`, which changes which button is shown.
6. The `ui_pack_*` texts are English only (`translatable="false"`).

- [~] **Stop flooding Play (the main fix).**
  - `OtherDownloads` must not call Play at all: find installed languages with `SpeechPacks.modelDir()` (`getPackLocation`, which is local).
  - Ask Play only about the language on screen, one request, and keep the answer: do not ask again on each visit or language switch when it is already known.
  - Never loop over `SpeechPacks.LANGUAGES` with a request each.
  - A throttled or failed request must not overwrite a known state with `Unavailable`.
  - Test: switching among all 22 languages several times sends at most one request per language, and no throttle line appears in `adb logcat`. *Code done. Not yet checked with logcat on a Play install.*
- [x] **The download button must never disappear** for a language that is not downloaded, on a phone that can run the model. When Play cannot deliver, keep the button (or show "Try again"), say why in plain words, and ask Play again when it is pressed. *Done; state logic is unit-tested.*
- [x] When the pack is unavailable and the phone has its own offline speech for the language, also offer "Download speech data".
- [x] Fix faults 2, 3 and 5. Treat `ACCESS_DENIED` and network errors as passing failures that keep the button.
- [ ] Telugu needs no new pack. Check that its download, install, offline listening and delete work from a Play install. Then check Tamil, Hindi and one right-to-left language the same way. *Needs version code 4 on Play.*
- [x] Put the state-to-button choice in a plain function with unit tests: every state has an expected button, and switching languages back and forth does not change it.
- [ ] **Test without a full release:** build the bundle, then `bundletool build-apks --local-testing` and `bundletool install-apks`. Confirm the real behaviour on the Play internal testing track. *Not run.*
- [x] Make a release build fail if any of the 22 packs is missing from `speech-packs/` (they are not in Git; `sh tools/fetch-speech.sh all` fetches them).
- [~] Raise `versionCode` for the next upload. Keep all 22 packs on-demand, and report the compressed total. Do not add the INTERNET permission. *Raised to 4. The new bundle is not built or uploaded.*

**Done when:** From a Play install, every one of the 22 languages shows a download button until it is downloaded, the button survives any order of language switching and a failed request, and Telugu works in airplane mode after its download.

### B. Bring the other languages up to Tamil's depth

| Content | Tamil | Other 21 languages |
|---|---|---|
| Reading practice words | 727, in 4 sections and 24 groups | 70 to 115, in 1 section and 22 or 23 groups |
| Stories | 19 | 15 |
| Songs | 13 | 3 to 12 |
| Everyday phrases | 24 | 10 to 24 |
| Tracing with guides | அ, ஆ, க | none |

Story length by grade is already about the same. The quiz word list is not behind: others have 244 to 310 words, Tamil's dictionary has about 156. Letter counts differ because the scripts differ, so they are not a gap. These are counts only; the quality of the text was not compared.

Songs per language: te, kn, ml 12; hi, mr, ur 11; bn, pa, ne 10; gu 9; as, mai, doi 8; or, sa 7; kok 6; brx, sd 5; sat, mni 4; ks 3.

Phrases below 24: kok, sd 23; doi 22; mni 18; brx 16; ks 13; sat 10.

Order: te, hi, kn, ml, then bn, mr, gu, pa, or, as, ne, ur, sa, kok, mai, then sd, sat, mni, ks, brx, doi.

- [~] **Reading practice** (the biggest gap): match Tamil's structure and size. Use sections like Tamil's (joined or conjunct groups, vowel-sign groups, short words, longer words), adapted to each script, with about 700 words. Only real words, using only the letters and signs that group teaches or earlier ones. *13 larger languages have 817 to 999 words; Sindhi, Kashmiri, Manipuri and Santali have 720, the new ones from Wikipedia (CC BY-SA, unchecked). Dogri 578 and Bodo 456 have no Wikipedia. Built from words already in each pack; sections are by grade, then longer words.*
- [~] **Stories:** 4 more per language, to reach 19, with the same split by grade as Tamil. *13 languages have 19. The other 8 stay at 15.*
- [~] **Songs:** up to 13 per language. New lyrics are original; do not copy existing songs. Every letter should be in a song (gaps are listed in `docs/language-status.md`). *13 languages have 13. The other 8 are unchanged.*
- [~] **Phrases:** up to 24, in the same 5 groups. *13 languages have 24. The other 8 are unchanged.*
- [x] Extend `PackMinimums` and the tests so these targets are enforced, and use `shortfalls` where a target cannot be met honestly.

Rules for this work:

- All new content is a draft: keep `reviewStatus: draft`, and add it to `docs/review/<id>.md` for a native reviewer.
- Never change or reuse a saved id.
- Do not make up words. For Santali, Kashmiri, Bodo, Manipuri, Dogri, Konkani, Sindhi and Maithili, check words against the sources in `docs/language-status.md`, and record a shortfall rather than guess.
- No invented recordings or stroke orders. Tracing guides for other scripts are out of scope until a native reviewer can check stroke order.
- One commit per language. Unit tests pass after each. Update the counts in `docs/language-status.md`.

### C. Kili speaks the interface language

- [~] When Kili is not helping to read what is on the screen (praise, encouragement, greetings, instructions), she speaks the interface language, and her speech bubbles are in the interface language.
- [x] When she helps with reading (the letter, word or sentence to be read), she speaks the learning language. *Praise now uses the interface voice and text. Not yet heard on a phone; a phone without a voice for the interface language shows the bubble and stays silent.*

### D. Interface language stays English on a Play install

- [~] A Play bundle installed only the phone's own languages, so picking another interface language changed nothing. Language splitting is turned off in `app/build.gradle.kts`. *Fixed in code; to check on the test copy, then upload version code 4 for the Play app.*

## 1. Before the Play Store upload

### Build and signing
- [x] Application id and package are `com.openpaperlabs.bolimoli`
- [x] APK, AAB and keystore files are git-ignored
- [x] Release signing with an upload key (the bundle is signed in Android Studio; `build.gradle.kts` still names the debug key). *Done, as reported by the owner on 2026-12-28.*
- [ ] Decide on code shrinking (R8). It is not turned on in `app/build.gradle.kts`, although `keepRules/rules.keep` exists and an earlier release test was recorded as "R8 on"
- [ ] Build a new signed AAB and test it on a phone. `app/release/app-release.aab` is from 2026-12-21, before the 22 languages, songs and phrases
- [ ] Raise `versionCode` for each upload (now 4, version 1.0.1) and write down the rule
- [~] `minSdk` lowered from 33 to 29 (Android 10). Lint, unit tests and build pass; not yet run on an Android 10, 11 or 12 device or emulator. On those, the phone's own offline speech is not used (it needs Android 13): offline speech comes from the language packs, and a phone that cannot run them checks speech online
- [ ] Review `allowBackup="true"` for children's profile data

### Store page
- [x] App name BoliMoli, launcher icon
- [x] 512 px icon, 1024 x 500 feature graphic and five phone screenshots, in [store/](store/). The screenshots are from a debug build on an emulator
- [ ] Tablet screenshots (the app has no tablet layout yet)
- [x] Store listing in [store/listing.md](store/listing.md) and contact email, published on Google Play. *Done, as reported by the owner on 2026-12-28.*

### Policy
- [x] Privacy policy published at <https://gijoe707.github.io/Privacy-Policies/bolimoli/index.html> (updated 28 December 2026)
- [x] Data safety form, and target audience and Families declarations. *Done, as reported by the owner on 2026-12-28.*
- [x] Publishing without a parental gate. *Done, as reported by the owner on 2026-12-28.*
- [x] Music licence: the background track is under the open CC BY-SA 3.0 licence and is credited on the Licences screen. *Done, as reported by the owner on 2026-12-28.*
- [ ] Check that the Licences screen lists every library and asset
- [x] Developer account "OpenPaper Labs". *Done, as reported by the owner on 2026-12-28.*

### First run and errors
- [x] Microphone permission: onboarding explains it before the system prompt and offers "Not now"; a refusal shows a message and "I said it!" still works
- [x] Offline speech data: onboarding and the Parent page always show "Download speech data", which forces a new request even if the phone says the data is installed or a download is stuck
- [~] Missing voice: the app shows a note, leaves out the listening step and never uses another language's voice. It does not yet help the parent install the voice
- [ ] Missing speech recognition: tell the parent and point to "I said it!"

### Final checks
- [x] Unit tests pass
- [ ] Low-end phone and tablet, portrait and landscape
- [ ] Fresh install, update from an older build, rotation, app killed in the background
- [ ] Every screen in airplane mode
- [ ] Internal or closed testing track first

## 2. Faults and gaps found in the code

- [x] The streak starts again at 1 after a missed day
- [x] Both recognizers use the on-device recognizer and request its language model, falling back to the default one (`OnDeviceSpeech`). Still to check on a phone (section 4)
- [x] Daily goal and minutes are saved once per child; values saved per language are merged
- [x] `WavDecoder`, `SoundSiblings` and `AcousticSoundMatcher` have tests (with synthetic sounds, not real voices)

## 3. Native-speaker review

Review and phone checks were reported complete by the owner on 2026-12-28. Content added that day (the `Added 2026-12-28` parts of the review sheets) came after and has not been reviewed.

Counts, doubts and review order are in [language-status.md](language-status.md). Each reviewer gets one file from [review/](review/).

- [x] Letters, words, stories, songs, phrases and labels in all 22 languages. Start with Santali, Kashmiri, Bodo, Manipuri and Dogri
- [x] Interface texts in all 22 languages, including land names and language names
- [x] Tamil teacher: worksheet spellings and groups, teaching order, keywords, word meanings, aytham, tricky words, and whether Kili should say a letter's sound or its name
- [ ] The app shows all Tamil stories as approved (`LanguageContent.storyReviewStatus`), although the newer ones are drafts. Show the draft note for them

## 4. Checks on a real phone

- [x] Try the sound matcher with children's voices and tune it (`TIE_MARGIN`, `STAND_OUT_RATIO`, `MIN_VOICED_FRACTION`), including unvoiced consonants
- [x] Short and long vowels sound alike to the matcher: add a length check or accept both
- [x] Listen to every single Tamil letter in the phone's voice
- [x] Listen to the song chant and the everyday phrases; add `say` where the voice is wrong
- [x] Speech recognition with the network off, in each language
- [x] Kili: touching her pauses and resumes the microphone, and she runs smoothly on a slow phone
- [x] A vowel lesson from start to finish in the non-Tamil languages; all main screens in Hindi and Bengali on the final build
- [x] Home path at 200% text size and on a tablet
- [x] Touch-key size and layout of the reading practice

## 5. Features to build

### Learning
- [~] Learning path: finished stops turn green and the first unfinished one bounces. **Decide** whether a locked path is still wanted; free jumping stays either way
- [ ] Tap a word in a story or in your own text to see its meaning. Reading resumes afterwards, and unknown words show a gentle card
- [ ] Spaced repetition: keep the letters and words a child misses and bring them back (Room)
- [ ] Real accuracy per letter. The parent page uses fixed values now
- [ ] Guided tracing shapes. Only அ, ஆ and க have them; stroke order needs a native check
- [ ] Fuller lessons: say-and-act, blend, find the sound, recall; more exercise types (build a word, missing letter, match picture)
- [ ] "Listen first, then you read" for stories; comprehension questions
- [ ] Keyword, picture and short action for every letter
- [ ] Voice prompts for instructions, for children who cannot read yet
- [ ] After two misses, say the word and move on. Check what reading does today
- [ ] Recorded native-speaker audio for letters, words and songs. No recordings exist yet
- [ ] Voice games in the five lands: wake the animal, hold a note, echo Kili, join letters
- [ ] Move Tamil letters, words and stories from Kotlin to JSON like the other 21 languages

### Child and parent
- [x] Onboarding: welcome, interface and learning language, child's name, daily goal, microphone
- [ ] Settings page: speech speed, sounds, animations, haptics, offline mode, delete data
- [ ] Rewards: streak and daily goal on the finish page, stickers, avatar items, weekly chest. No purchases
- [ ] Privacy page showing what is stored
- [ ] Name the learning language in the shared report

### Look and accessibility
- [~] Text styles: many screens still set their own text size
- [ ] Drawer, dialogs and language picker in the app's own style
- [ ] Section ribbons on the letter pages
- [ ] Icon next to green and yellow words, so colour is not the only sign
- [ ] Kili and confetti should follow the phone's reduced-motion setting
- [ ] Replace the remaining emoji used as icons
- [ ] Sound effects for correct, try again and finished; they follow the mute setting
- [ ] Draw Boli and Moli; choose their animals and confirm Kili's role
- [ ] Bundled fonts for scripts other than Tamil and Latin, where a phone shows them badly
- [ ] Bengali, Assamese and Odia vowel signs show on a dotted circle; the top of the Bengali candrabindu is slightly cut
- [ ] Accessibility pass: TalkBack, contrast, 56 dp targets, large text, right to left
- [ ] Tablet and landscape layouts

## 6. Later

- **Content:** Grantha letters, Grade 4 stories, sentence building, whole-word handwriting, festival packs, tricky words
- **Learning:** mini-games, daily challenge, badges, adaptive difficulty, grade per child, placement check
- **Parents and teachers:** class mode, progress export and import by file, PDF report and worksheets, weekly summary, reminders, screen-time reminder
- **Reach:** website, widget, store listings in more languages, promo video. Feedback and rating links only if the Families policy allows them
- **Optional, only if the user turns it on:** backup, downloadable packs, cloud speech
- **Code:** ViewModels, Navigation Compose, Room and DataStore, lessons that survive the app being killed, speech and audio provider interfaces, dependency injection, modules, removing unused code such as `DailyUsageStat`
- **Quality:** build and tests on every push (CI), Compose UI and screenshot tests, lint rules, previews, speech tests with recorded samples, baseline profile, battery use, app size

## 7. Decisions

### Settled
- Every feature works offline. Anything online is optional and off until the user turns it on. No INTERNET permission
- No PIN and no parental gate. No ads, purchases, analytics, trackers or crash reporting
- Free jumping to any activity always stays available
- One app with all languages bundled. Interface language and learning language are independent
- A child is never told "wrong". "I said it!" always counts as finished, with at most 2 stars
- Developer name OpenPaper Labs, `openpaperlabs.app`. "Boli & Moli" stays in Latin letters, because போலி means "fake" in Tamil
- One daily goal per child, shared by all languages. The streak starts again after one missed day, with no grace day
- Saved ids are never changed or reused
- Content is a draft until a native reviewer approves it. Recordings and stroke orders are never made up

### Open
- [ ] Locked path: still wanted? If so, does free jumping also unlock its stops?
- [ ] Indian or Sri Lankan Tamil voice
- [ ] Who records and approves audio and pictures
- [ ] Target age range (content is written for 5 to 9), and any school standard to follow
- [ ] How exact tracing must be
- [ ] Confirm the app stays free

## 8. Completed

- [x] Tamil: 247 letters with lessons (listen, read, trace, speak), grouped reading practice, words, stories and quiz
- [x] All 22 scheduled languages with letters, families, words, reading practice, 15 or more stories each, songs and phrases (drafts)
- [x] Languages as data: JSON packs, parser, validator and tests that load all 22 packs
- [x] Interface in English and 22 languages, chosen separately and remembered; texts moved to string resources; tests check that none is missing or still English
- [x] Letter Songs and Everyday Talk
- [x] Word meanings shown in the interface language where both languages have the word
- [x] Hands-free read-along with word colours, step-by-step help, own text and the letter review
- [x] Sound matcher for single letters, with word recognition and "I said it!" as fallbacks
- [x] Right-to-left layout and text for Urdu, Kashmiri and Sindhi
- [x] Child profiles, with progress saved per child and language and old progress kept
- [x] Every activity saves stars, finished marks and time
- [x] Home path with the five lands, daily goal, streak, green finished stops and a bounce on the next one
- [x] Parent page: goals, weekly chart, weak sounds, letter map, profiles, shared report
- [x] Kili as helper, with cheers; confetti at the end of a lesson
- [x] Visual design: contrast, fewer colours, icons, bundled Tamil and Latin fonts, one back button, overlap fix on the home path
- [x] Project, package and app renamed to BoliMoli
- [x] "Create profile" crash fixed
