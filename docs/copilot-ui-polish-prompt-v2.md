# BoliMoli — UI Polish v2: "Make it feel like a real kids' game"

This file **replaces** `docs/copilot-ui-polish-prompt.md` (v1). v1 was a generic design-system prompt. v2 is written after looking at screenshots of the app as it is now (after an earlier AI pass), so it starts from the concrete defects and root causes in the code and then sets a much higher visual bar.

**Before you start (human, 1 minute):** copy the 10 screenshots into `docs/ui-reference/before/` (names below). If your agent can view images, it should look at them; if not, the defect list in section 2 is complete enough.

| File | Screen |
|---|---|
| `Screenshot_20261223-084328_BoliMoli.png` | Read Your Own Text |
| `Screenshot_20261223-084158_BoliMoli.png` | Who is learning (no profiles yet) |
| `Screenshot_20261223-084220_BoliMoli.png` | New profile dialog |
| `Screenshot_20261223-084231_BoliMoli.png` | Home / learning path |
| `Screenshot_20261223-084241_BoliMoli.png` | Vowels grid |
| `Screenshot_20261223-084250_BoliMoli.png` | Reading practice groups |
| `Screenshot_20261223-084256_BoliMoli.png` | Letter drill |
| `Screenshot_20261223-084304_BoliMoli.png` | Stories list |
| `Screenshot_20261223-084311_BoliMoli.png` | Story reader |
| `Screenshot_20261223-084321_BoliMoli.png` | Test your knowledge (quiz) |

**Kickoff message (paste this):**
> Read `docs/copilot-ui-polish-prompt-v2.md` completely and follow it. Start now, work non-stop through the phases, keep `docs/ui-polish-v2-progress.md` up to date, and do not ask me questions or stop to summarize until you run out of budget.

**Resume message (paste after any stop):**
> Continue. Read `docs/copilot-ui-polish-prompt-v2.md` and `docs/ui-polish-v2-progress.md`, do the "NEXT ACTION" recorded there, and carry on non-stop.

---

# MASTER PROMPT (everything below is for the agent)

## 1. Goal, mode, and the bar

Turn BoliMoli (Compose, package `com.openpaperlabs.bolimoli`, phonics for Indian languages, Tamil first) from "a web form with rounded corners" into something that, **in a single screenshot, reads as a polished children's learning game**: a living sky-and-meadow world, a real winding map, chunky tactile buttons that look physically pressable, one consistent bold rounded typeface, a mascot who has a place on every screen, clear rewards, zero visual glitches.

Behavior is frozen: same lessons, scoring, navigation targets, data. Only presentation (and layout bugs) change. Existing unit tests stay green.

**Work autonomously and non-stop.** Do not ask questions or stop to summarize. Section 4 pre-makes every design decision. If something needs a human (final artwork, sound effects, a real device), log it in `docs/ui-polish-v2-blockers.md`, use a safe stand-in, and continue. Before your budget ends, write an exact NEXT ACTION into the ledger and leave the build green.

**The squint test (applies to every screen):** blur your eyes; you should see a clear focal point, a clear primary action, consistent color blocks, no dead empty areas, no overlapping things. If a screen fails, it is not done.

## 2. What is wrong today (verified from screenshots and code — fix all of these first)

