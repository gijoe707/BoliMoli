# BoliMoli — Fix the home map: overlapping text + icons that follow the learning language

**Paste this as the kickoff message:**
> Read `docs/copilot-fix-map-overlap-prompt.md` completely and do everything in it now, in order, without asking me questions. When all phases are done, run the verification steps and report only what changed and the evidence.

---

# TASK (for the agent)

## 1. The bug

On the Home map (`feature/curriculum/LearningPathScreen.kt`), the label card next to every stop shows **two texts drawn on top of each other**: the Tamil title (for example "உயிர்") and the English caption ("Vowels - 12 sounds + ஃ") sit at the same position, so both are unreadable. The same happens for every stop (உயிர், மெய், வாசிப்பு, சொற்கள், கதைகள், சோதனை, என் உரை).

**Root cause (confirmed in the code):** the label is written as

```kotlin
KidsCard(modifier = ...) {
    Text(text = stop.tamil, ...)
    Text(text = stop.english, ...)
}
```

but the content lambda of `KidsCard` → `KidsDepth` is a **`BoxScope`**. Two `Text`s that are direct children of a `Box` are stacked in the same spot. They need a `Column`.

This is a *class* of bug, not a one-off: any `KidsCard { }`, `KidsStage { }`, `KidsDepth { }`, `KidsChip` or other `BoxScope` content block that contains more than one sibling composable will overlap them.

## 2. Secondary collisions visible in the same screenshots (fix them too)

1. The label cards are placed at a fixed offset (`y + nodeSize/2 - 8.dp`, `x - 150.dp`), so they sit **on top of the road and on the node's lower edge**.
2. The land ribbons ("Vowel Grove", "Echo Forest", …) are full-width white bars that **cut across the road**; the road appears from underneath them.
3. Decorative green circles and clouds are drawn **behind text** (a green dot sits behind the "Vocabulary and speech" label; clouds sit behind the "தமிழ் — Tamil" title).
4. Every position is a hard-coded `dp` constant (`step = 176.dp`, `banner = 56.dp`, `48.dp`, `150.dp`), so **larger fonts or longer translated text will overlap again**.
5. Captions wrap badly ("Vowels - 12 sounds + ஃ" breaks before ஃ); the Tamil title is allowed to be larger than its box.
6. The last label is cut off by the bottom edge and the Kili mascot can land on top of a label or the HUD.

## 2b. Second bug: the map ignores the learning language

The screenshot shows the active learning language is **Kannada** (the title reads "ಕನ್ನಡ — Kannada"), but every stop on the map still shows **Tamil** letters and words: the node faces அ, க, வா, சொல், கதை, ?, உரை and the labels உயிர், மெய், வாசிப்பு, சொற்கள், கதைகள், சோதனை, என் உரை. Only the title uses the pack.

**Root causes (confirmed in the code):**
1. `LearningPathScreen.kt` builds its `PathStop` list from **hard-coded Tamil literals** (`PathStop("அ", "உயிர்", …)`) and Tamil default captions (`"Vowels - 12 sounds + ஃ"`, `"Consonants - 18 letters x 13 sounds each"`). `MainActivity.kt` only passes `learningLanguageTitle` from the pack; it passes nothing else about the language.
2. The "done" ticks come from `ProgressLogic.vowelsComplete(...)`, `consonantsComplete(...)` and `completedFamilyIndexes(...)`, which assume **Tamil unit IDs** (`unit_a`, …). For `kn:unit_v_1`-style IDs they can never become true, so ticks and stars on the map are wrong for every non-Tamil language.
3. The same Tamil-literal habit very likely exists in other chrome (menu, drawer, screen headers, quiz header). It must be found and fixed, not only on the map.

Packs already contain what is needed: `assets/curriculum/<lang>/units.json` has units with `kind` (`VOWEL`, `CONSONANT`, …) and `text`; `pack.json` has `nativeName`, `script`, speech rules. Titles for the hubs are missing from the pack and must be added.

## 3. Work plan (do in order)

