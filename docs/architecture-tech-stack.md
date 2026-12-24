# Architecture and Tech Stack

The table "Current Build vs This Proposal" describes the app as it is. The rest is the longer-term design. Open work is in [TASKS.md](TASKS.md).

## Recommendation

Build a native **Kotlin + Jetpack Compose** Android app using **MVVM at feature boundaries**, **MVI for the read-aloud and adaptive-learning state machines**, and a modular offline-first architecture.

This is the preferred option because speech, accessibility, text segmentation, tablet layouts, Google Play Families requirements, and low-end Android-device support are best handled by platform APIs. The app should avoid a hybrid runtime for the MVP.

## Settled Decisions

- **Offline:** every feature must work 100% offline. Any online feature (cloud speech, downloadable content packs, backup) is optional and used only if the user chooses it.
- **No parent PIN and no parental gate.** The parent area opens directly.
- **No ads, trackers, analytics or crash reporting.**
- **Free jumping to any letter or activity always stays available.** Whether to add a locked path is still open.

## Current Build vs This Proposal

| Area | Proposal | Current build |
|---|---|---|
| Modules | `feature:*` / `core:*` Gradle modules | Single `app` module organised by packages (`core`, `feature`, `ui`) |
| Navigation | Compose Navigation, single activity | Single activity, enum-based screen state in `MainActivity.kt`, drawer menu |
| State | ViewModels, MVI for read-aloud | State held in composables in `MainActivity.kt`; no ViewModels yet |
| Storage | Room + DataStore | SharedPreferences: one progress file per profile and language, one shared file per profile for the streak, daily goal and minutes, and one for the profile list and device settings |
| Profiles | Local profiles with a parent PIN | Local profiles (name + emoji avatar), no PIN by decision |
| Content | Bundled, versioned, validated JSON language packs; shared lesson/exercise behavior in Kotlin | 22 JSON packs, loaded by `LanguageRegistry` and checked by `PackValidator`. Lessons are built by the shared `LessonBuilder`. Tamil letters, words and stories are still in Kotlin |
| Interface language | Android string resources, independent of the learning language | Built: English and 22 languages through per-app locales |
| Audio | Recorded assets first, TTS fallback, provider interface | Android TTS in the pack's locale (`AppAudioEngine`, `PhoneVoice`), and reference sounds made from it; a missing voice is never replaced by another language's. No recordings and no provider interface yet |
| Speech | `SpeechRecognizer` behind a provider interface | `SpeechRecognizerEngine` / `StreamingSpeechListener` plus on-device `AcousticSoundMatcher` and the "I said it!" fallback; offline recognition is preferred (`EXTRA_PREFER_OFFLINE`); no provider interface |
| Adaptive engine | Spaced repetition with attempt records | Not built; progress stores best stars, streak, finished letters and activities, and study time |
| Dependency injection | Yes | None |
| Tests | JVM, Room, Compose UI, accessibility, speech samples | JVM unit tests only |

## Module Split

| Module | Responsibility |
|---|---|
| `app` | Application setup, navigation, dependency injection, window-size configuration |
| `feature:onboarding` | Profiles, language preferences, microphone consent (no parent PIN, by decision) |
| `feature:curriculum` | Letter, syllable, word, phrase, and story lessons; locked learning path and free browsing |
| `feature:readaloud` | Recording flow, word timing, correction overlay, retry flow |
| `feature:gamelayer` | XP, stars, streaks, hearts, rewards, learning path |
| `feature:parent` | Dashboard, goals, reports, profile management |
| `core:curriculum` | Immutable content models and adaptive-learning engine |
| `core:audio` | TTS abstractions, asset cache, playback queue, synchronized highlighting |
| `core:speech` | Recognition abstractions, result normalization, confidence policy |
| `core:text` | Grapheme-aware Tamil segmentation and transliteration helpers |
| `core:data` | Room entities, repositories, DataStore settings, JSON import |
| `core:ui` | Theme, typography, accessibility, responsive layouts |

## State and Navigation

- Use Jetpack ViewModel for profile and repository coordination.
- Use `sealed interface` MVI state/effects for the read-aloud state machine:
  `Idle -> Ready -> Listening -> Evaluating -> Correct -> NeedsCorrection -> Review`.
- Use Compose Navigation with a single-activity host.
- Use `WindowSizeClass` and adaptive grids, with separate one-handed phone and two-pane tablet layouts.
- Keep lesson runtime state recoverable across process death.

## Interface Localization

- Keep the user's interface-language preference separate from the learner profile's learning-language selection.
- Let the user select any of India's 22 Eighth Schedule languages from Settings; persist the choice and apply it throughout the app.
- Put all app-authored interface text in Android `strings.xml` resources. Every locale has every text, and new texts are translated in all 22 languages in the same change. All translations are drafts until a native speaker has reviewed them.
- Resolve app locale changes through Android's per-app language support with compatibility for the supported Android versions. A locale change affects interface text only, not curriculum, learner progress, or speech locale.
- Track resource-key parity and test formatting/plurals, accessibility labels, restart persistence, and RTL layout.

The state of each translation is in [language-status.md](language-status.md).

## Offline-First Data