| # | Symptom in the screenshots | Root cause (file) | Required fix |
|---|---|---|---|
| D1 | A lighter **rectangle** shows behind the rounded corners of every button, card, tile and node (look at the top corners of cards, the hamburger, the path nodes) | `ui/theme/KidsUi.kt`: `drawFaceHighlight()` calls `drawRect` with a gradient from `drawBehind`, **not clipped to the shape** | Clip the face to its shape before drawing the gloss (`Modifier.clip(shape)` then `drawWithContent`) or draw the gloss as a rounded shape |
| D2 | The darker "lip" under cards and buttons is a **detached strip** whose corners do not follow the card shape (28 dp cards get a 22 dp strip) | `KidsDepth`: the lip is a separate `Box` with a hard-coded `RoundedCornerShape(bottomStart=22.dp, bottomEnd=22.dp)` below the face | Draw a base layer with the **same shape** under the face and offset the face up by the lip height (the circle variant already does this; make rectangles do the same) |
| D3 | The star/streak **chips stretch across the whole top bar** (a huge yellow bar with a tiny "★ 0" at its left) | `KidsDepth` non-circle branch uses `Modifier.fillMaxWidth()` internally, so wrap-content controls fill the row | No internal `fillMaxWidth`; width comes from the caller's modifier. Chips wrap their content |
| D4 | **All Latin text is hair-thin** (button labels, subtitles), even where `FontWeight.Bold` is requested | `ui/theme/Type.kt`: `KidsLatin` maps Normal/Medium/Bold/ExtraBold to the **same** `R.font.nunito` file with no variation settings; a variable Nunito defaults to its lightest instance | Use `Font(R.font.nunito, weight, variationSettings = FontVariation.Settings(FontVariation.weight(w)))` per weight (min SDK allows it), or bundle static weights. Verify in a screenshot that Bold is bold |
| D5 | Headings and body text render in a **slab serif** that differs from the rest | `KidsTamil = FontFamily.Default` and un-styled `Text` falls back to the **phone's system font** (it will look different on every device) | Bundle every font used. Define a complete `Typography`; set `LocalTextStyle`; no `Text` without a theme style. Tamil learning text uses a bundled clear Tamil face (e.g. Noto Sans Tamil, subset), Tamil display text may use a bundled rounded Tamil face (e.g. Baloo Thambi 2). Check OFL licences |
| D6 | Two stacked backgrounds: a pale **strip** across the top (status bar + hamburger) and the blue gradient starting below it, with a hard seam | `AppTopBar` sits on `BoliBackgroundLight` while each screen paints `kidsSky()` below | One background painted full-screen behind everything (edge-to-edge); the top bar is transparent on top of it |
| D7 | A big round **hamburger button on every screen**, plus a second round **back button** under it; they eat ~25 % of the screen height | `AppTopBar` shows the menu on every screen; screens add their own back header | One slim top bar per screen: back **or** menu (menu only on Home), title, HUD chips. Max height 64 dp + status inset |
| D8 | The home "path" is **not a path**: tiny green capsules at the center between nodes that zig-zag left/center/right | `LearningPathScreen`: `Row` arrangements + a 22×28 dp `Grass` capsule connector | Replace with a real winding road drawn on a `Canvas` (section 6, Phase 2) |
| D9 | "சொல்" wraps onto two lines inside its node, text color differs from the other nodes | `KidsPathNode`: 32 sp text in a 92 dp circle, no `maxLines`/autosize | Node faces use drawn icons or a single autosized line; consistent ink color rules |
| D10 | The daily-goal card shows a lone green dot — **the progress track is invisible** | `KidsProgressTrack` defaults to a **white track on a white card** | Track color must contrast with its container; always show the track |
| D11 | Quiz screen: ~1000 px of **empty gradient**, the question card at the very bottom, partly off-screen; star chip floating mid-screen | `TestYourKnowledgeScreen` layout (likely `expand`/`weight` inside a scroll or `Arrangement.Center/Bottom`) | Content starts directly under the top bar; question card + answers visible without scrolling on a 1080×2400 phone |
| D12 | Letter drill and story reader: a huge white card that is **mostly empty**; the Kili mascot **sits on top of the "I said it!" button**; progress bar is an invisible hairline | `LetterDrillPlayer`/`ReadAlongUi` + `KiliCorner` overlay with no reserved space | Size the card to the content, center the hero letter, reserve a docked slot for Kili beside the mic, visible 14 dp progress bar |
| D13 | Wrong answers are **red** (`BoliError`), correctness is mostly color; disabled buttons are 45 %-alpha (white text on pale lavender, unreadable) | `KidsChoiceTile`, `KidsDepth(enabled=false)` | Wrong = gentle amber "try again" with an icon, never red. Disabled = a desaturated opaque style with ≥ 4.5:1 text |
| D14 | The Material **AlertDialog and the navigation drawer look like another app** (flat lavender surface, thin text, default radio buttons) | `AppNavigationUi.kt`, profile dialog | `KidsDialog` and a kids-style drawer built from the same components |
| D15 | Emoji used as UI icons (🔥 ★ ☆ in chips, node ★, story cards) render differently per device, look off-style | `KidsChip`, `KidsPathNode`, `KidsStarCoin`, stories | Drawn vector star/flame/lock/check icons for UI; emoji stays only for profile avatars |
| D16 | Muted text on blue (purple titles, gray subtitles) is **low contrast**; lots of text on the gradient | all screens | Titles on the sky use dark ink `#241B4A`; secondary text ≥ 4.5:1; or place text on a white/ribbon surface |
| D17 | Letter tiles in a row have **different heights** (the "அ" tile is shorter) and a lot of dead space below grids | `KidsLetterTile` uses font metrics for height | Fixed tile geometry; text centered with trimmed line height |
| D18 | `ui/theme/Art.kt` is a dump of 80 hex-named constants (`cFF1565C0`) and `Color.kt` mixes pastels, world colors and parent colors | design system | Keep `Art` only as the illustration palette, but give the design system a real semantic palette (section 4, D8) |

