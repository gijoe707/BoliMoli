You are changing progress marks in the Android app BoliMoli (Jetpack Compose, Kotlin, package com.openpaperlabs.bolimoli). On the home learning path a finished stop turns green. Everywhere else a finished item shows a green tick. Stars stay as a separate “how well” score. Do not copy any other app’s art.

## What was wrong

Done and quality were mixed up, and most activities never counted as done.

- The child UI read `genuineCompletedUnitIds`, so a lesson finished with “I said it!” earned stars but showed no mark.
- `KidsLetterTile` and `KidsPathNode` used a gold “★” as the done mark.
- Only the vowel and consonant stops could complete, and only with Tamil ids. Kili marked the current stop.
- Activities stored stars but had no done state. The quiz saved a score after every word, so a score did not mean finished.

## Rules

- Visual marks and what counts as finished. Do not change lesson steps, speech matching, audio, curriculum content, profile storage layout, or which `AppScreen` values exist.
- Stay offline. No new Gradle dependency.
- Keep the lesson star formula in `ProgressLogic.starsFor`. Self-check still caps a lesson at 2 stars. A replay may raise a best score and must never lower it or turn a done item back to not done.
- “I said it!”, “I said it”, and “சரியாகப் பேசினேன்” are a finish. They count as done everywhere. They do not count as a perfect score.
- Home learning path only (`KidsPathNode`): done and not done differ by colour alone.
  - Icon and text share one bubble.
  - Not done: white bubble, purple icon disc, cream road leading in. The same on every stop.
  - Done: `BoliSuccess` bubble, darker green icon disc, green road leading in. No tick.
- Every other screen: a white check on a `BoliSuccess` circle (`KidsDoneTick`). Tiles and cards keep their own colours.
- Quality is a separate row of up to 3 stars (`KidsStarRow` on tiles and cards, `KidsStarCoin` on completion cards). No gold star is used as a done mark. No bubbly font on Tamil letters.
- A group is done only when every item in that group is done. The group’s star count is the lowest star count among those items. Until then, the group stays not-done and shows no stars.
- A home stop with nothing to do in the current language (no stories, no vocabulary, no reading groups) stays visible in the neutral colour. It is not counted as done and it is never the bouncing stop.
- Keep `genuineCompletedUnitIds` in the saved model so old files still load. Do not use it for any child-facing colour, bounce, path position, or “what is left”. Parent dashboard already uses `completedUnitIds`; do not restyle it.
- Kili is no longer a progress marker. Do not place her on the path, do not move her to a stop, and do not use her mood to show progress. Other uses of Kili stay as they are.

## The bounce

- On the path and on every letter grid, the bounce goes to one item: the first not-done item in reading order, even when later items are already done.
- If every item is done, nothing bounces.
- Stops with nothing to do in this language are skipped when choosing the bounce.
- The bounce is a gentle up-and-down motion of the bubble. It must respect the system reduce-motion setting.

## Done and stars, per place

Lessons (`LessonScreen`, `LetterGridScreens`, `KidsLetterTile`):

- A letter is done when its id is in `completedUnitIds`.
- Its stars are `starsByUnit[id]` (already 1–3, self-check capped at 2).
- The bounce letter is chosen by the bounce rule above, using `completedUnitIds`.
- `LessonCategories.randomUnitId` must treat “not finished” as “not in `completedUnitIds`”.

Consonant family tile:

- Done when all 13 lessons of that family are in `completedUnitIds`.
- Stars = minimum of those lessons.

Home path (`LearningPathScreen`), in order:

1. Vowels. Done when every vowel on the current page is done, including aytham when that page has it. Tamil page = `VOWEL_UNITS + UNIT_AYTHAM`. Any other language = that pack’s `UYIR` and `AYTHAM` units, the same set `VowelsScreen` already shows. Stars = minimum.
2. Consonants. Tamil: every family complete, using the done set, not the genuine set. Other languages: every `MEI` unit on `ConsonantsScreen` is done (those pages do not invent Tamil uyirmei). Stars = minimum of the units that count.
3. Reading practice. A group is done when both its letters and its words have been read to the end. Stars = the lower of the two. A section ticks when all its groups are done, and the stop when every group in the language is done. `GroupCard` shows the tick and both star rows.
4. Vocabulary. Each word is remembered as soon as it is spoken, by microphone or “I said it!”, across visits. A category is done when every word has been said. It can earn 3 stars only if every word was accepted by the microphone at some time; otherwise at most 2. Paging through without speaking never changes the score.
5. Stories. Done when the last word is read, which is when the stars are saved, so leaving before tapping Finish loses nothing. `StoryCard` shows the tick and stars. The stop is done when every story in the library is done.
6. Test Your Knowledge. Done when a whole test is finished. Stars = 3, or 2 if any word used “I said it!”. Scores saved after each word are capped at 2 and do not mark it done. The finished-test card shows the tick and coins.
7. Your own text. Done when one text of at least `StoryStars.MIN_OWN_TEXT_WORDS` words is read to the end. The paste screen shows the tick and the best stars.

Stars for stories, reading practice, vocabulary and own text come from `StoryStars.starsFor` (mistakes, helps and time), capped at 2 when “I said it!” was used.

## Save it

- Lessons already persist. Do not invent a second lesson store.
- Activity keys are in `ActivityKeys`. They must not contain `:` or `,`. Each language already has its own file, so keys need no language prefix.
- Finished activities are saved in their own set, `completed_activity_keys`. Older saves have only stars: a scored activity counts as done, except the quiz.
- Keys and ids must survive process death. Add a JVM test that the string form written by the store loads back to the same done set and the same star map, including a self-check lesson and one activity key. If `ProgressStore` can only be tested with Android, test the encode/decode and the prefix add/strip through a small visible helper instead of a device-only check.
- Fix the loader if a saved Tamil completion disappears after restart. The tick for a self-check lesson must still be there after the process is killed.

## Acceptance

- A letter finished only with “I said it!” shows a green tick and at most two stars, on the vowel or consonant grid, and still does after the app is killed and reopened.
- A family tile and the vowel and consonant path stops turn done only when every letter in them is done, including self-check letters. Their stars are the weakest letter’s stars.
- The same child, in a non-Tamil language, sees progress for that language’s own letters, not Tamil ids.
- Reading group, vocabulary category, story card, finished quiz, and a finished custom passage each show a green tick. Their path stops turn done only when the whole stop is done.
- The bounce sits on the first not-done item, on the path and on the letter grids. It moves forward as the child completes items. Nothing bounces when everything is done.
- Kili does not appear as a progress marker anywhere on the path.
- “I said it!” on a vocabulary word, a story word, a reading-practice letter, and a quiz word marks it done and does not give 3 stars.
- Replaying a worse attempt does not turn a done item back to not done and does not lower stars.
- No gold “★” used as the done mark on a tile or a path node. Icon colour is the same across the path.
- Parent dashboard layout is unchanged.
- `./gradlew :app:testDebugUnitTest` passes.