- **Everything must work 100% offline.** Any online feature is optional and used only if the user chooses it. The manifest stays free of the INTERNET permission unless such a feature is added.
- Bundle the MVP curriculum and approved audio assets with the APK or split install delivery.
- Store learning-language curriculum in bundled, versioned JSON assets, separate from Android string resources used to localize interface labels.
- Load the selected language pack through a repository/registry. Pack data provides units, teaching order, words/meanings, reading prompts, stories, and references to supported exercise templates/assets.
- Keep lesson sequencing, exercise types/renderers, answer evaluation, and progression rules in shared Kotlin code. Every language uses the same reading-based teaching method; only curriculum content and script-specific services vary.
- Load only the active pack, plus the word list of the interface language for meanings, and never on the main thread.
- Learning text runs in its own direction, whichever way the interface runs.
- Import content into Room for local progress or keep the JSON as the source and Room as runtime cache.
- Use repository APIs that can later accept remote content.
- Cache optional cloud assets only after a successful download and integrity check.

The file format is in [language-pack-contract.md](language-pack-contract.md).

## TTS and Audio

**Recommendation:**

1. Pre-record all MVP letter, uyirmei, syllable, and feedback audio with a native Tamil speaker.
2. Use Android `TextToSpeech` with `ta-IN` as the fallback for full words and sentences.
3. Add a provider interface (`System`, `NeuralAsset`, future `Sarvam`/Google/Azure) and route asset-backed items before TTS.
4. Generate supplemental words/sentences only after native-speaker review.

**Trade-offs:** pre-recorded assets provide the most consistent child-facing pronunciation but require larger delivery assets and manual review. Neural/cloud providers can cover expansion faster but introduce cost, connectivity, and privacy concerns. Live TTS remains a fallback and is not acceptable as the sole source for isolated Tamil units.

## Speech Recognition

**MVP recommendation:** Android `SpeechRecognizer` behind a provider interface, plus a controlled comparison layer.

Accept the MVP recognizer result only after normalization, then compare it with the target using Tamil grapheme units and configurable edit/tolerance thresholds. Preserve an in-app `I said it` self-check fallback for low-confidence or no-network cases.

Because the app must work 100% offline, recognition has to run on the device: the offline Tamil language pack, a local/quantized Indic model, the acoustic matcher, and the "I said it" fallback. Evaluate these after a pilot dataset of child voices is available. Cloud recognition may be offered only as an optional extra that the user turns on; it is never required.

Do not expose raw recognition audio or logs unless explicitly configured and consented.

## Tamil Segmentation

Use the Unicode grapheme-break algorithm plus a validated Tamil-specific decomposition pipeline. An initial implementation will use `java.text.BreakIterator`/Unicode grapheme clusters, normalize text, and require a separate dictionary of linguistically approved letter and syllable units.

Tamil segmentation rules must be teacher-reviewed; the app should not infer every syllable boundary solely from Unicode code points or a generic library.

Tests will cover:

- Combining marks and vowel signs
- Base consonant + vowel sign
- Pulli/consonant clusters
- Grantha or special characters where in scope
- Edge cases and normalization

## Learning Engine

Keep scoring deterministic and auditable:

- Track per-unit outcomes: attempts, successes, failures, lapses, and next review time.
- Use minimum accuracy and configurable unlock thresholds.
- Use short spaced-repetition intervals on the first pass and longer intervals after successes.
- Ease difficulty after repeated misses and raise it only after a success streak.
- Never harshly penalize retries or use monetized lives.

Room should store append-only attempt records and derived progress state. The adaptive engine should accept a snapshot and return a result without directly depending on Android or UI classes.

## Security and Families Safety

- No parent PIN or parental gate (decision). The parent area opens directly, and deleting a profile asks for confirmation. Keep the app free of external links, purchases and ads so this stays compatible with Families policy, and re-check the policy before adding any.
- Keep any online feature opt-in and collect only the progress information needed for the experience (all of it stays on the device today).
- No ads, trackers, third-party analytics or crash reporting (a standing decision, not only for the first release).
- Prepare an account-free profile model and an explicit parent/teacher privacy notice.
- Obtain legal and Families-policy review before any account, cloud recording, or analytics feature.

## Testing Baseline

- JVM tests for segmentation, scoring, unlock rules, and spaced repetition.
- Instrumentation tests for Room migrations and repositories.
- Compose UI tests for correction, navigation, and window-size behavior.
- Speech and audio tests using recorded Tamil pilot samples.
- Offline test pass in airplane mode for every screen and feature.
- Accessibility checks for TalkBack, contrast, touch targets, and text scaling.

## Alternatives Considered

| Alternative | Why not the first recommendation |
|---|---|
| Flutter | Cross-platform benefits are limited for a native Android-only MVP; platform speech/TTS integration and low-end Android behavior are still needed. |
| Pure Compose MVI | MVI is suitable for complex state machines but would add avoidable ceremony to CRUD features. MVVM remains the default outside read-aloud. |
| Cloud-only speech/TTS | Violates the offline-first baseline and may expose children's audio unnecessarily. |
| One global Room JSON curriculum blob | Impedes migration, validation, and per-unit progress tooling. |

## Assumptions

- Android-only first release, with phones and tablets.
- Interface in English or any of the 22 languages.
- Indian Tamil is the default audio dialect until the user chooses otherwise.
- The MVP is free and ad-free.
- Every feature works 100% offline; online extras are optional and the user's choice.
- Multiple child profiles are local to the device.

Open questions are listed in [TASKS.md](TASKS.md#open).
