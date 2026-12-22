# BoliMoli — Multi-Language + UI Localization: Autonomous Build Prompt

How to use: open the project in Android Studio / VS Code with Copilot in **agent mode**, make sure `docs/` is readable, and paste the **Kickoff message**. When the agent stops (token/turn limit), paste the **Resume message**. The agent keeps all of its state in `docs/multilang-progress.md`, so nothing depends on the chat history.

**Kickoff message (paste this):**
> Read `docs/copilot-multilanguage-prompt.md` completely and follow it. Start now, work non-stop through the task list, keep `docs/multilang-progress.md` up to date, and do not ask me questions or stop to summarize until you run out of budget.

**Resume message (paste this after any stop):**
> Continue. Read `docs/copilot-multilanguage-prompt.md` and `docs/multilang-progress.md`, do the "NEXT ACTION" recorded there, and carry on non-stop.

---

# MASTER PROMPT (everything below is for the agent)

## 0. Your job and your mode

You are converting **BoliMoli** (Android, Kotlin, Jetpack Compose, single `app` module, package `com.openpaperlabs.bolimoli`) from a Tamil-only phonics app into an app that:

1. can **teach several Indian languages** from data-driven, bundled **language packs** (same lessons, exercises, scoring and reading-based method for every language), and
2. has a **user-selectable interface language** (all 22 Eighth-Schedule languages), independent of the learning language.

The design is already written down. Treat these as the specification, in this order of precedence: this file → `docs/task.multi-language.artifact.md` → `docs/curriculum-design.md` → `docs/architecture-tech-stack.md` → `docs/ux-flows-wireframes.md` → `docs/BoliMoli tasks.md`. Read them first. If this file and an older doc conflict, this file wins; record the conflict in the ledger.

**Operating mode: autonomous and continuous.**
- Do not ask questions, ask for approval, or stop to summarize. All decisions you would normally ask about are pre-made in section 3. For anything else, choose the most conservative option consistent with section 2, write it in `docs/multilang-decisions.md`, and keep going.
- When a task finishes, **immediately start the next one**. Never end a turn after a successful task if budget remains.
- If something needs a human (native-speaker review, a real device, store assets, a licence decision), log it in `docs/multilang-blockers.md`, make the safest possible stand-in, and **move on to the next independent task**. A blocker is never a reason to stop.
- Before your budget runs out (or whenever you feel the context is large), write the ledger (section 4) with an exact NEXT ACTION so a "Continue" message resumes perfectly. Keep the build green at every stop.

## 1. Authorization

The product owner has **explicitly approved** the scope of `task.multi-language.artifact.md` ("Multi-Language Tasks" and "User-Interface Localization"), including the approval gate described there. You may make code changes for everything in this file. You are **not** authorized to: add the INTERNET permission or any network code, add analytics/crash reporting/ads/trackers, add a parent PIN or gate, change `applicationId`, delete or reset user data, ship unreviewed linguistic content as if it were reviewed, or remove the existing Tamil behavior.

## 2. Non-negotiables (carry over from the docs)

- 100 % offline. Packs are bundled in the APK. No downloads.
- No PIN / parental gate / analytics / crash reporting / ads.
- Two ways to learn in every language: the locked path and free jumping.
- **Tamil must behave exactly as today.** Before refactoring, create a golden baseline (Phase 0) and keep it green.
- Learning content lives in **JSON packs**, interface text lives in **Android string resources**, behavior lives in **shared Kotlin**. Never mix them. Never serialize Kotlin class names/callbacks into JSON.
- Spoken feedback and Kili's help lines in the *learning* language (e.g. "சரியாக சொன்னாய்!") are **learning content** → they go in the pack, not in `strings.xml`.
- No linguistic content is "reviewed" until a native reviewer says so. Everything you create for a new language is `reviewStatus: "draft"`. Never fabricate recordings, stroke orders or tracing data; if data is missing the pack declares the exercise unsupported and the shared engine skips it gracefully.
- Never claim a UI language is translated when it is not.

## 3. Pre-made decisions (do not ask; do not revisit unless impossible)