## 3. Non-negotiables

1. Behavior frozen (see section 1). Out of scope: logic, scoring, speech/audio engines, data, curriculum. If you find a logic gap, log it in `docs/ui-polish-v2-findings.md`, do not fix it here.
2. 100 % offline: no network code, no INTERNET permission, no remote fonts/images. Bundle everything.
3. Child-safe: no ads, purchases, timers, guilt copy ("you'll lose your streak"), lives/hearts. Failure is a soft "try again".
4. Accessibility: contrast ≥ 4.5:1 (3:1 large text/shapes); touch targets ≥ 56 dp on child screens; never color alone (icon/shape/text too); TalkBack labels from string resources; 200 % font scale without clipping; RTL-safe (`start/end`, `AutoMirrored`); honor system "remove animations" plus an in-app **Animations & sounds** setting.
5. Learning text stays clear: letters/words use the plain Tamil face, never decorative, never obscured.
6. Cheap-phone performance: no big bitmaps, art drawn with Canvas/vectors, scenery cached with `drawWithCache`, no continuous full-screen animation, animations pause off-screen.
7. Original art only; take inspiration from general patterns of good kids' apps, never copy another app's characters, icons, sounds or exact layouts.
8. All new user-visible text goes to string resources (another agent may be localizing; read `docs/multilang-progress.md` if it exists and follow its key conventions). Learning-language text stays in the curriculum.
9. No hard-coded colors, sizes or fonts in screens after Phase 1: everything via tokens/components. A JVM test fails if `Color(0x` appears outside `ui/theme` (a short justified allow-list file is allowed for illustrations).

## 4. Pre-made design decisions (do not ask)

- **D1 Theme:** one light kids theme (child screens stay light even if the phone is dark), complete dark scheme only for the parent area, dynamic color off. Name stays `BoliMoliTheme`.
- **D2 Fonts:** Latin UI = Nunito with real weights (SemiBold 600 / Bold 700 / ExtraBold 800 for UI; never Light). Tamil learning text = bundled Noto Sans Tamil; Tamil display/headings = bundled rounded Tamil face if the licence and look allow, else Noto Sans Tamil Bold. Provide fallbacks. Record APK-size impact.
- **D3 Currency:** stars only. HUD = flame (streak), star count, daily-goal ring.
- **D4 Navigation chrome:** Home shows the HUD and a small menu button; every other screen shows a back button, title and optional HUD. No separate bar strip. Optional bottom navigation only after Phase 6 and only if it changes no behavior.
- **D5 Feedback:** correct = green with check icon; try again = amber with a "retry" icon; no red, no buzzer; light haptics via `LocalHapticFeedback`; a `SoundEffects` interface with no-op default for later.
- **D6 Mascot:** Kili is the guide everywhere (docked slot, never overlapping controls). Boli and Moli are optional simple code-drawn characters for land banners only (flag for design review).
- **D7 Motion:** springy and short (150–350 ms). Celebrations only at real milestones. Every animation has a reduced-motion variant.
- **D8 Palette v2 (adjust only for contrast):**
  - Sky: top `#8FD3FF` → mid `#BFE8FF` → bottom `#F4FBFF`; hills `#9ADF8C`/`#6CC77A`; clouds white 85 %.
  - Brand indigo `#5B3DF5` (lip `#3A22C4`), coral `#FF7A45` (lip `#D4532A`), sunny gold `#FFC83D` (lip `#E09600`), mint `#2FBF71` (lip `#1E8F52`), ocean `#2E9BFF` (lip `#0E6BC4`), teal `#1FA6A0`, pink `#FF6FA5`.
  - Ink `#241B4A`, secondary ink `#4A4468`, card white `#FFFFFF`, card lip `#CFC8EA`, track `#D5E4F5`.
  - Semantic: correct `#2FBF71`/container `#DDF6E8`; try-again amber `#FFB020`/container `#FFF1CF`/ink `#5A3A00`; info ocean; disabled face `#D8DEEA` ink `#6B7489`.
  - Per-land hue pairs (main + soft) taken from the five lands in `res/values/strings_lands.xml`; document the mapping in `docs/ui-design-system.md`.
