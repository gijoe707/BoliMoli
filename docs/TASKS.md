# BoliMoli tasks

The only task list. Statuses were checked against the code on 2026-12-24 (136 unit tests, all passing).
`[x]` done, `[~]` partly done, `[ ]` not started.

## What is pending, in short

1. **Play Store release:** signing key, policy forms, privacy policy, music licence, store descriptions, device testing.
2. **Native-speaker review:** all 22 languages are AI drafts. Nothing has been approved.
3. **Real-phone checks:** child voices, offline speech, how the voices sound.
4. **Features still to build:** settings, word meanings in stories, spaced repetition, tablet layouts, voice games.

## 1. Before the Play Store upload

### Build and signing
- [x] Application id and package are `com.openpaperlabs.bolimoli`
- [x] APK, AAB and keystore files are git-ignored
- [ ] Release signing: create an upload key and replace the debug key in `app/build.gradle.kts`. Back it up outside the repo
- [ ] Decide on code shrinking (R8). It is not turned on in `app/build.gradle.kts`, although `keepRules/rules.keep` exists and an earlier release test was recorded as "R8 on"
- [ ] Build a new signed AAB and test it on a phone. `app/release/app-release.aab` is from 2026-12-21, before the 22 languages, songs and phrases
- [ ] Raise `versionCode` for each upload (now 2, version 1.0.1) and write down the rule
- [ ] Review `minSdk` 33, which leaves out phones on Android 10 to 12
- [ ] Review `allowBackup="true"` for children's profile data

### Store page
- [x] App name BoliMoli, launcher icon
- [x] 512 px icon, 1024 x 500 feature graphic and five phone screenshots, in [store/](store/). The screenshots are from a debug build on an emulator
- [ ] Tablet screenshots (the app has no tablet layout yet)
- [~] Short and full description in Tamil and English and category are drafted in [store/listing.md](store/listing.md). Missing: contact email and a check of the Tamil. Mention "works fully offline" only after the offline checks pass

### Policy
- [~] Privacy policy drafted in [store/privacy-policy.md](store/privacy-policy.md). Missing: contact email, date and a public address
- [ ] Data safety form, and target audience and Families declarations
- [ ] Confirm that having no parental gate is allowed, including the "Share report" action
- [ ] Music licence: the background track is CC BY-SA 3.0. Replace it or confirm compliance
- [ ] Check that the Licences screen lists every library and asset
- [ ] Developer account "OpenPaper Labs": identity check and closed-testing rules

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

Counts, doubts and review order are in [language-status.md](language-status.md). Each reviewer gets one file from [review/](review/).

- [ ] Letters, words, stories, songs, phrases and labels in all 22 languages. Start with Santali, Kashmiri, Bodo, Manipuri and Dogri
- [ ] Interface texts in all 22 languages, including land names and language names
- [ ] Tamil teacher: worksheet spellings and groups, teaching order, keywords, word meanings, aytham, tricky words, and whether Kili should say a letter's sound or its name
- [ ] The app shows all Tamil stories as approved (`LanguageContent.storyReviewStatus`), although the newer ones are drafts. Show the draft note for them

## 4. Checks on a real phone

- [ ] Try the sound matcher with children's voices and tune it (`TIE_MARGIN`, `STAND_OUT_RATIO`, `MIN_VOICED_FRACTION`), including unvoiced consonants
- [ ] Short and long vowels sound alike to the matcher: add a length check or accept both
- [ ] Listen to every single Tamil letter in the phone's voice
- [ ] Listen to the song chant and the everyday phrases; add `say` where the voice is wrong
- [ ] Speech recognition with the network off, in each language
- [ ] Kili: touching her pauses and resumes the microphone, and she runs smoothly on a slow phone
- [ ] A vowel lesson from start to finish in the non-Tamil languages; all main screens in Hindi and Bengali on the final build
- [ ] Home path at 200% text size and on a tablet
- [ ] Touch-key size and layout of the reading practice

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