| # | Decision |
|---|---|
| D1 | One app with a language picker; all packs bundled (Option A). |
| D2 | Learning-language order: `ta` (baseline) → `hi` → `mr` → `te` → `kn` → `ml` → `bn` → `gu` → `pa` → `or`; then Devanagari-sharing `ne`, `sa`, `kok`, `mai`, `doi`, `brx` and `as` only if time remains. Urdu/Kashmiri/Sindhi/Santali/Manipuri **learning** content is out of scope (their *interface* localization is in scope). |
| D3 | Keep `applicationId` `com.openpaperlabs.bolimoli` and the display name BoliMoli. |
| D4 | Progress scope: stars, best stars, completed units and study seconds are stored **per (profile, language)**. Streak and daily-goal minutes are **per profile**, shared across languages (practice in any language counts). |
| D5 | Each profile has one active `learningLanguageId` (default `ta`), switchable at any time from the drawer/settings and the dashboard. |
| D6 | Content IDs are namespaced `"<lang>:<localId>"` (e.g. `ta:unit_a`). Legacy un-namespaced IDs are migrated on read, never lost. |
| D7 | Interface language uses Android per-app languages (`AppCompatDelegate.setApplicationLocales` / `LocaleManagerCompat`, with `android:localeConfig`). Default = system language if supported, else English. Persisted by the platform across restarts. Independent of the learning language in both directions. |
| D8 | Draft packs are bundled but **hidden** from the learning-language picker unless Settings → "Preview languages (needs native review)" is on (default off). Tamil is always visible. |
| D9 | Speech: per-language TTS and recognition locale tags in the pack; per-language capability check; fallback is always the "I said it!" button. |
| D10 | Fonts: rely on system fonts where reliable; bundle OFL Noto fonts only for scripts that need it (e.g. Ol Chiki, Meetei Mayek) and where glyph rendering is wrong on test; record APK size impact. |
| D11 | The 22 UI locales: English and Tamil are fully translated. The other 20 get complete key sets with **tracked English fallback values**; translations are deferred. |

## 4. Operating loop and the ledger

Create and maintain **`docs/multilang-progress.md`**:

```
# Multi-language progress ledger
Last updated: <date>   Build: GREEN|RED   Tests: <n passing / n total>
## NEXT ACTION  (exact, one paragraph: file, function, what to do, how to verify)
## Task table   (ID | title | status [ ] [~] [x] [!blocked] | files touched | tests added | notes)
## Decisions log pointer -> docs/multilang-decisions.md
## Blockers pointer -> docs/multilang-blockers.md
```

For **every task**: (1) read the relevant code first (do not guess APIs); (2) make the smallest coherent change; (3) add or update tests; (4) run `gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleDebug` (if you cannot execute Gradle, do a careful static review of every changed file for compile errors and say so in the ledger); (5) fix failures before continuing; (6) update the ledger; (7) commit if git is available (`feat(i18n): …`). Never leave a half-finished migration: keep old and new paths working side by side until the switch-over task, then remove the old path in a separate task.

## 5. Codebase map (verified; use it instead of rediscovering)