- **D9 Geometry:** radii: card 28, button 24, tile 24, chip pill; lips: button 8, card 6, chip 5; spacing scale 4/8/12/16/24/32; screen padding 16; touch ≥ 56; content max width 600 dp on tablets (centered).
- **D10 Type scale:** Display 32/40 ExtraBold; Title 24/30 Bold; Heading 20/26 Bold; Body 16/24 SemiBold-ish (Medium); Caption 14/18 SemiBold. Learning: hero letter 96–120 sp, letter tile 40 sp, word chip 26 sp.

## 5. Operating loop and ledger

Maintain **`docs/ui-polish-v2-progress.md`**: `NEXT ACTION` (exact file/function/what/how to verify), task table (ID | task | status [ ] [~] [x] [!] | files | evidence), pointers to decisions/blockers/findings.

For every task: read the files first (never guess APIs) → smallest coherent change → add/adjust previews and tests → run `gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleDebug` (if you cannot run Gradle, statically review for compile errors and say so) → **render and inspect screenshots** (section 6, P0.2) → fix → update ledger → commit if git exists (`feat(ui): …`). Keep old and new paths working side by side until a screen is migrated; never leave the build red at a stop.

## 6. Work plan

### Phase 0 — Evidence harness
- P0.1 Copy-check that `docs/ui-reference/before/` exists; if images are missing, continue anyway.
- P0.2 Add a screenshot test harness (Roborazzi or Paparazzi — build-time only dependency; pick whichever works with the current AGP/Compose versions) that renders every main screen with fake data at 1080×2400 @ 420 dpi (plus 200 % font scale and a tablet size) into `docs/ui-reference/after/<screen>.png`. Add `@Preview`s too. If screenshot libraries cannot run in your environment, write layout assertions instead (Compose test helpers that assert no sibling bounds overlap, nothing outside the parent, minimum target sizes, and that the primary content is within the first 70 % of the screen height) and log the limitation.
- P0.3 Write `docs/ui-polish-v2-defects.md` marking D1–D18 with status.

### Phase 1 — Foundation (fix the root causes)
- P1.1 **Rewrite `KidsDepth`** (keep the public API so call sites keep working). Layered, shape-correct, wrap-friendly:
  ```kotlin
  Box(modifier.graphicsLayer { scaleX = s; scaleY = s }.then(clickMod)) {
      // base: same shape, full height, lip color
      Box(Modifier.matchParentSize().clip(shape).background(lip))
      // face: lifted by the lip, moves down by `press` when pressed
      Box(
          Modifier
              .padding(bottom = lipThickness)
              .offset { IntOffset(0, pressPx) }
              .clip(shape)
              .background(face)
              .drawWithContent { drawContent(); drawGloss(shape) }   // gloss only inside the clip
              .padding(contentPadding),
          content = content
      )
  }
  ```
  Gloss = a soft top highlight plus a 2 dp inner light border. No internal `fillMaxWidth`/`fillMaxSize` (callers choose). Circle, rounded-rect and pill all use the same path. Press = face moves down by the lip height (≤ 6 dp) with a spring; haptic tick. Disabled = opaque desaturated colors from D8.
