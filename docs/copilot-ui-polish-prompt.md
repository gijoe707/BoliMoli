# BoliMoli — Game-Like UI Polish: Autonomous Build Prompt

How to use: open the project in Copilot **agent mode** and paste the **Kickoff message**. After any stop (token/turn limit) paste the **Resume message**. All state lives in `docs/ui-polish-progress.md`, so the chat history does not matter.

**Kickoff message (paste this):**
> Read `docs/copilot-ui-polish-prompt.md` completely and follow it. Start now, work non-stop through the phases, keep `docs/ui-polish-progress.md` up to date, and do not ask me questions or stop to summarize until you run out of budget.

**Resume message (paste this after any stop):**
> Continue. Read `docs/copilot-ui-polish-prompt.md` and `docs/ui-polish-progress.md`, do the "NEXT ACTION" recorded there, and carry on non-stop.

---

# MASTER PROMPT (everything below is for the agent)

## 0. Goal and mode

Make **BoliMoli** (Android, Kotlin, Jetpack Compose, package `com.openpaperlabs.bolimoli`, a phonics app for Indian-language letters; Tamil first) look and feel like a polished kids' learning **game**: one consistent design system, a playful world-map learning path, chunky tactile controls, a friendly mascot who reacts, rewarding but gentle feedback, and celebrations. It must stay calm, readable and accessible for young children, and keep every learning behavior exactly as it is.

**Operate autonomously and continuously.** Do not ask questions or stop to summarize. All decisions you would ask about are pre-made in section 3; for anything else pick the most conservative option consistent with section 2 and record it in `docs/ui-polish-decisions.md`. When a task finishes, immediately start the next. If something needs a human (final artwork, sound effects, a real device, a design review), log it in `docs/ui-polish-blockers.md`, use a safe stand-in, and move on. Before your budget runs out write an exact NEXT ACTION into the ledger and leave the build green.

Read these first: `docs/ux-flows-wireframes.md`, `docs/curriculum-design.md`, `docs/BoliMoli tasks.md`, `docs/architecture-tech-stack.md`. If `docs/multilang-progress.md` exists, another agent is localizing the app: read it, do not collide with it (see 2.9).

## 1. Scope

In scope: theme and tokens, typography, shapes, motion, reusable components, every screen's look and layout, the learning-path home as a game map, HUD (streak, stars, daily goal), feedback and celebration moments, mascot placement and reactions, empty/loading/error states, icons and illustration consistency, dark mode, tablets, accessibility, UI tests/previews.

Out of scope: changing lesson logic, scoring, speech/audio engines, data formats, curriculum content, adding network code, accounts, ads, purchases, analytics, a parent PIN. If you find a logic gap while working (for example, a screen not recording progress), do **not** fix it here: log it in `docs/ui-polish-findings.md`.

## 2. Non-negotiables

1. **Behavior is frozen.** Same lesson order, same exercise types, same scoring (stars, streak, study time), same navigation destinations. Only presentation changes. Existing unit tests must stay green.
2. **100 % offline.** No network calls, no INTERNET permission, no remote fonts/images/Lottie. Everything is bundled.
3. **Child-safe design.** No ads, no purchases, no countdown timers or fake urgency, no guilt messages ("you'll lose your streak!"), no hearts/lives, no punishing failure state. A wrong answer is a gentle "try again" in amber, never a red cross-and-buzzer. Rewards are stars only (plus streak and daily-goal progress); do not add a new currency or XP.
4. **Accessibility first.** Text contrast ≥ 4.5:1 (3:1 for large text and UI shapes); touch targets ≥ 48 dp (56 dp on child screens); never convey correct/wrong by color alone (add an icon, shape or text); respect the system "remove animations" setting and add an in-app **Animations & sounds** switch; everything usable at 200 % font scale; TalkBack descriptions from string resources; RTL-safe layouts (use start/end, `AutoMirrored` icons).
5. **Learning clarity beats decoration.** Letters the child must learn (letter tiles, big letters, words) use a plain, clear, canonical letterform font, never a decorative one, and are never obscured by effects.
6. **Performance on cheap phones.** No big bitmaps; draw art with vectors/Canvas/shapes; avoid overdraw and continuous full-screen animation; animations stop when the screen is not visible; keep APK growth small (record sizes).
7. **Original art only.** Take inspiration from general patterns of good kids' apps (map path, chunky buttons, progress rings), but do not copy any specific app's characters, icons, sounds or exact layouts. Check the licence of anything in `docs/icons.zip` before using it; if unknown, do not use it.
8. **No hard-coded colors, dimensions or fonts in screens** after Phase 2: they come from the design system. A JVM test must fail if `Color(0x` appears outside `ui/theme`.
9. **Coordinate with localization.** All new user-visible text goes into string resources (`values/strings.xml`), never hard-coded; learning-language text (letters, words, spoken feedback) stays in the curriculum. If the multi-language ledger exists, add your keys using its conventions and do not rename keys it created.

