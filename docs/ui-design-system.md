# BoliMoli UI design system

Colours live in `ui/theme/Color.kt` and text styles in `BoliText`. `UiPolishGuardTest` fails when a screen defines its own colours or a declared colour pair has too little contrast. Open visual work is in [TASKS.md](TASKS.md).

## Colour meanings

| Colour | Meaning |
|---|---|
| Purple | Things to tap |
| Green | Finished or correct |
| Gold | Stars only |
| Amber | Try again |
| Red | Microphone listening, or deleting something. Never a wrong answer |
| White, lilac-grey, ink | Everything else |

Letter tiles keep a soft colour for the kind of letter. Never show a state by colour alone where an icon fits. The home path is the one exception. The app has one light theme, also when the phone is dark, and does not use wallpaper colours.

## Contrast

- 4.5:1 for normal text.
- 3:1 for large text (24sp, or bold 19sp), icons that carry meaning, and input borders.
- Measure against what is really behind the text, including the sky and the gloss on buttons.

## Fonts and text

| Font | Use | Size |
|---|---|---|
| Nunito (600, 700, 800) | Latin interface text | 277 KB |
| Noto Sans Tamil | Tamil letters and words being taught | 341 KB |
| Baloo Thambi 2 | Short Tamil headings | 307 KB |
| Phone's own font | All other scripts | - |

Text a child sees is at least 14sp; the parent and licences pages may use 12sp. Font licences are on the Licences screen. Letters being taught always use a plain font.

## Shapes

Corners: card 28, button 24, tile 24, chip pill. Lower edges: button 8, card 6, chip 5. Screen padding 16. Touch targets on child screens: 56 dp.

`KidsCard` and `KidsStage` put their content in a column. `KidsCardBox` and `KidsStageBox` are only for content that must be aligned freely. `KidsDepth` takes a single child. Two texts placed directly in a box are drawn on top of each other; `StackedTextGuardTest` looks for this in the source, but does not catch every case.

## Home path

| Land | Activities |
|---|---|
| Vowel Grove | Vowels |
| Echo Forest | Consonants |
| Joining Island | Reading practice, vocabulary |
| Letter Porch | Stories |
| Boli & Moli's Playground | Quiz, own text |

Letter Songs and Everyday Talk have their own stops when the pack has them.

- Icon and text share one bubble: place name in bold, then the learning-language line and the interface line.
- Not finished: white bubble, cream road. Finished: green bubble, green road leading in, no tick.
- Only the first unfinished stop bounces, also when later ones are finished. When all are finished, nothing bounces.
- A stop with nothing to do in this language stays neutral and never bounces.
- Every stop can be opened at any time. The road mirrors in right-to-left languages. Kili is not on the path.

## Finished marks and stars

Finished and "how well" are separate. Everywhere except the home path, finished is a white tick on green (`KidsDoneTick`) and quality is a row of up to 3 stars. A gold star never means finished.

| Item | Finished when | Stars |
|---|---|---|
| Letter | Its lesson is finished | 1 to 3, by wrong answers |
| Family, group, home stop | Every item in it is finished | Those of the weakest item |
| Reading group | Letters and words are both read to the end | The lower of the two |
| Vocabulary category | Every word was said | 3 only if the microphone accepted every word, otherwise at most 2 |
| Story, own text | Read to the last word. Own text needs `StoryStars.MIN_OWN_TEXT_WORDS` words | By mistakes, help and time |
| Quiz | A whole test is finished | 3, or 2 if "I said it!" was used |
| Everyday phrase | It was said | None |

- "I said it!" always counts as finished, with at most 2 stars.
- Playing again can raise the stars but never lowers them or removes the finished mark.
- Finished marks, home path and stars are worked out in `PathProgress` and `ProgressLogic`. Saved keys must not contain `:` or `,`.

## Motion

Short and springy. Animations should follow the phone's reduced-motion setting through `boliMotionEnabled()`.