- `MainActivity.kt` — single activity, enum-based screen state, drawer, profile/progress wiring.
- `core/curriculum/` — `CurriculumRepository` (generates `ALL_UNITS`: 12 vowels + aytham + 18 mei + 216 uyirmei = 247 `PhonicsUnit`s; `poolFor(unit)`, `findUnitIdForLetter`, `getUnit`; exercise generation is Kotlin), `PhonicsUnit`, `UnitKind` (UYIR, MEI, UYIRMEI, AYTHAM), `TamilReadingPracticeRepository` (+ `assets/curriculum/ta/reading-practice.json`).
- `core/text/` — `TamilTextSegmenter` (graphemes, `PULLI`, `NATIVE/ALL_CONSONANT_STEMS`, `VOWEL_SIGN_MAP`), `TamilSyllableSegmenter`, `TamilTransliteration`, `TamilDictionaryRepository`.
- `core/audio/` — `AppAudioEngine` (TTS fixed to `Locale("ta","IN")`), `TamilSpeechText` (a lone mei such as ல் is spoken with a carrier vowel "இல்" because the Tamil TTS says nothing for a bare consonant — generalize this per script/language).
- `core/speech/` — `SpeechRecognizerEngine` (locale, `evaluateIsolatedSound`, Tamil accepted forms/Latin spellings), `StreamingSpeechListener` (biasing, `silenceMs`), `IsolatedSoundRecorder`, `AcousticSoundMatcher`, `ReferenceSoundBank`, `SoundSiblings` (Tamil short/long twin spellings), `WordMatching` (pulli handling).
- `core/progress/ProgressStore`, `ProgressLogic`; `core/profile/ProfileStore`, `ChildProfile`, `ProfileLogic` (SharedPreferences, one progress file per profile).
- `feature/curriculum/` — `LearningPathScreen`, `LessonScreen`, letter grids (`VowelsScreen`, `ConsonantsScreen`, `ConsonantFamilyScreen` assume Tamil counts), `TestYourKnowledgeScreen`, `TamilReadingPracticeScreen`, `WordIllustrations`.
- `feature/readaloud/` — `ReadAlongController/Tracker/Ui`, `LetterDrillController/Player`, stories, custom text reader.
- `feature/mascot/` — `KiliMascot`, `KiliHelperState`; `core/mascot/KiliCoach` (Tamil help lines).
- `feature/parent/` — dashboard + analytics models (export text says "Phonics-ta-IN").
- Resources: `res/values*/strings_lands.xml` (13 locales, ten keys each), `res/xml/locales_config.xml` (lists 13 locales but the manifest does not reference it yet), `strings.xml` contains only `app_name`. Nearly all UI text is **hard-coded** in Compose (English and Tamil mixed). Theme still named `PhonicstaINTheme`.
- Tests: JVM unit tests under `app/src/test` (ProgressLogic, Profile, KiliCoach, TamilReadingPracticeLogic, ReadAlongTrackerDrill, …).

## 6. Work plan (do in order; each phase has an exit test)

### Phase 0 — Safety net (must be first)
- P0.1 Golden baseline test for Tamil generated from the **current** code: all 247 unit IDs in order, kinds, texts, `poolFor` sizes, the exercise-type sequence for a sample of units (one per kind), dictionary level counts, reading-practice group counts. Store expected values as test resources.
- P0.2 Make sure all existing tests pass; record counts in the ledger.
**Exit:** golden test green and committed.

### Phase A — Language-pack infrastructure (checklist items 1–4 of the doc)
- A1 **Pack contract + JSON schema v1** (`docs/language-pack-contract.md` and a machine-checkable schema): `pack.json` (id, schemaVersion, native + English names, script, direction, locale tags for TTS/STT, font hint, reviewStatus, speech rules such as `loneConsonantCarrier`, `virama`, short/long twin rules, unit-kind display names), `units.json` (generic kinds VOWEL / CONSONANT / SYLLABLE / SPECIAL with per-language display names, base consonant, vowel sign, translit, keyword, imageKey, audioKey, difficulty), `groups.json` (teaching groups and locked-path order), `words.json` (dictionary graded by grapheme length, meanings, imageKey), `stories.json`, `reading-practice.json`, `prompts.json` (spoken feedback, Kili lines, exercise prompts), `exercises.json` (template references only). Stable ID rules (D6). Keep it aligned with `PhonicsUnit`/`LessonExercise`.
- A2 **Language-neutral model, parser, registry, validator** in `core/language/`: `LanguagePack`, `LanguageRegistry` (installed packs + active pack), `PackValidator` (schema version, required fields, unique IDs, references, NFC, prerequisites, grapheme-segmentation agreement, missing assets). Invalid packs fail loudly with actionable messages. Tests for each failure type.
- A3 **Move Tamil into the pack format** (`assets/curriculum/ta/…`), generated from the current Kotlin so nothing is retyped by hand; loaded through the registry. Golden test must still pass byte-for-byte on unit order/prompts/choices.
- A4 **Introduce provider interfaces**: `GraphemeSegmenter`, `SyllableSegmenter`, `Transliterator`, `SoundMatchingRules`, `DictionarySource`, `CurriculumSource`. Wrap the existing Tamil classes as the `ta` implementation (move under `language/ta`, keep behavior). Build one configurable **Brahmic segmenter** (consonant + vowel sign + virama, per-language exceptions) and test it with Tamil first (must equal `TamilTextSegmenter` on the golden word list).
- A5 **Route screens through the active pack**: replace direct `CurriculumRepository` content lookups, hard-coded counts ("247", "18 × 13", "12 + 1") and titles with pack/config values. Generalize the letter grids. Keep Tamil UI identical.
**Exit:** Tamil works end-to-end from JSON; golden + all tests green.

