# Overlap audit

## Root cause
`KidsCard` and `KidsStage` passed their content straight into `KidsDepth`, whose content is a `BoxScope`. Two `Text` calls in the home-map label were siblings of that box, so the Tamil title and the English caption drew in the same place.

## API
`KidsCard` and `KidsStage` now put their content in a `Column`. `KidsCardBox` and `KidsStageBox` keep a `BoxScope` for the one lesson tile that centers its letter with `Modifier.align`. `KidsDepth` documents that its content must be a single child.

## Sites
- Home map labels: column inside the card, then the card sits beside the node in a measured row. The road is drawn through the measured node centers, behind the row. Land ribbons are wrap-content pills. The green discs that sat on the labels were removed. Sky clouds start lower so they are not behind the title.
- Other `KidsCard` and `KidsStage` call sites already had one `Column`, `Row`, or `Box` child. They still compile against the column content type.
- `KidsLetterTile` keeps a box so the star can sit on the corner. Its two texts are inside a `Column`.
- Lesson hero uses `KidsStageBox` because it centers with `align`.

`onOpenParentDashboard` and `onOpenLicenses` stay on `LearningPathScreen` so the call signature does not change. The drawer owns those destinations. The unused-parameter suppress stays for that reason.

## Not verified
No Compose UI test runner, Robolectric, Paparazzi, or Roborazzi is on the classpath, and no emulator was used. `StackedTextGuardTest` is a source scan only. It misses `Text` written inside a depth-1 `if`, and it ignores comments. Bounds overlap at 360 dp, 600 dp, and 200% font scale was not rendered. Screenshot files were not written.
