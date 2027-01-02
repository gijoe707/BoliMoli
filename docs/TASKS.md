# BoliMoli tasks

The only task list. Statuses were checked against the code on 2026-12-24 (136 unit tests, all passing).
`[x]` done, `[~]` partly done, `[ ]` not started.

## What is pending, in short

**First:** the [next update](#next-update): the offline speech download button disappearing, and bringing the other 21 languages up to Tamil's depth.

1. **Play Store:** published. Version code 6 (1.1.0, with BoliMoli Plus, photo reading and My Shelf) released to internal testing on 2027-01-02. Still to do: check it and offline speech from that install, then promote to production.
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
- [~] Raise `versionCode` for the next upload. Keep all 22 packs on-demand, and report the compressed total. Do not add the INTERNET permission. *Raised to 4. Uploaded 2026-12-29 as a draft on internal testing with `./gradlew publishReleaseBundle`; not yet released.*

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

- [~] A Play bundle installed only the phone's own languages, so picking another interface language changed nothing. Language splitting is turned off in `app/build.gradle.kts`. *Fixed in code; to check on the test copy, version code 4 is a draft on internal testing, not yet released.*

## 1. Before the Play Store upload

### Build and signing
- [x] Application id and package are `com.openpaperlabs.bolimoli`
- [x] APK, AAB and keystore files are git-ignored
- [x] Release signing with an upload key (`build.gradle.kts` uses the upload key when its passwords are in `~/.gradle/gradle.properties`). *Done, as reported by the owner on 2026-12-28.*
- [x] Decide on code shrinking (R8). It is not turned on in `app/build.gradle.kts`, although `keepRules/rules.keep` exists and an earlier release test was recorded as "R8 on"
  - *R8 and resource shrinking on, narrow keep rules. Checked on a phone: onboarding, Hindi home, vowel list and a lesson. The first run crashed (WorkDatabase constructor removed), now kept by a rule. Not checked: offline speech models under R8, which need a Play (or bundletool) install with asset packs.*
- [~] Build a new signed AAB and test it on a phone. *Built and uploaded 2026-12-29 (version code 4, 4.09 GB); not yet tested from Play.*
- [x] Raise `versionCode` for each upload (now 5, version 1.0.2) and write down the rule
  - *The rule is a comment beside it in app/build.gradle.kts; raise the number at upload time.*
- [x] `minSdk` stays 33 (Android 13). *Owner's decision, 2026-12-29.*
- [x] Review `allowBackup="true"` for children's profile data
  - *Kept on, so progress survives a new phone. Speech models and test recordings are excluded.*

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
- [x] Check that the Licences screen lists every library and asset
  - *Libraries added; music, fonts, speech and word lists were already there.*
- [x] Developer account "OpenPaper Labs". *Done, as reported by the owner on 2026-12-28.*

### First run and errors
- [x] Microphone permission: onboarding explains it before the system prompt and offers "Not now"; a refusal shows a message and "I said it!" still works
- [x] Offline speech data: onboarding and the Parent page always show "Download speech data", which forces a new request even if the phone says the data is installed or a download is stuck
- [x] Missing voice: the app shows a note, leaves out the listening step and never uses another language's voice. It does not yet help the parent install the voice
  - *2027-01-02: the note now opens the phone's voice download (or speech settings). Not tried on a phone that lacks a voice.*
- [x] Missing speech recognition: tell the parent and point to "I said it!"
  - *Every listener shows ui_speech_unavailable, which points to the I said it! button. Checked in code only.*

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
- [x] The app shows all Tamil stories as approved (`LanguageContent.storyReviewStatus`), although the newer ones are drafts. Show the draft note for them
  - *Each story now has its own status; drafts carry the draft note.*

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
- [x] Tap a word in a story or in your own text to see its meaning. Reading resumes afterwards, and unknown words show a gentle card
  - *The word dialog shows the meaning, or says the word is not known yet; the story resumes on close. Only words as a pack lists them are found, so words with endings show the second message.*
- [x] Spaced repetition: keep the letters and words a child misses and bring them back (Room)
  - *Missed letters and quiz words come back after 1, 3, 7 and 21 days: a practise-again button on the home page, and due words asked first in the quiz. Kept in the existing per-child storage, not Room. Words missed in stories are not tracked.*
- [x] Real accuracy per letter. The parent page uses fixed values now
  - *Done 2027-01-01 (see section 9).*
- [~] Guided tracing shapes. Only அ, ஆ and க have them; stroke order needs a native check
  - *Blocked: the three shapes in stroke-guides.json are rough coordinates that do not follow the letters, so they stay undrawn until a native reviewer gives the shapes and stroke order.*
- [x] Fuller lessons: say-and-act, blend, find the sound, recall; more exercise types (build a word, missing letter, match picture)
  - *Done: missing letter, first sound and match the picture, one per lesson. Match the picture only appears where words have drawings (Tamil today). Translations are drafts; not seen on a phone.*
  - *Added 2027-01-02: blend, build a word, recall and say-and-act join the rotating puzzle step, one per lesson. Translations are drafts.*
- [x] "Listen first, then you read" for stories; comprehension questions
  - *Done: each story page is read to the child first (a setting turns it off), and stories can carry questions. Questions are drafts for 6 Tamil and 5 Hindi stories and need a native check; the other languages have none. Not seen on a phone.*
- [ ] Keyword, picture and short action for every letter
- [~] Voice prompts for instructions, for children who cannot read yet
  - *Lessons have a speaker button that reads the instruction in the app's language. A phone voice may skip letters of another script, nothing is read automatically, and other screens have no button. Not heard on a phone.*
- [x] After two misses, say the word and move on. Check what reading does today
  - *Reading kept the child on the word for ever. Now the app says it after the second miss and moves on; the word stays yellow.*
- [ ] Recorded native-speaker audio for letters, words and songs. No recordings exist yet
- [x] Voice games in the five lands: wake the animal, hold a note, echo Kili, join letters
  - *Added 2027-01-02: four games (wake the animal, hold the sound, echo Kili, join the sounds) on the home page and menu. They listen for sound only and never mark an answer wrong. One screen, not one per land.*
- [x] Move Tamil letters, words and stories from Kotlin to JSON like the other 21 languages
  - *See section 10.*

### Child and parent
- [x] Onboarding: welcome, interface and learning language, child's name, daily goal, microphone
- [~] Settings page: speech speed, sounds, animations, haptics, offline mode, delete data
  - *Speed, music, sound effects, animations, vibration and delete-all are on a Settings screen reached from the parent page. No offline-mode switch: the on-device recognizer is already preferred, and refusing the online one needs testing on a phone.*
- [x] Rewards: streak and daily goal on the finish page, stickers, avatar items, weekly chest. No purchases
  - *Done: goal and streak on the finish page, stickers (drawn word pictures) and a weekly chest. Translations are drafts; not seen on a phone.*
  - *Added 2027-01-02: avatar items (bow, flower, cap, glasses, crown), opened by stickers and chosen in the sticker window.*
- [x] Privacy page showing what is stored
  - *A section of the Settings screen. Translations are drafts.*
- [x] Name the learning language in the shared report

### Look and accessibility
- [x] Text styles: many screens still set their own text size
  - *2027-01-02: every size is on one scale (12 to 32, with larger sizes for single letters) and a test keeps it so. Screens still set the size inline rather than through named styles.*
- [~] Drawer, dialogs and language picker in the app's own style
  - *Drawer, menus and dialogs now take the app's surface colours from the theme. Their layout is unchanged; not seen on a phone.*
- [x] Section ribbons on the letter pages
  - *Section titles on the letter pages sit on a ribbon. Not seen on a phone.*
- [x] Icon next to green and yellow words, so colour is not the only sign
  - *A tick on green words, a retry arrow on yellow ones.*
- [x] Kili and confetti should follow the phone's reduced-motion setting
  - *Also covers the entrance animation and read-along burst.*
- [~] Replace the remaining emoji used as icons
  - *The streak flame and the arrow and star inside button texts are gone. Still emoji: category, story and avatar pictures and the star on small chips; they need drawn art.*
- [x] Sound effects for correct, try again and finished; they follow the mute setting
  - *Computed tones, no recordings. They follow the home page mute and a switch in Settings. Not yet heard on a phone.*
- [ ] Draw Boli and Moli; choose their animals and confirm Kili's role
- [ ] Bundled fonts for scripts other than Tamil and Latin, where a phone shows them badly
- [ ] Bengali, Assamese and Odia vowel signs show on a dotted circle; the top of the Bengali candrabindu is slightly cut
- [ ] Accessibility pass: TalkBack, contrast, 56 dp targets, large text, right to left
- [~] Tablet and landscape layouts
  - *Screens are capped at 640 dp and centred, so nothing stretches across a tablet. No two-column layouts. Not seen on a tablet or in landscape.*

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
- No PIN. No ads, analytics, trackers or crash reporting. The one purchase is BoliMoli Plus, behind a grown-up sum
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
- [x] Confirm the app stays free. *2027-01-02: what was free stays free; new features are in BoliMoli Plus.*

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

## 9. Code Audit, Stability & "Posh / Expensive" Polish

Added and deeply expanded 2026-12-31 from an end-to-end audit of existing implemented features. Each task names the concrete issue, exact fix, and verification step. Items are ordered roughly by user impact and risk.

### A. Critical Stability, Correctness & Bug Fixes (Existing Features)

- [x] **CRITICAL — Stop muting `STREAM_ALARM` & force-unmuting user volume** (`core/speech/StreamingSpeechListener.kt`)
  - *Issue:* `muteSystemBeeps()` calls `adjustStreamVolume(AudioManager.STREAM_ALARM, ADJUST_MUTE, 0)` along with `STREAM_NOTIFICATION` and `STREAM_SYSTEM`. If the app crashes, is swiped away, or sits paused while reading, the parent's **wake-up alarm and notifications stay muted**. Worse, `restoreSystemBeeps()` calls `ADJUST_UNMUTE` unconditionally—overriding a phone the parent intentionally silenced. `pause()` also never restores volume.
  - *Fix:* **Never touch `STREAM_ALARM` or `STREAM_NOTIFICATION`.** Remove `adjustStreamVolume` mutation on alarms completely; use `AudioFocusRequest` (ducking/transient exclusive) while listening, and if a specific beep suppression is truly needed on an OEM device, only suppress `STREAM_SYSTEM` after recording its prior mute state (restoring on `pause()`, `stop()`, `onStop()`, and process recovery).
  - *Verify:* Mute phone notifications manually, start and pause/kill Read Aloud mid-session, set an alarm—alarm & user mute settings are never altered.
  - *Done 2027-01-01: no stream volume is changed; audio focus is held while listening. Still to check on a phone: whether the recognizer beeps are now audible.*

- [x] **Fix `ProgressStore` delimiter corruption, 22-file main-thread cold load, zombie XMLs & backward-clock streak bug** (`core/progress/ProgressStore.kt`)
  - *Issue:* (1) `encodeStars()`/`decodeStars()` split on raw `,` and `:` with no escaping—any ID or `ownTextKey` containing `,` or `:` silently drops/corrupts progress. (2) On a fresh profile (before `KEY_GOAL` is saved), `load()` synchronously opens all **22** per-language `SharedPreferences` files on the main thread during Compose composition. (3) `delete()` calls `.clear().apply()` instead of `deleteSharedPreferences()`, leaving 23 zombie empty XML files per deleted child. (4) `touchActive()` checks `today - lastActiveEpochDay <= 1` without checking `>= 0`—if the device clock moves backward by 1 day, the streak artificially increments! (5) `save()` writes two separate prefs files non-atomically.
  - *Fix:* Serialize maps as JSON (`JSONObject`, or URL-encoded fields like `ProfileLogic`); guard migration with a one-time flag and run off the main thread (or skip scanning when no legacy file exists); call `context.deleteSharedPreferences(name)` in `delete()`; fix streak check to `val delta = today - state.lastActiveEpochDay` and only increment when `delta == 1L` (never when `delta < 0L`); add backup-fallback decoding against corrupted prefs.
  - *Verify:* Unit-test IDs with `:` and `,`, negative day deltas (`delta = -1`), and fresh-profile creation with StrictMode disk-read detection.
  - *Done 2027-01-01: ids are escaped, only existing language files are opened, deleted profiles remove their files, and the streak ignores a clock moved back. The two files are still written separately; a loss there costs at most the last change.*

- [x] **Fix `TamilTextSegmenter` misclassifying Grantha `க்ஷ` & deprecated `Locale` constructor** (`core/text/TamilTextSegmenter.kt`)
  - *Issue:* `GRANTHA_CONSONANT_STEMS` includes `"க்ஷ"` (4 UTF-16 code units), but `classifyGrapheme()` only checks `cluster.firstOrNull()?.toString()` (1 char = `"க"`). So `க்ஷ`, `க்ஷா`, `க்ஷி`, etc. are always misclassified as native `UYIRMEI` with base `க்` and vowel `"அ"`. Also uses deprecated `Locale("ta", "IN")`.
  - *Fix:* Match multi-char stems (`ALL_CONSONANT_STEMS.filter { cluster.startsWith(it) }.maxByOrNull { it.length }`) before slicing `signPart`; switch to `Locale.forLanguageTag("ta-IN")`; add unit tests for `க்ஷ`, `க்ஷா`, `க்ஷி`, `க்ஷ்`.
  - *Verify:* Unit tests pass for all Grantha ligatures and vowel signs; mixed Tamil+English phrases remain classified cleanly.
  - *Done 2027-01-01, with unit tests; the segmenter also joins க்ஷ, which the phone splits.*

- [x] **Fix `SpeechRecognizerEngine` running Tamil-specific matching on all 22 languages + constructor side effects** (`core/speech/SpeechRecognizerEngine.kt`)
  - *Issue:* `isLenientSoundMatch()`, `isUnitMatch()`, `acceptedTamilForms()`, and `isSingleSoundToken()` call `TamilTextSegmenter` / `TamilTransliteration` / `UnitKind.UYIR` / `"அ"` rules for **all 22 languages** (e.g., Devanagari, Bengali, Arabic-script Urdu/Kashmiri/Sindhi). `isPhoneticApprox()` accepts real English words (`"am"`, `"and"`, `"car"`) as valid bare letter sounds. `init` invokes `onStateChanged(SpeechState.Error(...))` during construction. `onResults()` fabricates a fake `0.8f` confidence when `CONFIDENCE_SCORES` is absent. `onError()` fallback to default recognizer does not catch `createSpeechRecognizer` exceptions.
  - *Fix:* Pass `languageId` (or a `LetterMatcher` strategy from the `LanguagePack`) so Tamil-specific rules run only for `"ta"` and generic Unicode/pack-based matching runs for other scripts; remove `"am"`/`"and"`/`"car"` from isolated-sound approximations; defer initial availability error out of `init` (or expose `isAvailable`); model missing confidence as `Float? = null`; wrap fallback `createRecognizer()` in `try/catch`.
  - *Verify:* Unit-test isolated letter matching on Hindi, Urdu, and Tamil, ensuring `"am"`/`"car"` fail strict sound checks and no crash occurs when no default recognizer exists.
  - *Done 2027-01-01: the rules follow the script of the target letter. Unit-tested on Hindi, Urdu and Tamil. The unused isUnitMatch was removed.*

- [x] **Fix `OnDeviceSpeech` leaking binder connections, overwriting `Installed`, & hanging downloads** (`core/speech/OnDeviceSpeech.kt`)
  - *Issue:* *(Re-opens Section A fault 5!)* In `check()`, line 99 still overwrites `models[localeTag] = SpeechModel.Missing` when `support != null && offers(localeTag)` is true, even if the state was already `SpeechModel.Installed`. `check()` never destroys `probe` when `ask()` responds early—it holds the binder open for 10 seconds every time. In `Download.start()`, if `ask()` never invokes its callback, `request()` never runs until the 10-minute timeout!
  - *Fix:* In `check()`, never downgrade `SpeechModel.Installed` (or `Downloading`) to `Missing` on a transient check; cancel `close` and call `destroy(probe)` immediately inside `ask()`'s callback; trigger `request()` with a short connection timeout fallback (e.g., 5 s) in `Download.start()`.
  - *Verify:* Unit-test state transitions (`Installed` stays `Installed` on transient false); verify `probe` is destroyed immediately in logcat.
  - *Done 2027-01-01, with unit tests for the state rule.*

- [x] **Fix `IsolatedSoundRecorder` generation race & blocking cancel** (`core/speech/IsolatedSoundRecorder.kt`)
  - *Issue:* `cancel()` sets `cancelled = true` without interrupting `audioRecord.read()` or incrementing a generation ID. Calling `cancel()` followed immediately by `start()` silently drops the new recording (because `thread?.isAlive` is still true), or if `cancelled` is flipped back to `false`, a stale `onSpeechStarted`/`onOutcome` from the cancelled thread fires for the new attempt!
  - *Fix:* Add an `@Volatile private var generation = 0` captured per recording thread and checked before every callback; keep a `@Volatile private var activeRecord: AudioRecord?` so `cancel()` immediately calls `stop()` to unblock `read()`; queue or allow clean restart once the prior thread releases the mic.
  - *Verify:* Rapidly tap cancel/restart 10 times during listening—zero dropped starts and zero stale callbacks.
  - *Done 2027-01-01. Rapid cancel and restart still to be tried on a phone.*

- [x] **Fix `StreamingSpeechListener` zero-delay `NoSpeech` spin loop & unguarded async ordering** (`core/speech/StreamingSpeechListener.kt`)
  - *Issue:* In `recordSegment()`, `Outcome.NoSpeech` immediately calls `recordSegment(model, session)` again with **zero delay**—a faulty or busy mic spins creating `AudioRecord` instances continuously. Also, `ModelSpeech.transcribe()` failing on one segment calls `giveUp()` even while the next recording segment is already active.
  - *Fix:* Add a short backoff delay (e.g., 250 ms, escalating on consecutive instant `NoSpeech` results with a cap before fallback) and cancel the active segment cleanly on `giveUp()`; track a `segmentId` to discard stale out-of-order transcriptions.
  - *Verify:* Test with a muted/mocked mic returning immediate `NoSpeech`; CPU stays idle and listener backs off gracefully.
  - *Done 2027-01-01, with a unit test for the backoff.*

- [x] **Fix `IndicModel` 660 MB resident memory, hardcoded thread count & `warmUp`/`delete` race** (`core/speech/IndicModel.kt`, `core/speech/ModelSpeech.kt`)
  - *Issue:* Once loaded, `IndicModel.loaded` holds a ~660 MB native ONNX recognizer in RAM **forever** (even when leaving reading screens or entering background)—risking LMK kills on 3–4 GB phones. `numThreads = 4` is hardcoded even on efficiency-core/low-end chips. Calling `SpeechPacks.delete()` while `ModelSpeech.warmUp()` is queued can attempt to load deleted model files. `ModelSpeech.worker` has an unbounded queue of `FloatArray` PCM buffers, and `keep()` writes unbounded WAVs in test builds.
  - *Fix:* Unload `IndicModel` on `ComponentCallbacks2.onTrimMemory(TRIM_MEMORY_UI_HIDDEN / RUNNING_LOW)` and after leaving reading screens for an idle period; size `numThreads = Runtime.getRuntime().availableProcessors().coerceIn(2, 4)`; serialize `delete()`/`unload()` cleanly with `ModelSpeech`'s worker (and catch missing-file `IllegalStateException` gracefully); bound `ModelSpeech`'s executor queue (drop oldest / latest-wins generation ID) and cap `keep()` at e.g. 100 WAVs.
  - *Verify:* Open reading with an offline pack, switch to Home/background, confirm memory drops via Android Studio Profiler. Spam-tap speak 15 times—flat memory.
  - *Done 2027-01-01: freed when the app is hidden or idle for 3 minutes. Memory drop still to be measured on a phone.*

- [x] **Fix `ReadAlongTracker.markCurrentRead()` leaving tracker stuck blocked** (`feature/readaloud/ReadAlongTracker.kt`)
  - *Issue:* When a child misses a word (`isBlocked = true`) and taps "I said it!", `markCurrentRead()` advances `position` and `consumed`, but **never resets `isBlocked = false`**. In segmented/continuous mode without a brand-new transcript event, subsequent spoken words stay ignored. Also `scoreWord()` re-folds `keys` and `writtenForms` repeatedly on every partial transcript.
  - *Fix:* Reset `isBlocked = false` inside `markCurrentRead()` (add a unit test for miss → `markCurrentRead()` → next word spoken in same transcript); pre-fold `keys` and `writtenForms` once in `init`.
  - *Verify:* Unit test passes in `ReadAlongTrackerTest`.
  - *Done 2027-01-01, with a unit test.*

- [x] **Fix `CustomTextReaderScreen` uncapped paste, double letter extraction & keystroke jank** (`feature/readaloud/CustomTextReaderScreen.kt`)
  - *Issue:* `clipboardText()` pastes arbitrarily huge text with zero length cap (straight into `rememberSaveable` → `TransactionTooLargeException` + UI freeze). `ReadAlongText.toSentences(draftText)` runs synchronously on every character typed. `extractDistinctLetters(draftText)` runs twice synchronously on the UI thread (once on button click, again inside `if (showReviewDialog)`).
  - *Fix:* Enforce a generous, clear cap (e.g., 10,000–20,000 chars) with a gentle message when truncated; compute `draftSentences` in `LaunchedEffect` / `remember` (debounced if > 2,000 chars); compute `distinctLetters` once when opening the dialog and store it in state.
  - *Verify:* Paste a 200k-char document—clean truncation notice, smooth scrolling, zero crash on rotate.
  - *Done 2027-01-01: 20,000 character cap with a notice, splitting off the main thread, letters extracted once.*

- [x] **Fix `rememberSaveable` bundle risk & stale `progressStore` closure in `MainActivity`** (`MainActivity.kt`)
  - *Issue:* Storing `customDraftText` and `customReadingText` in `rememberSaveable` risks `TransactionTooLargeException` on rotation/backgrounding. `commit(updated)` closes over `progressStore`, so if the user switches profile/language while a delayed callback is in flight, it can write progress to the wrong child/language.
  - *Fix:* Persist custom reader text to a small app-private file (keeping only a flag/revision in `rememberSaveable`); pass explicit `(profileId, languageId)` into `commit()` (or extract state into a `ViewModel` + repository).
  - *Verify:* Rapidly switch profiles right as an activity completes; progress stays strictly isolated.
  - *Done 2027-01-01. The cap keeps the saved text near 80 KB, so it stays in rememberSaveable instead of a file. The real fault was the study timer writing one language's progress into another's after a language switch; fixed.*

- [x] **Guard empty `words` edge case in `ReadAlongController`** (`feature/readaloud/ReadAlongController.kt`)
  - *Issue:* `currentSentence` initializes with `sentenceOf(minOf(tracker.position, words.lastIndex))`—if `words` is empty (punctuation/whitespace-only input), `words.lastIndex` is `-1`.
  - *Fix:* Return `0` safely in `sentenceOf()` when `words.isEmpty()` and disable "Start Reading" whenever tokenized word count is `0`.
  - *Verify:* Paste `"..."` or spaces—button stays disabled and controller never crashes.
  - *Done 2027-01-01.*

- [x] **Fix `TracingCanvas` wrong typeface, raw-pixel thresholds & per-check allocations** (`feature/tracing/TracingCanvas.kt`)
  - *Issue:* `evaluateTracing()` uses `Typeface.DEFAULT_BOLD` instead of the rendered Noto Sans Tamil typeface (`KidsTamil`), so the invisible tolerance corridor mismatches the visible glyph on OEM phones. Thresholds (`strokeWidth = 65f`, `totalLen < 180f`) are raw pixels—making grading ~2× stricter on 3.5x–4x DPI phones than on 2x phones. Allocates `Paint`/`Path`/`Region` on the UI thread per evaluation.
  - *Fix:* Resolve the actual displayed `Typeface` via `ResourcesCompat.getFont(...)`; convert corridor & min stroke length to `dp.toPx()` (e.g., `24.dp` corridor, `64.dp` min length); cache the `Region` inside `remember(letterText, width, height, typeface)`.
  - *Verify:* Test identical strokes on 2x and 3.5x emulator densities; verify corridor matches glyph shape.
  - *Done 2027-01-01. To be compared on a 2x and a 3.5x screen. Found on the way: `templateStrokes` is never drawn, so the அ, ஆ, க stroke guides do not appear.*

- [x] **Fix `AppAudioEngine` leaked timeout runnables & unsynchronized TTS queue** (`core/audio/AppAudioEngine.kt`)
  - *Issue:* `speakSequenceThen()` posts timeout runnables that are never cancelled when speech ends early or on `release()`. `release()` never calls `mainHandler.removeCallbacksAndMessages(null)`. `pendingSynthesis` is an unsynchronized `ArrayList`. `chantThen()` mutates global pitch/rate around `speakSequenceThen()` without checking `isReleased` or serializing concurrent calls.
  - *Fix:* Store timeout `Runnable`s in a `ConcurrentHashMap<String, Runnable>` and remove them inside `finishSpeech()`; call `mainHandler.removeCallbacksAndMessages(null)` in `release()`; marshal `onInit`/`pendingSynthesis` strictly onto `mainHandler`; guard `chantThen()` with `isReleased`.
  - *Verify:* Run a 20-line story read-along + rapid exit; zero leaked callbacks or `ConcurrentModificationException`.
  - *Done 2027-01-01. The speech constructor no longer has Tamil defaults.*

- [x] **Fix `PhoneVoice.ask()` missing timeout & `onInit` race** (`core/audio/PhoneVoice.kt`)
  - *Issue:* `PhoneVoice.ask()` creates a `TextToSpeech` instance with no timeout—if an OEM TTS service never responds, the connection leaks forever. `engine = TextToSpeech(...) { ... }` relies on `Handler.post` for constructor ordering, and `select()` returns `true` blindly whenever `engine.voice` is `null`.
  - *Fix:* Add a 5-second timeout calling `close()` and `onAnswer(false)` if init hangs; verify `LANG_AVAILABLE` / `getVoices()` reliably when `engine.voice == null`; refresh voice availability cleanly on `Lifecycle.Event.ON_RESUME` after a parent installs a voice in Settings.
  - *Verify:* Simulate unresponsive TTS init; closes cleanly after timeout.
  - *Done 2027-01-01. A voice installed in Settings is picked up on the next visit (the screen asks again on resume already, to be confirmed on a phone).*

- [x] **Add Audio Focus, error recovery & fade-out to `BackgroundMusicPlayer`** (`core/audio/BackgroundMusicPlayer.kt`)
  - *Issue:* No `AudioFocusRequest` (music plays over phone calls/other apps), no `setOnErrorListener` (one HAL error permanently kills music for the session), and exiting Home hard-cuts audio.
  - *Fix:* Request `AUDIOFOCUS_GAIN` via `AudioFocusRequest.Builder`; attach `setOnErrorListener` to release/recreate safely; guard `start()`/`pause()` against `IllegalStateException`; add a smooth 350–500 ms fade-out.
  - *Verify:* Trigger call/media interruption and navigate away from Home—clean pause, resume, and fade.
  - *Done 2027-01-01. Interruption by a call still to be tried on a phone.*

- [x] **Fix `SongSinger` blocking main-thread `prepare()` & silent voice failure** (`feature/songs/SongSinger.kt`)
  - *Issue:* `playRecording()` calls synchronous `created.prepare()` on the main thread with no `setOnErrorListener`. Missing voice causes singing to silently stop with no hint.
  - *Fix:* Switch to `prepareAsync()` with `setOnPreparedListener` + `setOnErrorListener` (falling back to chanting on error); expose a `playbackNotice` state when no voice is available.
  - *Verify:* Test with a bad `audioAssetKey` and with TTS disabled—smooth fallback and helpful notice.
  - *Done 2027-01-01.*

- [x] **Harden `SpeechPacks` retry, threading, `confirm()` & composable IPC** (`core/speech/SpeechPacks.kt`, `feature/speech/SpeechSetting.kt`)
  - *Issue:* `asked` blocks `refresh()` permanently after transient offline/throttled failure. `states` (`SnapshotStateMap`) is mutated directly inside Play callbacks. `confirm()` lacks `try/catch` for `IllegalStateException`/`SendIntentException`, and `SpeechSetting`'s `confirm` launcher discards the result. `usesPhoneSpeech()` calls `SpeechPacks.modelDir()` (Play IPC) on **every recomposition** inside a composable body!
  - *Fix:* Add a retry cooldown for transient `Failed` states; post all `states[language]` writes to `Handler(Looper.getMainLooper())`; wrap `showConfirmationDialog()` in `try/catch` transitioning to `PackState.Failed(false)`; handle the confirmation launcher result (update state on cancel vs accept); memoize `SpeechPacks.modelDir()` inside `remember(context, language, state)`.
  - *Verify:* Simulate failed download → reconnect → retry; verify no IPC during scroll/recomposition.
  - *Done 2027-01-01. Play already delivers its callbacks on the main thread, and a cancelled confirmation leaves the Allow button, so neither needed a change.*

- [x] **Stop swallowing silent exceptions in speech/audio** (`core/speech/IsolatedSoundRecorder.kt`, `OnDeviceSpeech.kt`, `SpeechRecognizerEngine.kt`, `StreamingSpeechListener.kt`)
  - *Issue:* Empty `catch (_: Exception) {}` blocks hide real OEM mic/recognizer failures.
  - *Fix:* Route caught exceptions through `SpeechLog` (zero PII/audio in release) and surface user-friendly recovery hints ("Try again" or "I said it!").
  - *Done 2027-01-01.*

- [x] **Fix `ParentDashboardScreen` share edge cases & missing language name** (`feature/parent/ParentDashboardScreen.kt`)
  - *Issue:* `reportText` omits the learning language name. `context.startActivity(Intent.createChooser(...))` lacks `try/catch (ActivityNotFoundException)`. `ParentLanguageChoice` uses `options.first()` without empty-list safety.
  - *Fix:* Include the learning language name in `reportText`; wrap `startActivity` in `runCatching` with a fallback snackbar/toast; guard `val selected = options.firstOrNull { ... } ?: options.firstOrNull() ?: return`.
  - *Done 2027-01-01.*

- [x] **Enable R8 shrinking *and* fix blanket wildcard keep rule + hardcoded keystore** (`app/build.gradle.kts`, `app/src/main/keepRules/rules.keep`)
  - *Issue:* Release builds omit `isMinifyEnabled = true` and `isShrinkResources = true`. **Even if enabled**, `app/src/main/keepRules/rules.keep` contains `-keep class com.openpaperlabs.bolimoli.** { *; }`, which completely defeats shrinking & optimization! The upload keystore path is hardcoded to `C:/Users/Reuben/AndroidStudioProjects/KeyStore/jks`.
  - *Fix:* Replace the wildcard rule with targeted keeps only for `com.k2fsa.sherpa.onnx.**`, `org.json.**`, and Play Asset Delivery JNI/reflection entry points; enable `isMinifyEnabled = true` + `isShrinkResources = true`; read keystore path from `providers.gradleProperty("BOLIMOLI_STORE_FILE")`. Test the full minified release bundle on a real phone.
  - *R8 and resource shrinking on, narrow keep rules. Checked on a phone: onboarding, Hindi home, vowel list and a lesson. The first run crashed (WorkDatabase constructor removed), now kept by a rule. Not checked: offline speech models under R8, which need a Play (or bundletool) install with asset packs.*

- [x] **Replace hardcoded mastery accuracy & attempts** (`feature/parent/ParentAnalyticsModels.kt`)
  - *Issue:* `buildMasteryGrid()` returns fixed `95% / 40% / 0%` accuracy and `3 / 2 / 0` attempts.
  - *Fix:* Persist real `attemptsByUnit` and `correctByUnit` in `ProgressState`/`ProgressStore`; display "Mastered" without fake percentages for legacy saves that predate counter tracking.
  - *Done 2027-01-01: answers are counted per letter from now on; older progress shows no percentage.*

- [x] **Cache & observe reduced-motion across `KidsEnter` AND `KiliMascot`** (`ui/theme/KidsUi.kt`, `feature/mascot/KiliMascot.kt`)
  - *Issue:* `boliMotionEnabled()` calls `Settings.Global.getFloat(...)` on every recomposition with no `remember`/`ContentObserver`. `KidsEnter` and `KiliMascot` (`phase` + `eyeOpen` infinite loops) ignore reduced-motion entirely!
  - *Fix:* Provide a `LocalMotionEnabled` CompositionLocal backed by a `ContentObserver` on `ANIMATOR_DURATION_SCALE`; gate `KidsEnter`, `kidsBob`, confetti, and `KiliMascot` loops (showing crisp static poses when disabled). Also pause `KiliMascot` loops when app is not `STARTED`.
  - *One setting observer for the whole app; entrance, confetti, mascot and read-along burst stay still when animations are off. Compose already stops the frame clock for a stopped window, so no extra pause. Not yet seen on a device with animations off.*

- [x] **Cache merged cloud `Path` objects & tokenize inline colors in `SkyScene` and `KiliMascot`** (`ui/theme/SkyScene.kt`, `feature/mascot/KiliMascot.kt`)
  - *Issue:* `SkyScene.cloud()` executes `PathOperation.Union` twice per cloud inside `onDrawBehind` on every redraw. Both `SkyScene` and `KiliMascot` keep inline hex color literals outside `Color.kt`.
  - *Fix:* Precompute merged cloud `Path`s once inside `drawWithCache` and move all sky/sun/sparkle colors into named `Color.kt` tokens.
  - *Clouds are shaped once per size; colours are named in Color.kt.*

- [x] **Complete `LicensesScreen` open-source notices & fix hardcoded English subtitles** (`feature/licenses/LicensesScreen.kt`)
  - *Issue:* `APP_LICENSES` omits AndroidX / Jetpack Compose / Material / Kotlin / `org.json` / Play Asset Delivery licenses, uses hardcoded English subtitles, and renders stock M3 `CardDefaults`.
  - *Fix:* Add a full OSS notices asset (e.g., via Gradle license plugin like `aboutlibraries` or curated Apache 2.0/MIT text file) and style cards with the unified BoliMoli surface system.
  - *Added an Apache 2.0 entry for the Android and Kotlin libraries; org.json is now a test-only dependency. Subtitles hold only names, and worded titles are translated.*

- [x] **Review `allowBackup="true"` & split oversized files** (`app/src/main/AndroidManifest.xml`)
  - *Issue:* `allowBackup="true"` has no explicit `dataExtractionRules`/`fullBackupContent`. Largest files are hard to review/maintain: `LessonScreen.kt` (**1,314 lines**), `ParentDashboardScreen.kt` (923 lines), `KidsUi.kt` (922 lines), `MainActivity.kt` (868 lines). `LearningPathScreen.kt` carries `@Suppress("UNUSED_PARAMETER")` dead callbacks.
  - *Fix:* Add backup rules excluding `speech_test/` and temp caches; remove unused Home callbacks; split `LessonScreen.kt` by step type (Intro, Trace, Speak, Quiz, Finish), `KidsUi.kt` into `BoliButtons`/`BoliCards`/`BoliMotion`/`BoliBadges`, `ParentDashboardScreen.kt` into focused card composables, and `MainActivity.kt` state into an `AppStateHolder`/`ViewModel`.
  - *Backup rules exclude speech models and kept recordings; dead Home callbacks removed; LessonScreen, KidsUi, ParentDashboardScreen and MainActivity split (state now in AppStateHolder). Compiles and unit tests pass; the split screens still need a walk-through on a device.*

### B. "Posh & Expensive" Visual Craft & Design Elevation

- [x] **CRITICAL VISUAL — Fix `KidsTamil` font hijacking English/Latin & other scripts (losing Nunito!)** (`ui/theme/Type.kt`, `feature/parent/ParentCopy.kt`, `feature/parent/ParentDashboardScreen.kt`, `ui/nav/LanguagePicker.kt`, `feature/readaloud/CustomTextReaderScreen.kt`)
  - *Issue:* `noto_sans_tamil` contains **Tamil glyphs only**. Because `Type.kt` sets `bodyLarge` and `bodyMedium` to `fontFamily = KidsTamil`—and `ParentLines`, `ParentDashboardScreen`, `LanguagePickerDialog`, and `CustomTextReaderScreen` also hardcode `fontFamily = KidsTamil` on English/Hindi/Urdu/etc. strings—**bundled Nunito (`KidsLatin`) is skipped and Compose falls back to raw OS Roboto/OEM font** across most of the app! `bodySmall` also inherits `Typography().bodySmall` (system Roboto).
  - *Fix:* Keep `bodyLarge`/`bodyMedium`/`bodySmall` on `KidsLatin` (Nunito) for UI text; introduce a `fontForLanguage(languageId)` helper returning `KidsTamil` for `"ta"`, bundled OFL fonts for major scripts (Devanagari, Bengali, Telugu, Kannada, Malayalam), and `FontFamily.Default` otherwise. Reserve `KidsTamil` **strictly** for Tamil text. Also audit the staggered variable-font `wght` workaround (`600/602/604/702/704`) across Android 13–16 and Compose BOM upgrades.
  - *Verify:* Inspect English, Tamil, Hindi, and Urdu screenshots side by side—English visibly renders rounded Nunito everywhere, Tamil renders Noto Sans Tamil / Baloo Thambi 2, and non-Tamil scripts render cleanly.
  - *Seen on a phone 2027-01-01: Tamil and Latin both render correctly in onboarding, home, letters, lesson, stories, drawer and dashboard.*

- [x] **Expand Material 3 color hierarchy & retire stock Material hexes** (`ui/theme/Theme.kt`, `ui/theme/Color.kt`)
  - *Fix:* Assign distinct brand roles (`primary` = deep iris-violet `BoliPurple`, `secondary` = warm lagoon teal for calm progress/info, `tertiary` = sunlit marigold/saffron for stars/highlights). Replace generic Material hexes (`#C8E6C9`, `#FFCDD2`, `#F0F0F0`, `#E0E0E0`, `#BDBDBD`, `#90CAF9`, `#F5F5F5`, `#616161`) with warm, paper-tinted pastels and ink tones matching the storybook palette. Verify WCAG AA contrast (≥ 4.5:1 body, ≥ 3:1 large text/icons).
  - *Teal secondary and marigold tertiary; the stock greys, greens, reds and blues are now warm tints; a contrast test covers the main text pairs (not every pair in the app). Word drawings keep their own colours.*

- [x] **Create one signature tactile elevation & surface system** (`ui/theme/KidsUi.kt`)
  - *Fix:* Define reusable surface tokens (`Canvas / Card / Raised / Sheet`) with consistent 20–24 dp corners, subtle 1 dp hairline tinted borders, warm soft-tinted shadows (not harsh grey/black drop shadows), and spring press-down (`scale 0.97f` + lip compression + subtle `TextHandleMove` haptic). Replace stock `Card`, `AlertDialog`, `OutlinedButton`, and flat `Surface` defaults across `ParentDashboardScreen`, `LicensesScreen`, `CustomTextReaderScreen`, and dialogs.
  - *Cards and dialogs share BoliCard and BoliDialog: 22 dp corners, hairline edge, soft violet shadow. Buttons already had the spring press. Stock outlined buttons and inline chips are unchanged.*

- [~] **Dual aesthetic polish: "Playful Storybook" for kids, "Calm Editorial" for parents**
  - *Fix:* Keep child screens bright, illustrated, and generous. Refine `ParentDashboardScreen` into a serene, magazine-grade dashboard: crisp 8 dp spacing grid, `fontFeatureSettings = "tnum"` tabular numerals for streaks/minutes/percentages, quiet eyebrow section headers, airy white-on-lavender cards, sleek progress rings instead of thick stock `LinearProgressIndicator`, and clean visual separation between quick stats, reports, and settings.
  - *Today's practice shows a progress ring and the numbers use tabular figures. Not done: section headers, spacing pass and separating reports from settings.*

- [x] **Replace system emoji avatars with bespoke illustrated animal badges** (`core/profile/ChildProfile.kt`, `feature/profile/ProfileScreens.kt`, `feature/parent/ProfilesCard.kt`)
  - *Issue:* `ProfileLogic.AVATARS` uses raw Unicode emojis (`🦁 🐯 🐼 🦊 🐰 🐘 🦜 🐬`), which render inconsistently across Samsung/Google/Xiaomi/Moto and look generic compared to flagship kids apps.
  - *Fix:* Draw/bundle 8 cohesive pastel-framed vector mascot portraits (keeping the same string IDs in storage via a mapping so existing saved profiles never break). Also pass `learningLanguageId` into `ProfileLogic.newProfile()` and validate decoded IDs against installed packs.
  - *Eight drawn badges, seen on a phone; the saved id stays the emoji, so old profiles keep their animal. A new profile starts with the current learning language. Not done: checking saved language ids against the installed packs.*

- [~] **Elevate `LanguagePickerDialog` into a flagship multi-script sheet** (`ui/nav/LanguagePicker.kt`)
  - *Issue:* Currently a stock `AlertDialog` with plain `RadioButton`s and Tamil font forced on all 22 languages.
  - *Fix:* Redesign as a rounded modal bottom sheet with instant search/filter across native & English names, small "Offline ready" badge pills for installed speech packs, script-appropriate fonts, RTL alignment for Urdu/Kashmiri/Sindhi, and crisp selected check cards.
  - *Searchable bottom sheet with check cards and an 'Offline ready' pill, app typeface instead of the Tamil one. Unit-tested; list and search seen on a phone. Right-to-left alignment of names not checked.*

- [~] **Upgrade `SkyScene` depth & subtle ambient life** (`ui/theme/SkyScene.kt`)
  - *Fix:* Add 3-plane atmospheric hill perspective fading toward horizon haze, warm radial sun halo, gently drifting clouds (gated by `LocalMotionEnabled.current`), and delicate land-themed foreground foliage/lanterns.
  - *Haze ridge and slow drifting clouds (still when motion is off). Seen on a phone. Foreground foliage and lanterns not done.*

- [~] **Cohesive bespoke illustrations & icon set**
  - *Fix:* Replace remaining emojis and mismatched Material icons with a single-style rounded duotone vector family (consistent 2 dp stroke caps and palette). Design warm illustrated empty states (no practice yet, no stories finished, offline download waiting) and custom land emblem badges on `LearningPathScreen`.
  - *Category tiles, the star chips and empty screens now use one drawn style. Story and word pictures are still emoji; see BACKLOG.md.*

- [~] **Purposeful micro-interactions & tactile audio signature**
  - *Fix:* Add crisp spring-animated transitions between lesson steps, soft tile pop-in on letter grids, animated star fill with gentle sparkle, and optional soft marimba/kalimba SFX (soft tap, warm rising chime on success, gentle woodblock on retry, joyful chord on lesson finish)—routed through one `BoliSoundFx` helper respecting the mute setting.
  - *Lesson steps slide in and finish stars pop one after another (off when motion is off); sound effects existed. Not done: letter tile pop-in and sparkle. Not seen on a phone.*

- [~] **Graceful loading & download progress polish** (`feature/curriculum/LanguageLoading.kt`, `feature/speech/SpeechSetting.kt`)
  - *Fix:* Replace plain sky/spinner waits and abrupt `LinearProgressIndicator` updates with soft pulsing skeleton cards, animated progress ring/bar (`animateFloatAsState`), MB downloaded/remaining readout, and clear Cancel/Retry pills.
  - *Download shows an animated bar, MB done and total, Cancel, and Try again after a failure. Skeleton loading cards not done. The download itself cannot be tried on a sideloaded build.*

- [~] **Check `LearningPathScreen` coordinate alignment across aspect ratios** (`feature/curriculum/LearningPathScreen.kt`)
  - *Issue:* `onGloballyPositioned` + `positionInRoot()` inside animated/scrollable containers can momentarily misalign the winding road path relative to stops during entrance animations, split-screen, or rotation.
  - *Fix:* Compute road anchor positions using `localPositionOf` relative to the map container `LayoutCoordinates`, and verify with screenshot tests on compact (360×640), tall (412×915), and tablet aspect ratios.
  - *Road anchors now use localPositionOf against the map. Screenshot checks on compact, tall and tablet sizes still to do.*

## 10. Data-Driven Architecture & Contributor Pack Library Audit

Added 2026-12-31 to align the existing codebase with [language-pack-contract.md](language-pack-contract.md) and the all-22-language architecture in [PREMIUM_FEATURES.md](PREMIUM_FEATURES.md). Goal: **lessons, exercises, stories, words, tracing guides, and speech rules live purely in JSON language pack libraries** so contributors can expand any language—or add a 23rd—without touching Kotlin code.

### A. Gaps & Hardcoded Coupling Found in the Existing Codebase

- [x] **Migrate Tamil completely off Kotlin into `assets/curriculum/ta/*.json`** (`feature/curriculum/LanguageContent.kt`, `core/curriculum/CurriculumRepository.kt`, `core/curriculum/TamilDictionaryRepository.kt`, `VOCABULARY_CATEGORIES`, `STORIES_LIBRARY`)
  - *Issue:* Tamil is the **only** language still backed by hardcoded Kotlin repositories (421 lines in `CurriculumRepository.kt` alone, plus Kotlin vocab, quiz dictionary, and stories). `LanguageContent.kt` branches on `if (isTamil)` in 5 places (`curriculum`, `categories`, `stories`, `quizWords`, `quizChoices`, `loadMeanings`) and even hardcodes `storyReviewStatus = "approved"` for Tamil even though newer Tamil stories are drafts!
  - *Fix:* Export Tamil's letters, words (with `concept` + `illustration` keys), single-letter meanings, stories (with real per-story `reviewStatus`), and stroke guides into `assets/curriculum/ta/*.json` preserving **every existing saved `unitId` and story ID**. Delete the Kotlin data duplicates once parity unit tests confirm identical IDs, counts, and lessons for Tamil.
  - *Verify:* Remove `if (isTamil)` branches from `LanguageContent.kt`; all 22 languages load through `PackCurriculum` and `PackExerciseContent`, and existing saved Tamil progress still maps 1:1.
  - *Done. Tamil now loads from its pack; a temporary test compared every lesson, pool, letter lookup, vocabulary item, story sentence, quiz word and meaning with the Kotlin originals before they were deleted. Saved ids are kept through savedId. Six placeholder ta: words and one placeholder story that the app never read were removed. Not yet walked through on a phone.*

- [~] **Turn `exercises.json` from dead metadata into real data-driven lesson & exercise templates** (`core/language/LanguagePack.kt`, `core/curriculum/LessonBuilder.kt`, `app/src/main/assets/curriculum/*/exercises.json`)
  - *Issue:* `exercises.json` is parsed into `LoadedPack.activities` by `LanguageRegistry.loadPack()`, **but `.activities` is never read anywhere in the app**. Right now it only lists 5 top-level screen IDs, while actual lesson steps, sequence, choice counts, and prompts are hardcoded in `LessonBuilder.kt`. Contributors **cannot** define new lesson steps, reorder exercises, disable a step, or author custom exercises per language via JSON.
  - *Fix:* Evolve `exercises.json` (bumping to `schemaVersion: 2` or adding optional `lessonFlow` + `customExercises[]` fields while remaining backward-compatible with `v1`) so packs declare:
    - Ordered lesson step templates (`precursor`, `listening`, `reading`, `writing_guided`, `writing_freehand`, `speech`, `single_letter_meaning`, plus future `blend`, `missing_letter`, `build_word`, `match_picture`)
    - Optional per-unit or per-kind overrides (e.g., skip `single_letter_meaning` when none exists; add a `containsOnly` variant)
    - Contributor-authored custom exercises (`id`, `unitId`, `type`, `promptKey`, `options[]`, `correctIndex`, `reviewStatus`) rendered generically by `LessonScreen`.
    Wire `LoadedPack.activities` / `lessonFlow` into `AppMenu`, `LearningPathScreen`, and `LessonBuilder`.
  - *Verify:* Reordering a step or adding a custom exercise in a sample test pack JSON changes the generated lesson with zero Kotlin edits.
  - *lessonFlow, lessonFlowByKind and customExercises are done and tested. Not done: hiding menu entries by activities (every pack lists all five), and the new step types (blend, missing letter, build a word, match picture), which belong to Fuller lessons in section 5.*

- [x] **Remove hardcoded English & Tamil prompt strings from `LessonBuilder.kt`** (`core/curriculum/LessonBuilder.kt`)
  - *Issue:* Lines 54–96 hardcode English instructional prompts (`"Precursor Sound: ..."`, `"Skill 1 (Listening): ..."`, etc.) and literally embed Tamil `"Single-Letter Word Meaning (ஓரெழுத்து ஒருமொழி)"` directly in shared Kotlin logic used by all 22 languages! `PackCurriculum.kt` also omits `strokes` when calling `LessonBuilder.build(...)`.
  - *Fix:* Replace hardcoded prompt strings with typed prompt keys (`PromptKey`) resolved from localized `strings.xml` / `labels.json` in the interface & learning language (matching the rule that Kili instructs in the interface language and models words in the learning language). Wire optional `stroke-guides.json` into `PackCurriculum.exercisesFor(...)` so any language can ship guided tracing once native-reviewed.
  - *Verify:* Open a Hindi, Bengali, and Urdu lesson—zero English debug prefixes or Tamil words appear in prompts.
  - *The lesson screen already replaced them with translated strings, so they were never shown; now removed. Passing stroke guides from a pack file moves to the guided tracing item.*

- [x] **Stop Tamil-only text & speech helpers from running on all 22 languages** (`feature/readaloud/LetterSoundReviewDialog.kt`, `feature/readaloud/LyricGrading.kt`, `feature/readaloud/ReadAlongUi.kt`, `core/mascot/KiliCoach.kt`, `feature/readaloud/LetterDrillController.kt`, `feature/curriculum/LetterGridScreens.kt`, `core/audio/AppAudioEngine.kt`)
  - *Issue:* Shared code invokes `TamilTextSegmenter`, `TamilSyllableSegmenter`, `TamilTransliteration`, `TamilSpeechText.carrierSyllableFor()`, and `CurriculumRepository.UNIT_AYTHAM.id` regardless of learning language. `AppAudioEngine` defaults to `localeTag = "ta-IN"`, `loneConsonantCarrier = "இ"`, `virama = "\u0BCD"`—so any caller omitting pack parameters silently applies Tamil speech rules to other languages! `LetterGridScreens.kt` checks `TamilTextSegmenter.PULLI` instead of `pack.speechRules.virama`.
  - *Fix:* Introduce a single `ScriptAdapter` built from `LanguagePack` (`script`, `direction`, `speechRules`, `units`), delegating grapheme splitting to `LetterSplitter`, transliteration to `unit.transliteration` (no Tamil table fallback on non-Tamil text!), carrier syllable to `pack.speechRules.loneConsonantCarrier`, and virama check to `pack.speechRules.virama`. Make `AppAudioEngine` constructor parameters **required** (no Tamil defaults).
  - *Verify:* Add unit tests verifying Hindi/Urdu/Bengali/Santali words go through `LetterDrillController`, `LyricGrading`, and `LetterSoundReviewDialog` with zero calls into Tamil-specific objects.
  - *The text segmenters and speech rules already fell back safely for other scripts. Fixed the one visible leak (other scripts showed a letter as its own transliteration) and removed every Tamil default parameter. No separate ScriptAdapter class: the Curriculum and the pack speech rules serve that purpose.*

- [x] **Generalize `*Tamil` field names, `UnitKind`, and legacy `ExerciseType` values** (`core/curriculum/CurriculumModels.kt`, `core/curriculum/TamilReadingPracticeRepository.kt`, `feature/curriculum/PackExerciseContent.kt`)
  - *Issue:* Shared models used by all 22 languages carry Tamil-only names: `UnitKind.UYIR / MEI / UYIRMEI / AYTHAM`, `wordTamil`, `keywordTamil`, `meaningTamil`, `titleTamil` (even `reading-practice.json` requires the JSON key `"titleTamil"` in every language!). `ExerciseType` carries 5 unused legacy entries (`HEAR_AND_SEE`, `LISTEN_AND_TAP_LETTER`, `LISTEN_AND_TAP_PICTURE`, `TRACE_LETTER`, `SAY_LETTER`). `PackExerciseContent.kt` hardcodes `CATEGORY_EMOJI` and `"Grade ${story.grade}"` English strings.
  - *Fix:* Rename domain types cleanly (`VOWEL / CONSONANT / SYLLABLE / SPECIAL`, `text`, `keyword`, `meaning`, `title`), accept `"title"` (with backward-compatible fallback to `"titleTamil"`) in `ReadingPracticeRepository`, move category icons into pack/theme icon keys, replace `"Grade ${story.grade}"` with `R.string.ui_grade`, and delete unused `ExerciseType` entries once verified unreferenced.
  - *Verify:* All 22 pack tests and UI compilation pass with zero `*Tamil` fields in language-agnostic contracts.
  - *Renamed, and reading-practice.json now says title (no fallback needed: every pack file is in this repository). Category icons stay a small map in PackExerciseContent, and the Grade line was already translated on screen.*

- [x] **Remove or consolidate dead `groups.json` & `prompts.json` files in `ta`, `hi`, `kn`, `ml`, `te`** (`app/src/main/assets/curriculum/{ta,hi,kn,ml,te}/{groups,prompts}.json`, `docs/language-pack-contract.md`)
  - *Issue:* These 10 leftover files from the first 5 languages are **never read by the app**. `ta/prompts.json` is `{}` and `ta/groups.json` / `hi/groups.json` are `[]`; `kn/ml/te` `prompts.json` hold English placeholders (`"Listen"`, `"Choose the letter"`); only `hi/prompts.json` contains translated Hindi draft prompts (`precursor`, `listening`, `reading`, `speech`, `fallback`). Keeping them confuses contributors.
  - *Fix:* Salvage any useful phrasing from `hi/prompts.json` into `values-hi/strings.xml` (or `labels.json`), **delete** the unused `groups.json` and `prompts.json` files from all 5 packs (keeping prompt localization in one source of truth: `strings.xml` for interface language + `labels.json` for learning language), and update `docs/language-pack-contract.md` accordingly.
  - *Verify:* `./gradlew :app:testDebugUnitTest` passes across all 22 packs with zero unused legacy stub files remaining.
  - *Deleted. Nothing to salvage: values-hi already has its own lesson prompts.*

- [x] **Eliminate duplicate language lists (`index.json` vs. `SpeechPacks.LANGUAGES` vs. `build.gradle.kts`)** (`core/speech/SpeechPacks.kt`, `app/build.gradle.kts`)
  - *Issue:* The list of 22 languages is duplicated in 3 separate places: `assets/curriculum/index.json`, `SpeechPacks.LANGUAGES`, and `speechLanguages` in `app/build.gradle.kts`. Adding a 23rd language requires manual Kotlin & Gradle edits in addition to adding its pack.
  - *Fix:* Make `assets/curriculum/index.json` the **single source of truth**: `SpeechPacks` reads `LanguageRegistry.installed.keys` (or parses `index.json`), and `app/build.gradle.kts` reads `index.json` dynamically inside `checkSpeechPacks`.
  - *Verify:* Adding a dummy entry in a test `index.json` updates `LanguageRegistry`, `SpeechPacks`, and the Gradle check automatically.
  - *SpeechPacks and the Gradle check now read index.json.*

- [x] **Move `PackValidator` off production runtime path & add in-memory caching for `LanguageRegistry`** (`core/language/LanguageRegistry.kt`)
  - *Issue:* `LanguageRegistry.loadPack()` runs full `PackValidator.validate(loaded)` on **every user's phone** whenever a language loads, and `loadMeanings()` re-parses `words.json` / `phrases.json` from disk on every interface-language change with no cache. Also `reading-practice.json` is parsed separately in `LanguageContent.load()` instead of being part of `LoadedPack`.
  - *Fix:* Run `PackValidator` strictly in unit tests / CI / `BuildConfig.DEBUG` (throwing fast in dev, avoiding cold-start CPU cost in release); unify `reading-practice.json` into `LoadedPack`; cache parsed word/meaning maps (small LRU of 2–3 languages).
  - *Verify:* Confirm release startup time improves and switching interface languages twice parses `words.json` only once.
  - *Validation runs in debug builds and tests only; the last three word and phrase lists are cached. reading-practice.json is still read separately (once per language load). Release start-up time not measured.*

### B. Contributor-Ready Language Pack Library Structure

- [ ] **Extract packs into a standalone library / module (optional future repo split)**
  - *Idea:* Once Tamil moves to JSON, every language folder `curriculum/<id>/` is pure data with zero Android/Kotlin dependencies. Package `curriculum/` + `PackValidator` CLI as a reusable library module (`:language-packs` or separate data repo with a GitHub Action validator), enabling community/native-speaker PRs that auto-validate schema, ID immutability, grapheme rules, and `shortfalls` without needing Android Studio!
  - *Sub-tasks:*
    - [x] Add `docs/CONTRIBUTING_LANGUAGE_PACKS.md` with step-by-step PR guide, JSON examples, and native-review checklist.
      - *Written.*
    - [~] Support optional contributor-expandable files defined in [PREMIUM_FEATURES.md](PREMIUM_FEATURES.md) Section 4.1 (`stroke-guides.json`, `sound-pairs.json`, `story-templates.json`, `game-decks.json`, `tongue-twisters.json`, `riddles.json`, `bundles.json`, `voices.json`) with honest capability gating when absent.
      - *sound-pairs.json is read and present for 11 languages (draft), with a Tricky sounds game. The other files come with their features.*
    - [x] Extend unit tests in `app/src/test/.../content/` with `PremiumPackValidator` checking all 22 folders uniformly (including RTL checks, unique IDs, valid `concept` refs, and `shortfalls`).
      - *Added 2027-01-02: checks every optional file of all packs (version, language, review status, unique ids, known letters).*

- [ ] **Reconcile Section 7 ("Settled Decisions") with [PREMIUM_FEATURES.md](PREMIUM_FEATURES.md)**
  - *Issue:* Section 7 still says *"No PIN and no parental gate. No ads, purchases, analytics, trackers or crash reporting"*, *"No INTERNET permission"*, and *"Confirm the app stays free"*.
  - *Fix:* Update Section 7 once the subscription model is finalized: keep **free forever core**, **zero ads**, **zero third-party trackers**, and **on-device speech**—while documenting the scoped exception for Google Play Billing (behind a parental gate) and optional opt-in cloud/CDN packs.