### Phase B — Language selection and per-language progress (items 5–6)
- B1 Add `learningLanguageId` to `ChildProfile` (default `ta`) with a backward-compatible decode.
- B2 Scope `ProgressStore` by (profile, language) per D4; **migration** that moves existing data to `ta` with no loss (unit tests with legacy fixtures, including an unnamespaced-ID case). Deleting a profile deletes all its language progress.
- B3 Learning-language picker (drawer/settings + onboarding entry), respecting D8; language name shown in native script + English; dashboard totals, heat map and export text use the active language's totals/name (remove "Phonics-ta-IN").
- B4 Externalize remaining language-specific content into packs: dictionary/quiz words, stories, read-aloud samples, `KiliCoach` lines, spoken feedback, "Test your knowledge" copy.
**Exit:** switching a profile's language switches content, not screens; Tamil progress intact.

### Phase C — Interface localization (checklist items 1–5 of the UI section)
- C1 **Audit** every hard-coded user-visible string (Compose `Text`, `contentDescription`, dialogs, toasts, snackbars, messages in controllers such as `LetterDrillController`/`ReadAlongController`, parent report text). Produce `docs/ui-string-inventory.md` and the key naming convention (`screen_element_purpose`), with `%1$s` placeholders and `<plurals>` for counts (e.g., "1 day" / "N days", "N letters", "N words").
- C2 Externalize into `values/strings.xml` (English) and `values-ta/strings.xml` (Tamil, carefully written; mark "needs native review" in `docs/translation-status.md`). Replace concatenation with formatted/plural resources. Keep learning-language text out of `strings.xml` (see section 2).
- C3 Create key-complete resource sets for the other 20 languages with `FALLBACK_EN` English values (a generator script `tools/sync_locale_strings.*` that copies missing keys from English and never overwrites real translations). **Resource-folder gotcha:** three-letter codes need the BCP-47 form — `values-b+brx`, `values-b+doi`, `values-b+kok`, `values-b+mai`, `values-b+mni`, `values-b+sat`; two-letter ones use `values-as`, `-bn`, `-gu`, `-hi`, `-kn`, `-ks`, `-ml`, `-mr`, `-ne`, `-or`, `-pa`, `-sa`, `-sd`, `-ta`, `-te`, `-ur`. Keep the existing `strings_lands.xml` files and extend them to all 22 locales with the same ten keys.
- C4 **Interface-language setting + selector** with all 22 (endonyms below, verify rendering), per-app locale APIs with pre-API-33 compatibility (check whether `MainActivity` must become an `AppCompatActivity` and add the `AppLocalesMetadataHolderService` entry); wire `android:localeConfig` to an updated `locales_config.xml` listing all 22; untranslated locales show a clear "English text for now" tag. Learning-language and interface-language changes never affect each other.
- C5 **Validation:** a JVM test (parse the XML) asserting every locale has exactly the English key set, identical placeholders/plural quantities, no empty values; enable lint `MissingTranslation`/`ExtraTranslation` as errors; tests for persistence logic and independence from learning language; RTL review for `ur`, `ks`, `sd` (mirrored layout, icons use `AutoMirrored`, no hard-coded left/right), long-text overflow in the letter grids and the drawer.
- C6 Accessibility pass on touched screens: `contentDescription` from string resources; fix color-only correctness in `ListenAndTapView`; 48 dp targets; reduced-motion respected by `KiliMascot`.
**Interface endonyms (verify):** অসমীয়া, বাংলা, बड़ो, डोगरी, ગુજરાતી, हिन्दी, ಕನ್ನಡ, کٲشُر, कोंकणी, मैथिली, മലയാളം, ꯃꯩꯇꯩꯂꯣꯟ, मराठी, नेपाली, ଓଡ଼ିଆ, ਪੰਜਾਬੀ, संस्कृतम्, ᱥᱟᱱᱛᱟᱲᱤ, سنڌي, தமிழ், తెలుగు, اردو (+ English).
**Exit:** language can be changed live, persists after restart, key parity test green, Tamil/English complete.