## 3. Pre-made decisions (do not ask)

| # | Decision |
|---|---|
| D1 | **Single brand theme, light by default, complete dark scheme.** Dynamic (wallpaper) color is **off** so the brand stays consistent. Theme name: `BoliMoliTheme` (replace `PhonicstaINTheme`). |
| D2 | **Fonts:** a rounded display font for headings, buttons and HUD (bundle an OFL font that covers the app's scripts; Baloo-family fonts are candidates: verify licence and glyph coverage, and record the APK size), and a **clear, plain font for all learning text** (letters, words, sentences), e.g. Noto Sans for the script in use. Provide fallbacks; never rely on downloadable fonts. |
| D3 | **Currency:** stars only. HUD shows streak flame, star total and a daily-goal ring. |
| D4 | **Navigation:** keep the current drawer/enum navigation until Phase 4; then add a simple bottom bar (Learn, Practice, Stories, Me/Parent) only if it does not change behavior. Parent area stays one tap away, with a calmer, more neutral look than the child screens. |
| D5 | **Sound and haptics:** haptic feedback through Compose (`LocalHapticFeedback`) for taps, correct, and level-up; a `SoundEffects` interface with a no-op default and hooks at the right moments, so recorded effects can be added later (log as a blocker). Never play sounds over the app's speech. Background music, if present, must be easy to switch off in Settings. |
| D6 | **Mascot:** Kili stays the guide. Boli and Moli (named in the docs) may be added as simple, code-drawn characters consistent with Kili's style, used sparingly (world headers, empty states). Flag them for design review. |
| D7 | **Motion language:** springy but short (150–400 ms), small scale-ups on selection, celebratory bursts only at real milestones (lesson complete, daily goal, new streak day), a reduced-motion variant for everything. |
| D8 | **Starting palette (verify contrast, then adjust):** brand indigo (matches Kili) as primary, warm coral/orange accent, warm cream surfaces, star gold `#FFC531`, "correct" green, "try again" amber with dark text, soft neutrals. Each of the five lands (Vowel Grove, Echo Forest, Joining Island, Letter Porch, Playground hub — see `res/values/strings_lands.xml`) gets its own hue pair (main + soft) used for its map section, nodes and header. Keep one semantic set (correct / try-again / info / disabled) shared across the whole app. |

## 4. Operating loop and ledger

Create and maintain **`docs/ui-polish-progress.md`**:

```
# UI polish ledger
Last updated: <date>   Build: GREEN|RED   Tests: <passing/total>
## NEXT ACTION (exact file, function, what to do, how to verify)
## Task table (ID | task | status [ ] [~] [x] [!blocked] | files | previews/tests | notes)
## Pointers: decisions, blockers, findings, inventory
```

For every task: (1) open and read the files you are about to change; never guess APIs; (2) make the smallest coherent change; (3) add or update `@Preview`s (light, dark, 200 % font scale, RTL) and tests where useful; (4) run `gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleDebug` (if you cannot run Gradle, statically review every changed file for compile errors and say so in the ledger); (5) fix failures before moving on; (6) update the ledger; (7) commit if git is available (`feat(ui): …`). Keep old and new styling paths working side by side until a screen is fully migrated.

## 5. What exists today (verified; use it, don't rediscover)

- Theme: `ui/theme/Color.kt`, `Theme.kt`, `Type.kt` are Android Studio template leftovers (Purple40 `6650A4` etc.), theme named `PhonicstaINTheme`, dynamic color enabled; `colors.xml` has template colors. A few tokens exist (for example `BoliPurple`), but **hundreds of screen-level literals** are used instead: Material-baseline purples (`6750A4`, `21005D`, `EADDFF`, `F3EDF7`), greens (`2E7D32`, `E3F5E5`), yellows (`FFEE58`), greys, all with hard-coded light backgrounds. Dark mode and wallpaper theming therefore clash with the screens.
- Navigation: single activity (`MainActivity.kt`), enum screen state, drawer menu.
- Screens (all in `feature/…`): `LearningPathScreen` (card list with a streak/stars header, Parent card, lessons), `LessonScreen` (exercise views: listen-and-tap, tracing, say-letter, letter-meaning; completion view), letter grids (`VowelsScreen`, `ConsonantsScreen`, `ConsonantFamilyScreen`), `TestYourKnowledgeScreen`, Vocabulary speech, stories/read-aloud (`ReadAlongUi`, `ReadAloudScreen`, custom reader), reading practice (`TamilReadingPracticeScreen`, `LetterDrillPlayer`), profile pickers, parent dashboard (`ParentDashboardScreen`).
- Mascot: `feature/mascot/KiliMascot.kt` (code-drawn Canvas, moods idle/cheer/…, `KiliCorner`, `KiliCheer`, `KiliBubble`), `KiliHelperState`.
- Art: `feature/curriculum/WordIllustrations.kt` (code-drawn Canvas pictures by key), `res/drawable-nodpi/tamil_handwritten_vowel_reference.png`, `docs/icons.zip`.
- Known UI problems to fix: correctness shown by color only in `ListenAndTapView`; Kili ignores the reduced-motion setting and has an English-only description; some controls under 48 dp (dashboard "Practice" button 36 dp, heat-map cells 44 dp); "1 Days" pluralization in the header; stale "PIN Gate" label on the Parent card (there is no PIN); home screen has no daily-goal indicator and the streak is shown without celebration; lesson completion shows stars only; heat map in the parent dashboard shows only the first 48 of 247 letters.

## 6. Work plan (in order; each phase has an exit test)

### Phase 0 — Inventory
- P0.1 Write `docs/ui-inventory.md`: every screen and shared composable, its file, the literals it uses (count of `Color(0x`, hard-coded `dp`/`sp` families), and which of the section-5 problems it has.
- P0.2 Add `@Preview`s for every screen using fake data (light + dark + 200 % + RTL) so progress can be reviewed without running the app.
**Exit:** inventory + previews compile.

### Phase 1 — Design system (`ui/theme`, `ui/components`)
- P1.1 **Tokens:** `BoliColors` (brand, semantic correct/try-again/info/disabled, five land palettes, surfaces, text, star gold) mapped into Material 3 `lightColorScheme`/`darkColorScheme`, plus a custom `CompositionLocal` for the extras; `BoliTypography` (display/heading/body/label scales; separate learning-text styles per D2); `BoliShapes` (large radii: 16/24/32 dp); `BoliSpacing` (4, 8, 12, 16, 24, 32) and `BoliDimens` (touch 48/56 dp, icon sizes, tile sizes); `BoliMotion` (durations, springs, a `rememberReducedMotion()` helper that reads the system animation scale and the in-app switch).
- P1.2 **Rename and clean:** `BoliMoliTheme`, delete template colors/styles, remove dynamic color, wire status/navigation bar colors for edge-to-edge.
- P1.3 **Component library** with previews and semantics, each with states (default, pressed, disabled, correct, try-again, locked): `BoliButton` (chunky, flat colored face with a darker bottom edge that squishes when pressed; primary / secondary / ghost / danger-free), `BoliIconButton`, `BoliCard`, `BoliChip`, `LetterTile` (neutral / current / correct / try-again / skipped, always with an icon or border change in addition to color), `StarRow` (0–3 stars, animated fill), `BoliProgressBar` (rounded, animated), `ProgressRing` (daily goal), `StreakBadge` (flame), `StarCounter`, `TopHud`, `LessonNode` (locked / current with pulse / done with stars), `WorldHeader`, `MicButton` (idle / listening pulse / helping), `FeedbackSheet` (bottom sheet: gentle "Great!" in green or "Try again" in amber, with the mascot), `Celebration` (confetti and star burst with a static reduced-motion variant), `MascotBubble`, `EmptyState`, `ScreenScaffold` (background, safe areas, max content width on tablets).
- P1.4 **Debug-only "Design gallery" screen** that shows every component and token in all states.
- P1.5 **Guard test:** a JVM test that scans `app/src/main/java` and fails if `Color(0x` appears outside `ui/theme` (add an allow-list file for the few exceptions, each with a reason).
**Exit:** gallery compiles; guard test exists (allowed to fail until Phase 2 ends; add the allow-list so the build stays green meanwhile).

### Phase 2 — Migrate every screen (no behavior change)
Order: Learning path → Lesson (all exercise views + completion) → letter grids → reading practice / `LetterDrillPlayer` / read-along → Test Your Knowledge → vocabulary/stories/custom reader → profile and onboarding screens → settings/menu/drawer → parent dashboard (calm style, same tokens). For each screen: replace literals with tokens, replace ad-hoc widgets with library components, fix the section-5 problems that belong to it (color-only correctness, 48/56 dp targets, pluralization via plural resources, remove the stale PIN label, reduced motion in Kili), keep the same callbacks/state, update previews.
**Exit:** guard test passes with an empty allow-list (or a short, justified one); all previews render in light/dark/200 %/RTL; unit tests green.

### Phase 3 — The game layer
- P3.1 **World-map Learning Path:** replace the plain card list by a vertically scrolling winding path through the five lands, each land a themed section (own hue, simple code-drawn scenery: hills/trees/waves/porch shapes, parallax optional and off in reduced motion). `LessonNode`s sit on the path with state (locked, current, done) and 0–3 stars under finished nodes; the current node pulses; Kili stands beside it with a short greeting bubble. Locked nodes are shown but tapping explains kindly (shake-free) how to unlock; free jumping remains reachable through the existing menu/letter grids exactly as today. The map must be driven by the same data the path uses today (do not invent lessons or reorder them).
- P3.2 **HUD:** top bar with streak flame (correct plural text), star counter and a daily-goal ring (read-only; values come from the existing progress state), plus a profile avatar. Tapping the avatar opens the existing profile flow.
- P3.3 **Lesson experience:** slim animated progress bar at the top, big friendly exercise area, chunky answer tiles, the mic button with a listening pulse, `FeedbackSheet` after each answer (green "Great!" / amber "Try again", with icon and text), a gentle haptic tick, Kili reacting (small cheer or encouraging look), no red, no buzzer, no life counter.
- P3.4 **Completion screen:** stars drop in one by one, streak flame lights up with "N day streak" (plural resource), daily-goal ring fills when reached, Kili cheers; buttons "Next lesson" and "Back to map". Celebration burst only here and for new best stars; reduced-motion shows the same information statically.
- P3.5 **Micro-interactions:** press-squish on buttons, tile pop on selection, star twinkle, node unlock sparkle; all through `BoliMotion` and disabled by the Animations switch.
- P3.6 **Settings:** add "Animations & sounds" (animations on/off, sound effects on/off, haptics on/off) stored with the existing settings mechanism; the app respects the system animation scale as well.
**Exit:** previews and (where feasible) Compose UI tests show the new map, HUD, lesson feedback and completion; Tamil lesson flow works unchanged.

### Phase 4 — Characters, art and navigation polish
- P4.1 Mascot placements: welcome, empty states, completion, hints (tap only; no auto-talking), idle blink/breath (paused when off-screen, still when reduced motion). Add Boli and Moli (D6) to world headers only.
- P4.2 Illustration consistency: one stroke/shape language for `WordIllustrations`, scenery and mascots (same outline weight, palette, corner softness); audit every illustration key for visual consistency and legibility at small sizes; add a gallery of all illustrations to the debug screen.
- P4.3 Icon set: unify on one rounded icon family; replace emoji used as UI icons where they render inconsistently; keep emoji avatars for profiles.
- P4.4 Bottom navigation (D4) if it is clean to add; otherwise skip and note why in the decisions log.
**Exit:** no screen mixes styles.

### Phase 5 — Quality gates
- P5.1 **Accessibility sweep:** contrast check of every token pair (write a unit test that computes contrast ratios for the declared pairs in both schemes), touch-target audit, TalkBack labels and reading order, no information by color alone, focus order, 200 % font scale without clipped text, RTL mirroring.
- P5.2 **Responsive:** phones (compact), large phones, tablets (content max width, two-column where it helps: map + side panel or grids with more columns), landscape for lessons and drill.
- P5.3 **Performance:** check recomposition hot spots on the map and HUD (stable params, `remember`, `derivedStateOf`), no continuous animation when off-screen, record APK size delta; fonts subsetting if large.
- P5.4 **Text expansion:** longest strings from other locales still fit (use the longest available translations or a pseudo-localization preview with +40 % length).
- P5.5 **Regression:** all unit tests, lint, assemble green; Tamil flow identical in behavior.

### Phase 6 — Polish loop (repeat until budget ends)
Walk the app screen by screen using previews: spacing consistency (only spacing tokens), alignment, visual hierarchy (one primary action per screen), copy tone (short, warm, child-friendly, in string resources), empty/loading/error states, animation timing, dark-mode review, illustration/mascot consistency. Log each improvement in the ledger and continue with the next screen. Never stop while budget remains.

## 7. Quality rules while you work

- Read before you write. Use the real signatures in the code.
- Prefer components and tokens over copy-paste; no new literal colors, text sizes or magic dp values in screens.
- One concern per commit. Previews and tests with every component or behavior change.
- Do not alter state holders, repositories, ViewModels/controllers or their public behavior; if a UI need requires a tiny additive hook (for example, exposing a value already computed), add it without changing existing behavior and note it in the ledger.
- Keep Compose state on the main thread; no heavy work in composition.
- Keep every message gentle and non-punitive. No dark patterns.

## 8. Definition of done

One `BoliMoliTheme` design system used by every screen with no stray literals (guard test passes); a game-style world-map learning path with HUD (streak, stars, daily-goal ring); lesson feedback and completion screens that celebrate gently; Kili (and Boli/Moli where specified) used consistently; complete light and dark schemes; accessible (contrast, targets, TalkBack, reduced motion, 200 % text, RTL); responsive on phones and tablets; Animations & sounds settings; all existing tests, lint and build green; ledger updated with what is done, what is blocked (final art, sound effects, design review) and what to do next.