- P1.2 Fix fonts (D4, D5) and define the full `Typography`, set `LocalTextStyle`, delete every raw `fontSize`/`FontFamily` from screens in favor of text styles (`BoliText.title`, etc.). Screenshot proof that Bold is bold and no system font appears.
- P1.3 **Scaffold:** `BoliScaffold` = edge-to-edge scene background (`SkyScene`) + one transparent top bar (D6, D7) + content area with safe insets and max width. Replace `AppTopBar` usages. Remove the separate strip. Hamburger only on Home.
- P1.4 **`SkyScene` background:** static, cached drawing: vertical sky gradient, soft sun glow, 3–5 clouds, two layers of rolling hills along the bottom. Variants by "world" tint (warm sunrise for reading, dusk-lavender for stories, teal for quiz) while keeping a light, readable look. A `plain` variant (no hills) for text-heavy screens.
- P1.5 Component pass with previews in every state (default/pressed/disabled/correct/try-again): `KidsButton` (primary, secondary, ghost; labels SemiBold+), `KidsIconButton`, `KidsChip` (wrap-content; drawn star/flame icons), `KidsCard`, `KidsStage`, `KidsProgressTrack` (visible track, 14–16 dp, gloss, never invisible), `ProgressRing`, `HudChip`, `KidsChoiceTile` (amber try-again with icon), `KidsLetterTile` (fixed geometry, 0–3 star pips, "new" ribbon), `KidsDialog`, `KidsSheet`/`FeedbackBar`, `KidsRibbon` (section/land banner), `MicButton` (idle / listening with expanding rings / helping), `KiliDock` (reserved slot for the mascot), `StarIcon`, `FlameIcon`, `LockIcon`, `CheckIcon`.
- P1.6 Contrast unit test for declared color pairs; guard test for stray `Color(0x`.
**Exit:** every glitch D1–D7, D10, D13, D15, D16 is gone in a rendered screenshot of the components gallery (debug-only screen listing every component and state).

### Phase 2 — The home map (the "wow" screen)
Replace the card-and-capsule list with a **scrolling world map**:
- Compute node centers on a smooth S-curve (x from about 0.25 to 0.75 of the width, deterministic, equal vertical spacing ~170 dp); draw the road with `Path.cubicTo`: a ~36 dp cream road with a darker 4 dp edge and a dashed highlight line.
- Nodes (88 dp, current 104 dp with a pulsing ring and a gentle bob, paused in reduced motion) sit on the road. Face icon is a drawn icon or a single autosized label (fixes D9); done nodes get a gold rim and 0–3 stars underneath; Kili stands beside the current node with a short greeting bubble.
- Each node has a white **label card** on the side opposite to the road's curve: Tamil title (bold), English caption, small progress. No text overlaps the road.
- Group the seven destinations into the five lands (read `strings_lands.xml` and `docs/curriculum-design.md`; record the mapping). Each land is a section with its own tint, scenery drawn deterministically (trees/bushes/flowers/stones/waves/porch — original, simple shapes) and a `KidsRibbon` banner with the land name.
- HUD: menu button, flame + streak (plural resource), star count, daily-goal ring card ("5 / 15 min") with a visible track and a celebratory state when reached.
- Same data and callbacks as today. Free jumping stays one tap away.
**Exit:** the home screenshot looks like a game map; the squint test passes.

### Phase 3 — Hubs, grids and lists
- Vowels / consonants / uyirmei grids: ribbon section headers per letter kind, fixed-geometry tiles with sound label and star pips, no dead space (grids fill the viewport; bottom padding for system bars), tap feedback (pop + haptic).
- Reading-practice groups: colored cards with a left color strip per family, letters shown as mini tiles (not purple text), counts as chips, progress stars; fix the grey "pressed" look.
- Stories: consistent cards (illustration in a colored circle drawn as a vector/emoji with a fixed frame, grade chips as `KidsChip`, "N sentences" as a quiet label), filter chips with clear selected state.
- Profile screens: drawn avatar frames (circle + lip), the New-profile form as `KidsDialog` with big tiles for avatars (selected = ring + check), disabled Save readable.