### Phase D — Make the shared engines language-neutral
- D1 **Speech**: `AppAudioEngine` and `SpeechRecognizerEngine` take the locale from the active pack; generalize `TamilSpeechText` into a pack-driven rule (lone consonant → carrier vowel + consonant, e.g. Tamil ல் → இல்; define the equivalent for virama-ending consonants in other scripts as pack data); generalize accepted-forms/Latin-spelling logic and `WordMatching` (virama-insensitive matching) and `SoundSiblings` (short/long twins) to pack metadata. Capability check per language with a friendly fallback to "I said it!".
- D2 **Reference sounds/acoustic matching** keyed by language-qualified unit ID; confusable sets from the pack.
- D3 **Reading practice + letter drill** read `reading-practice.json` from the active pack (migrate the Tamil asset, no behavior change); drill uses the pack's carrier rule and hints.
- D4 **Tracing/fonts**: tracing data comes from the pack; if absent, the tracing step is skipped (declared in the pack). Bundle per-script fonts only as in D10. Check glyph sizing for tall scripts.
- D5 Rename leftovers (`PhonicstaINTheme`, "Phonics-ta-IN", Tamil-named shared classes) to language-neutral names without changing behavior.
**Exit:** no `ta`-specific code outside `language/ta` and the Tamil pack.

### Phase E — Prove it with a second language (checklist item 8)
- E1 Create the **Hindi** pack (`hi`, Devanagari): units (vowels, consonants in the traditional varga order, matra combinations, nasal marks), teaching groups, graded word bank with English meanings, a few original short stories (no copied text), reading-practice groups built the same way as the Tamil sheet (letters → 2-3 letter combinations → 4-5 letter words), prompts. `reviewStatus: "draft"`. Add TTS/STT locale `hi-IN`, carrier/virama rules, fonts check.
- E2 Pack contract tests run **parameterized over every pack** (`ta`, `hi`); golden checks for `hi` (letter counts, segmentation on a reviewed word list you create and mark draft).
- E3 End-to-end walk-through test (instrumented/Compose where feasible): pick `hi` with preview on → path → lesson → drill → dashboard; progress is separate from `ta`.
- E4 Repeat for `mr` (reuses the Devanagari engine, only content differs), then `te`, `kn`, `ml`, `bn`, `gu`, `pa`, `or` in D2 order, one at a time, each with its own onboarding checklist from `task.multi-language.artifact.md` and a ledger entry. Anything needing a native reviewer, recordings or real-device speech testing goes to `docs/multilang-blockers.md`.

### Phase F — Hardening and docs (also run whenever other work is blocked)
- F1 Regression: Tamil golden + all tests + lint green; airplane-mode checklist (no network code, no INTERNET permission).
- F2 Size and performance: record APK size per pack; lazy-load packs; no pack parsing on the main thread.
- F3 Update `README.md`, `architecture-tech-stack.md`, `curriculum-design.md`, `ux-flows-wireframes.md`, `task.multi-language.artifact.md` checklists (tick items, record decisions), and write `docs/adding-a-language.md` (how to add a pack + UI locale + the onboarding checklist).
- F4 Final report in the ledger: what is done, what is draft, what is blocked and why.

## 7. Quality rules while you work

- Read before you write: open the file you are about to change; do not assume signatures.
- Prefer data over code branches: `if (language == "hi")` is a bug; read it from the pack.
- One concern per commit; tests with every behavior change; no unrelated refactors.
- Keep Compose state on the main thread, heavy parsing off it.
- Keep user-facing messages short, kind, and non-punitive (the UX docs forbid harsh failure states).
- Out of scope unless trivially adjacent: giving stars/streak/time to non-lesson activities (quiz, stories, vocabulary, custom reader, reading practice). If you touch those screens anyway, route them through the same `recordActivity`-style call and note it in the ledger.
- When you finish everything possible, do **not** stop: re-run Phase F, then pick the next unfinished language in D2 order.

## 8. Definition of done

All checklist items in `task.multi-language.artifact.md` are ticked or logged as blocked with a reason; Tamil is unchanged in behavior; the app offers a live interface-language switch across all 22 locales (English/Tamil complete, others tracked fallbacks); at least one additional learning language (Hindi) runs end-to-end from a draft pack behind the preview switch; the build, unit tests and lint are green; the ledger's NEXT ACTION says what to do next.
