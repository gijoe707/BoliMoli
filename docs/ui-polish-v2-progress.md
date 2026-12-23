# UI polish v2 progress
Last updated: 2026-12-23

## NEXT ACTION
Phase 3 letter grids in `LetterGridScreens.kt`: add a `KidsRibbon` per letter kind (vowels, consonants, uyirmei) above the existing `KidsLetterTile` grid. Keep the same tap callbacks. Verify with `:app:compileDebugKotlin --offline`. Home-map overlap is fixed in code; rendered bounds at 200% font are still unverified (see docs/overlap-audit.md).

## Task table
| ID | task | status | files | evidence |
|---|---|---|---|---|
| P0.1 | Before screenshots present | [x] | docs/ui-reference/before | 10 png files on disk |
| P0.2 | Screenshot harness | [!] | — | Paparazzi/Roborazzi not added; guard + contrast unit tests instead |
| P0.3 | Defect ledger | [x] | docs/ui-polish-v2-defects.md | D1–D18 marked |
| P1.1 | KidsDepth shape, clip, wrap | [x] | ui/theme/KidsUi.kt | one shape for lip and face; no internal fillMaxWidth |
| P1.2 | Real font weights + bundled Tamil | [x] | Type.kt, res/font | Nunito, Noto Sans Tamil, Baloo Thambi 2 variable fonts |
| P1.3 | One scene behind a slim top bar | [x] | SkyScene.kt, MainActivity, ChromeBack.kt, AppNavigationUi | menu only on Home; one back; inner levels use NestedBackHandler |
| P1.4 | SkyScene | [x] | SkyScene.kt | day, sunrise, dusk, quiz, plain, parent |
| P1.5 | Component states | [~] | KidsUi.kt | track, choice tile, icons, ribbon, letter tile; gallery preview not added |
| P1.6 | Contrast and Color(0x guard | [x] | UiPolishGuardTest.kt | :app:testDebugUnitTest :app:lintDebug :app:assembleDebug green on 2026-12-23 after the single-back change |
| P2 | Winding home map | [~] | LearningPathScreen.kt | labels are columns beside nodes; road follows measured centers; ribbons wrap |
| P3 | Hubs and grids | [ ] | LetterGridScreens and others | back button removed from the letter grid only |
| P4 | Lesson, quiz, drill, reader | [~] | TestYourKnowledgeScreen, LetterDrillPlayer, ReadAlongUi | quiz uses remaining height; Kili is in the column, not over the button |
| P5 | Rewards and motion | [ ] | — | system animator scale already gates KidsDepth |
| P6 | Parent, drawer, dialogs | [ ] | — | still Material drawer and AlertDialog |
| P7 | Screenshot loop | [ ] | — | blocked on a render harness |

## Decisions
See docs/ui-design-system.md

## Blockers
See docs/ui-polish-v2-blockers.md

## Findings
See docs/ui-polish-v2-findings.md