### Phase A — Fix the cause
- A1. In `LearningPathScreen.kt` wrap the two label texts in a `Column(verticalArrangement = Arrangement.spacedBy(2.dp))`. Tamil title: `maxLines = 1`, `softWrap = false`, `overflow = Ellipsis`. English caption: `maxLines = 2`, `overflow = Ellipsis`.
- A2. **Make the component API safe so it cannot happen again.** Change `KidsCard` and `KidsStage` (in `ui/theme/KidsUi.kt`) so their `content` is a **`ColumnScope`** block (wrapped in a `Column` that fills the card's inner width). Keep a separate `KidsCardBox` (BoxScope) only for the few call sites that really need `Modifier.align(...)`. Fix every call site the compiler flags. For `KidsDepth` itself, document in KDoc that its content is a `BoxScope` and must contain a single child.
- A3. **Audit the whole app** for the same pattern. Search every `.kt` file under `app/src/main/java` for `KidsCard`, `KidsStage`, `KidsDepth`, `KidsChip`, `KidsLetterTile`, `KidsChoiceTile`, `KidsPathNode`, and any custom `Box {` with two or more `Text(` children that are not wrapped in `Column`/`Row`. Fix each. List every fixed site in `docs/overlap-audit.md`.
- A4. Remove the `@Suppress("UNUSED_PARAMETER")` crutch if any parameter is really unused; do not hide real problems.

### Phase B — Rebuild the map layout so nothing can collide
Replace the fixed-offset layout with a **measured** layout:
- B1. Each stop becomes one row that is measured, not positioned by magic numbers: `[node] + [label card]` side by side, with the label on the side that has more free width (left if the node is in the right half, otherwise right), width = at most 55 % of the map width, height = whatever the text needs (it may grow at 130 % / 200 % font scale).
- B2. Vertical spacing comes from the measured row heights plus a fixed gap (24 dp). Remove `step`, `banner`, `topPad` constants that assume a content height. A custom `Layout` (or a `Column` with `onGloballyPositioned`) records each node's measured center; the road is then drawn **behind** the content through those centers (`drawBehind`), so it always passes through the real node centers.
- B3. The label must **never overlap the road**: place it beside the node, not below it. Required clearance between a label's rectangle and the road's centerline: ≥ half the road width + 8 dp. If the chosen side would violate this, use the other side; if both would, increase the gap and re-measure.
- B4. Land ribbons: compact pill/banner centered over the road, width = fit-to-content (max 70 % of the width), drawn **above** the road with a small gap (road starts below it and ends above the next one). They must not be full-width bars.
- B5. Decorations (bushes, flowers, clouds, hills) are drawn on a layer **below** the road and labels, and are placed only in the "free zones" (outside every label, node, ribbon and the title's rectangle, each inflated by 12 dp). If a decoration would intersect a text rectangle, skip or move it. Replace the plain green discs with simple bush/tree shapes.
- B6. Kili stands beside the current node on the side opposite the label, inside the screen width, and never overlaps the HUD, the label, or the Today card. If there is no room, show her above the node.
- B7. The title "தமிழ் — Tamil" and the Today card sit in a text-safe zone: no clouds behind the title. Keep the road starting below the Today card with a 16 dp gap.
- B8. The whole map has bottom padding for the system gesture bar, and the last label is fully reachable by scrolling.

### Phase C — Make overlaps impossible to reintroduce
- C1. Give every map element a `Modifier.testTag` (for example `map_node_<id>`, `map_label_<id>`, `map_ribbon_<land>`, `map_kili`, `map_title`, `map_today`). Add a Compose UI test (`androidx.compose.ui.test`) that renders the map with fake data and asserts, using `getBoundsInRoot()`, that **no two tagged rectangles intersect** (except a node and its own halo/star decoration), that every label's text node `hasNoClippedText`-style check passes (the text bounds lie inside its card), and that nothing extends outside the screen width. Run it at font scales 1.0, 1.3 and 2.0, at 360 dp and 600 dp widths, and with a longer pseudo-localized caption (+40 % length).
- C2. Add a JVM test that scans `app/src/main/java` and fails if it finds a `KidsDepth {`/`KidsCardBox {` content block with two or more direct `Text(` calls that are not inside a `Column`/`Row`/`FlowRow` (a best-effort source check; document its limits in the test).
- C3. Add the same bounds-overlap helper as a reusable test utility (`assertNoOverlap(tags…)`) and use it in tests for the other screens that mix cards and text (Home, reading-practice groups, story list, letter drill, quiz, profile picker).

### Phase D — Verify with evidence
- D1. Run `gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleDebug` and the new UI tests (`:app:connectedDebugAndroidTest` if a device/emulator is available; otherwise use Robolectric or the screenshot harness if the project has one; if none can run, say so and rely on a careful static review).
- D2. If a screenshot tool (Roborazzi/Paparazzi) exists in the project, render the Home map at 1080×2400 @ 420 dpi for: normal text, 200 % font scale, and a tablet width. Save PNGs to `docs/ui-reference/after/home-map-*.png` and describe in `docs/overlap-audit.md` what each shows.
- D3. Final report: list of files changed, the root cause, the audit result (number of sites fixed), test names, and anything you could not verify.

### Phase E — The map follows the learning language (do not skip)
- E1. **Add hub data to every pack.** New file `assets/curriculum/<lang>/hubs.json` (schemaVersion 1) with one entry per stop: `vowels`, `consonants`, `reading`, `words`, `stories`, `quiz`, `ownText`; each has `title` (in the **learning language's script**), optional `icon` (a letter glyph, at most 2 grapheme clusters) and `reviewStatus`. Update `PackJsonParser`, `PackValidator` and `LoadedPack` (add `hubs`). Validator rules: every title non-empty, NFC, written in the pack's own script (check `Character.UnicodeScript`, e.g. no Tamil characters in the Kannada pack); any `icon` is at most 2 grapheme clusters and, for `vowels`/`consonants`/`reading`, must equal the text of a unit in that pack. Seed the five installed packs with these **draft** titles (mark `reviewStatus: "draft"`, log in `docs/multilang-blockers.md` that a native reviewer must check them):

  | hub | ta | hi | te | kn | ml |
  |---|---|---|---|---|---|
  | vowels | உயிர் | स्वर | అచ్చులు | ಸ್ವರಗಳು | സ്വരാക്ഷരങ്ങൾ |
  | consonants | மெய் | व्यंजन | హల్లులు | ವ್ಯಂಜನಗಳು | വ്യഞ്ജനങ്ങൾ |
  | reading | வாசிப்பு | पढ़ना | చదవడం | ಓದು | വായന |
  | words | சொற்கள் | शब्द | పదాలు | ಪದಗಳು | വാക്കുകൾ |
  | stories | கதைகள் | कहानियाँ | కథలు | ಕಥೆಗಳು | കഥകൾ |
  | quiz | சோதனை | परीक्षा | పరీక్ష | ಪರೀಕ್ಷೆ | പരീക്ഷ |
  | ownText | என் உரை | मेरा पाठ | నా పాఠ్యం | ನನ್ನ ಪಠ್ಯ | എന്റെ വാചകം |

  Node faces: letter hubs use the language's own letters (`vowels` = first `VOWEL` unit, `consonants` = first `CONSONANT` unit, `reading` = a consonant + vowel-sign unit if the pack has one, otherwise the first two letters of the first reading-practice word). **Activity hubs (`words`, `stories`, `quiz`, `ownText`) use drawn vector icons** (speech bubble, book, question mark/trophy, pencil), identical for every language, so no wrong script can ever appear on them. If `hubs.json` is missing or a field is blank, derive the same values from the units by the rules above; never fall back to Tamil for a non-Tamil pack. For Tamil keep today's values exactly.
- E2. **Remove every Tamil literal from `LearningPathScreen.kt`** (stops, default captions, `learningLanguageTitle` default). Replace the hard-coded `PathStop(...)` list with a `hubs: List<HubSpec>` parameter (`HubSpec(id, faceText?, faceIcon?, title, caption, completed, stars, onClick)`), built by a **pure, unit-testable function** `HomeHubs.build(pack, strings, progress)` (in `core/language` or `feature/curriculum`) and called from `MainActivity.kt`. Keep the callbacks and navigation exactly as today.
- E3. **Captions are interface-language text with counts from the pack**: add plural string resources, for example `ui_hub_vowels_caption` ("%1$d vowels"), `ui_hub_consonants_caption` ("%1$d consonants"), `ui_hub_reading_caption`, `ui_hub_words_caption`, `ui_hub_stories_caption`, `ui_hub_quiz_caption`, `ui_hub_own_text_caption`. Counts: vowels = number of `VOWEL` units, consonants = number of `CONSONANT` units, words/stories = sizes in the pack. For Tamil keep the richer caption ("12 vowels + ஃ", "18 letters × 13 sounds") by using separate resources selected for `ta`, not by hard-coding. Every caption is one string with correct plural forms and may wrap to two lines without overlapping (Phase B).
- E4. **Language-aware progress for the map.** Add pure functions (for example `PackProgress.vowelsComplete(pack, genuineCompletedUnitIds)`, `consonantsComplete(...)`, `starsFor(hub)`), computing completion from the **active pack's unit IDs**; use them in `MainActivity.kt` instead of the Tamil-ID functions when the active language is not Tamil (Tamil keeps its existing results). Unit tests: completing all `kn` vowel units ticks the Kannada vowel node and no other language's; Tamil results unchanged.
- E5. **Audit and fix all other Tamil-literal or hard-coded-language chrome.** Known suspects (check each, fix those that are wrong for non-Tamil languages): `ui/nav/AppMenu.kt` and `AppNavigationUi.kt` (`titleTamil`, `DestinationLabel`, `chromeTitle`), `VowelsScreen`/`ConsonantsScreen`/`ConsonantFamilyScreen` titles and subtitles, `TamilReadingPracticeScreen` headers ("வாசிப்புப் பயிற்சி", "எழுத்துப் பயிற்சி", "சொல் பயிற்சி"), `TestYourKnowledgeScreen` ("கேள்வி"), profile picker ("யார் கற்கிறார்கள்?", "வரவேற்கிறோம்!"), `ParentDashboardScreen`, `KiliCoach` lines, read-aloud and custom-reader headings. Rule: **text in the learning language comes from the pack; every other word comes from string resources in the interface language; no Tamil characters in Kotlin outside the Tamil language classes and tests.** Record every site in `docs/overlap-audit.md` (use it as the log for both audits) with its fix.
- E6. **Guard tests.**
  1. A JVM test that scans `app/src/main/java` for characters in the Tamil Unicode block (U+0B80–U+0BFF) and fails for any file that is not on `app/src/test/resources/tamil-literal-allowlist.txt`. Start the allow-list with today's offenders (Tamil-specific classes such as `TamilTextSegmenter`, `TamilSyllableSegmenter`, `TamilTransliteration`, `TamilSpeechText`, `CurriculumRepository`, Tamil dictionary/reading files, `KiliCoach` if not yet migrated); the list may only shrink, and the test prints which entries became unnecessary.
  2. A pack test (parameterized over `ta`, `hi`, `te`, `kn`, `ml`): the hub icons/titles exist, are in the pack's script, letter-hub icons equal real unit texts, and no title contains characters from another pack's script.
  3. A Compose test that renders the map for `kn` and for `ta` and asserts: the vowel node's text is `ಅ` (kn) / `அ` (ta), no Tamil characters appear anywhere in the kn tree, the labels' titles are the kn titles, and the ticks follow the active language.
  4. A test that switching the learning language from the drawer rebuilds the hub list (new icons, titles, captions, scroll position reset).
- E7. Update `docs/curriculum-design.md` / `docs/adding-a-language.md` (or create the latter) so that adding a new language requires `hubs.json`, and mention the validator rules.

## 4. Rules

- Behavior is frozen for Tamil: same stops, same callbacks (`onOpenVowels`, `onOpenConsonants`, …), same navigation. Phase A–D change layout and the component API (A2) only; Phase E additionally makes the hubs, icons, captions and completion ticks follow the active learning language (Tamil results must stay identical).
- No hard-coded colors, text sizes or fonts in the screen; use the existing tokens and `BoliText` styles. All user-visible text stays in string resources (captions that are still hard-coded English in `LearningPathScreen.kt` — "Grouped letters, then words", "Vocabulary and speech", "Stories to read along", "Speech and meaning quiz", "Paste your own text" — move to `strings.xml`, keep keys consistent with the existing `ui_*` keys).
- Touch targets stay ≥ 56 dp; node and label are one tappable group; TalkBack reads "title, caption" once.
- Do not touch state holders, repositories or speech/audio code, **except** for the pack parser/validator/`LoadedPack`, the pure progress helpers and the `MainActivity.kt` wiring that Phase E explicitly requires.
- Do not stop until Phases A–E are done and the build and tests are green.
