You are improving the visual design of the Android app BoliMoli (Jetpack Compose, Kotlin, package `com.openpaperlabs.bolimoli`), which teaches children to read Tamil, Hindi, Telugu, Kannada and Malayalam. A reviewer said: fix the contrast, use fewer colours, give the screens a visual hierarchy, choose better Tamil fonts, and use icons. They named the paste-text box and the button text as unreadable.

Do all four parts below, in order, without stopping between them. Do not ask for approval between parts. If a choice is open, pick the best option, carry on, and list it at the end. If one item is blocked, finish everything else and report it. Do not commit or push.

The working tree may hold uncommitted work. Build on it. Never revert or discard it.

## Rules

- Appearance only. Do not change lessons, scoring, progress, speech, audio, curriculum content, saved data or navigation.
- The app must work offline. No new Gradle dependency. New fonts and drawings are bundled files.
- Keep the learning path as it is: icon and text in one bubble, one look for unfinished stops, green for finished stops and the road leading into them, the first unfinished stop bounces, no Kili on the path. Every other screen keeps its green tick (`KidsDoneTick`).
- Keep the parent dashboard layout. Fix only its contrast and text sizes.
- Colour values live in `ui/theme`. `UiPolishGuardTest` enforces this.
- Do not weaken or delete an existing test.
- Any new string needs a key in every `values-*` folder. `LocaleResourceParityTest` checks this.
- Respect the system reduce-motion setting, through `boliMotionEnabled()`.

## Contrast targets

- 4.5:1 for normal text.
- 3:1 for large text (24sp and up, or bold 19sp and up), for icons that carry meaning, and for the edge of an input box.
- Measure against what is really behind the text. For the sky, use the worst of `SkyTop`, `SkyMid` and `SkyBottom`. For a glossy surface, include the gloss.

## Part 1: contrast

Measured today:

| Pair | Ratio |
|---|---|
| White on `BoliSuccess` (green buttons) | 2.4 |
| `BoliSuccess` text on white, and on `BoliSuccessContainer` | 2.4 and 2.1 |
| `BoliOutlineLight` text on `SkyTop` | 2.8 |
| `BoliPurple` text on `SkyTop` | 3.8 |
| `BoliStarGoldContainer` stars on `BoliSuccess` | 2.1 |
| `StarLip` stars on white | 2.5 |
| `StageLip` outline on white | 1.6 |

1. In `KidsUi.kt`, `KidsDepth` calls `drawContent()` and then `drawGloss()`, so the white gloss covers the label and washes it out. Draw the gloss on the face, behind the content. Then check white labels again: the gloss still lightens the face behind them, so weaken it or end it above the label until the target is met. `KidsProgressTrack` uses the same gloss and has no text.
2. Add a darker green for green text and for green surfaces with white labels. It must reach 4.5:1 with white, and as text on white, `BoliSuccessContainer`, the read-along green background (`Art.cFFE3F5E5`) and the sky. Keep `BoliSuccess` for fills, ticks and the path. Replace every use of `BoliSuccess` as a text colour or behind white text, including `ReadAlongUi`, `LetterDrillPlayer`, `VocabularySpeechScreen`, `TestYourKnowledgeScreen` and `ReadAloudScreen`.
3. In `CustomTextReaderScreen`, give the text box a solid white background, `BoliTextPrimaryLight` text, a readable placeholder and a visible border, in both focused and unfocused states. Do the same for the name field in `ProfileScreens`.
4. Replace `BoliOutlineLight` as a text colour with `BoliTextSecondaryLight`. Where purple text sits directly on the sky, put it on a card or use `BoliTextPrimaryLight`.
5. Fix the stars on finished path bubbles, and the filled and empty stars on white cards. A filled star and an empty star must differ clearly.
6. Check white text and icons on `BoliStreakOrange`, `WorldBlue`, `WorldGreen`, `WorldTeal` and `BoliListening`, and fix any pair below its target.
7. Extend `declaredPairsMeetContrast` with every pair above that the app still uses, plus white on the glossy button face.

## Part 2: fewer colours

One meaning per colour:

- Purple: things to tap.
- Green: done or correct.
- Gold: stars only.
- Amber: try again. Red: microphone listening, or a destructive action.
- Everything else: white, lilac-grey and the ink colours.

1. Give all land ribbons on the path one neutral style.
2. Remove colours used only as decoration on buttons, card edges, chips and headings.
3. Keep the soft letter-kind colours (vowel, consonant, uyirmei, aytham) on letter tiles. They teach the kind of letter.
4. Keep the read-along states green and yellow. Never show a state by colour alone where a tick or icon fits.
5. Leave the drawings (`Art.kt`, `WordIllustrations`, Kili, the sky scene) alone. Delete theme colours that nothing uses any more.

## Part 3: hierarchy and fonts

1. Use the styles in `BoliText` instead of one-off `fontSize`, `fontWeight` and `fontFamily` values. Add a style only if a real role is missing.
2. Text a child sees is at least 14sp. The parent dashboard and licences may use 12sp.
3. Each screen has one clear title, one main action in solid purple, and quieter secondary actions in white with a purple label.
4. Screens that show the same title twice, in the top bar and again below it, show it once.
5. Keep Noto Sans Tamil for letters and words being taught. Its shapes must stay plain and unambiguous.
6. Find `FontFamily.Default` on Tamil or English text and replace it with a bundled family. Keep a system fallback for Hindi, Telugu, Kannada and Malayalam, because the bundled fonts do not contain those scripts.
7. For Tamil headings, compare the current Baloo Thambi 2 with Mukta Malar and Anek Tamil, both under the Open Font License. Render உயிர் எழுத்துகள், வாசிப்பு, கதைகள் and ஒள in each at heading size, look at them, and keep the clearest. Bundle a new font only if it is clearly better. If you do, take it from the official Google Fonts repository, add its licence text to `res/raw` beside the others, add it to the licences screen, and remove the font it replaces. If the download fails, keep Baloo Thambi 2 and say so.
8. Tamil needs more line height than English. No vowel sign may be clipped, and no title may be cut off at 360dp width.

## Part 4: icons

1. On the path, replace the text in the circles for reading, vocabulary, stories, quiz and own text with simple drawings: for example an open book for reading, a speech bubble for vocabulary, a stack of books for stories, a question mark for the quiz, and a page with a pencil for own text. The five must be easy to tell apart.
2. Keep the vowel and consonant circles as real letters, in the child's learning language.
3. Draw the icons as Compose vectors or vector drawables in one style: same stroke weight, rounded ends, white on the disc. Make them yourself or use the Material icons already in the project. Do not copy art from another app.
4. The text label stays beside every icon. Decorative icons have no content description. An icon that is the only label has one.
5. Use the same icons for the same places in the menu drawer.

## Check your work

- Run `./gradlew :app:testDebugUnitTest :app:assembleDebug` after each part and fix failures before going on.
- Take before-and-after screenshots on an emulator for: the path (top and bottom), vowel grid, a lesson, reading practice, vocabulary list and word, a story while reading, the quiz, the paste box (empty and with text), profiles and the parent dashboard. Look at each one and fix clipped, overlapping, washed-out or crowded text.
- Repeat the path, vowel grid and paste box in Hindi, at 360dp width, and at 1.3 font scale.
- An emulator that has just started can be slow. Let it settle before you treat a freeze as an app problem. Start it read-only and stop only what you started.

## Finish with

- What changed in each part, in plain words.
- The table from Part 1 with old and new ratios.
- Where the screenshots are saved. Keep them outside the repository.
- Choices you made that I may want to change.
- Anything you could not do or did not check.