### Phase 4 — Lesson, quiz, drill and reader screens
- Common lesson layout: top = close ✕ + thick animated progress bar (+ stars); middle = one centered card sized to its content; bottom = full-width primary button (and the `FeedbackBar` that slides up: green "Great!" with check / amber "Try again" with retry icon, plus the mascot). Content must never be pushed off-screen (fix D11 by finding the actual cause in `TestYourKnowledgeScreen`).
- Letter drill / read-along: hero letter 96–120 sp centered in its tile, row of status chips (green/amber with icons), visible progress bar, `MicButton` (88 dp, listening rings) with `KiliDock` next to it, "I said it!" as a clear secondary button, no overlap anywhere (add layout assertions).
- Story reader: word chips with clear state (current = raised/pulsing border, correct = green, try-again = amber), English lines as a collapsible helper, no giant empty card.
- Read Your Own Text: text field in a `KidsStage` with strong border, balanced action buttons, visible disabled state.

### Phase 5 — Rewards and juice
- Completion screen: stars drop in one by one, streak flame lights with "N day streak", daily-goal ring fills when reached, Kili cheers, buttons "Next" and "Back to map". Replace the current 12-circle confetti with mixed shapes (stars, ribbons, circles), ≤ 40 particles, cached drawing; static variant for reduced motion.
- Micro-interactions: press squish, tile pop, star twinkle, node sparkle, mic rings; all controlled by `BoliMotion` and the Animations setting; haptics via `LocalHapticFeedback`.
- Settings: "Animations & sounds" switches (animations, effects, haptics); the app also obeys the system animation scale.

### Phase 6 — Parent area, drawer, dialogs
- Parent dashboard: calm, neutral surface (`BoliParentCanvas`), same typography and components, charts with readable labels, 48 dp targets, full heat map (paged/scrollable), no game effects.
- Kids-style drawer (header with avatar, name, stars; large rounded items with icons; sections as colored ribbons) and the language picker as a `KidsSheet` instead of a default `AlertDialog`.
- Optional bottom navigation only if clean; otherwise skip and record why.

### Phase 7 — Verification and polish loop (repeat until the budget ends)
Render every screen (phone, 200 % font, tablet, RTL) and judge it against the screen checklist below; fix; re-render. Also: dark-mode review of the parent area, text-expansion test (+40 % length), accessibility sweep (contrast, targets, TalkBack order, color-only cues), performance check (recomposition on the map, off-screen animations paused), APK-size note.

## 7. Per-screen acceptance checklist

A screen is done only if all of these are true in its rendered screenshot:
1. One clear focal point and one obvious primary action, visible without scrolling.
2. No area of a card/screen is more than ~25 % empty.
3. No overlapping controls; mascot never covers an interactive element.
4. Every text uses a theme style (bold where intended), is ≥ 4.5:1 contrast and fits at 200 % scale.
5. Every button has a visible lip, press state and disabled state; no rectangular gloss artifacts; wrap-content chips.
6. Correct/try-again are shown by icon + color + text; no red.
7. Same top-bar position and size as the other screens; no duplicate back/menu buttons.
8. Spacing only from the scale; radii only from D9.
9. Looks intentional next to the Home map (same palette, type, shapes).

## 8. Rules while you work

- Read before you write; use the real signatures. Prefer refactoring the existing `Kids*` components over creating parallel ones (keep call sites compiling; migrate screens, then delete dead code).
- One concern per commit; previews/tests with each change; do not touch state holders, controllers or repositories except tiny additive hooks, noted in the ledger.
- Keep animations cheap (`graphicsLayer`/`drawWithCache`), compose state on the main thread, no heavy work in composition.
- Gentle, short, child-friendly copy in string resources.
- When everything is done, do not stop: start another Phase 7 pass on the screens that scored lowest.

## 9. Definition of done

All of D1–D18 are fixed and verified in rendered screenshots; Home is a real winding world map with HUD; every screen passes the checklist; one font system (bold, bundled, no system-font leaks); one scaffold and one top bar; dialogs/drawer match the kids style; rewards and motion exist with reduced-motion variants; guard, contrast and layout tests exist and pass; all existing tests, lint and build are green; the ledger lists what is blocked (final art, sound effects, design review) and what to do next.
