# UX Flows and Wireframes

Early wireframes. The status table at the end says what is built; where they differ from the app, [ui-design-system.md](ui-design-system.md) wins. Open work is in [TASKS.md](TASKS.md).

## UX Principles

- Lead with **listen, look, say, act** rather than text instructions.
- Keep one primary action per screen.
- Use the same action, sound, picture, and reward language throughout a lesson.
- Highlight only the current target; avoid flashing or rapidly moving effects.
- Provide a visual fallback for every audio cue and a text fallback for every image.
- Use large touch targets and high contrast.
- Never present retries as failure or make a missed answer remove rewards.

## Shared Navigation

### Phone

- Single-column navigation.
- Bottom navigation: **Learn**, **Practice**, **Rewards**, **Parent**. (The current build uses a drawer menu; bottom navigation is planned.)
- Back, close, and progress controls remain in the top app bar.
- The parent area opens directly: no PIN and no parental gate (decision).

### Tablet

- Navigation rail or left learning map.
- Split lesson workspace with content at left and practice guidance at right.
- Read-aloud text stays in the primary pane and correction controls remain visible beside it.
- Use one-handed thumb-safe bottom actions in portrait and landscape.

## Onboarding

```text
Phone                              Tablet
+----------------------+           +------------------+------------------+
| [Logo]               |           | Learn Tamil      | Family setup     |
|                      |           |                  |                  |
| Welcome              |           | [illustration]   | 1. Add child      |
| Choose language      |           |                  | 2. Daily goal     |
| [Tamil] [English]    |           |                  | 3. Tamil use      |
|                      |           |                  |                  |
| [Add child]          |           |                  | [Continue]       |
+----------------------+           +------------------+------------------+
```

### Flow

1. Choose UI language.
2. Explain microphone use and ask for parent permission.
3. Add one child profile: name/label, age band, and current Tamil exposure.
4. Set a 5-20 minute daily goal.
5. Run a short, optional sound or letter baseline.
6. Enter the learning path.

Default settings should remain usable if the child skips the baseline.

## Child Profile and Avatar

```text
+------------------------------+
| Who is learning?             |
|                              |
| [A] Aun    [A] Appa?         |
| [New profile]                |
|                              |
| [Add sticker/avatar]         |
+------------------------------+
```

Profiles stay local. The avatar is chosen after setup and can be changed from the profile menu.

**Built:** a profile picker at launch (2+ profiles show the picker; exactly one opens directly; none shows a create prompt), emoji avatars, and create / edit / delete / switch from the Parent dashboard and the menu. The picker plays the same background music as the home page.

## Learning Path

```text
+------------------------------+
| [Streak] 4   [XP] 320        |
|                              |
|  [Goal progress] 8/10 min    |
|                              |
|          (Group 3)           |
|             [lesson]         |
|          /                  |
|      [done]  --  [done]      |
|                              |
|  [Current lesson]            |
|  "Listen and blend"          |
|  [Start]                     |
|                              |
|  [locked] Group 4            |
+------------------------------+
```

Rules:

- Show no more than 7 visible lesson nodes.
- Completed nodes use stars; current nodes use one clear action; locked nodes explain the prerequisite.
- A lock icon is paired with text and audio, not icon-only.
- Daily progress is visible without interrupting the lesson.

### Two ways in: locked path and free jumping

Both are valid and both stay available:

- **Locked path (Duolingo-style):** the map above. Nodes unlock in order; the child follows the path one step at a time.
- **Free jumping:** the vowel and consonant grids, quiz, stories, custom reader and "Practice" jumps open any letter or activity at any time, with no locks.

Finishing a lesson in either mode records stars, streak and study time to the active profile. Locking never hides or blocks the free-jumping screens, and all of it works offline.

## Lesson Screen

```text
Phone
+------------------------------+
| X   Unit 3/8       [2 hearts]|
| [progress bar]               |
|                              |
|       [big picture]          |
|                              |
|     "Listen"  [sound]        |
|                              |
| [choice] [choice] [choice]   |
|                              |
|          [Check]             |
+------------------------------+
```

Lesson interactions:

1. The current model is introduced with picture, spoken unit, and action.
2. A short exercise is presented.
3. Correct answer: one celebration, then next.
4. Wrong answer: gentle hint, support action, retry.
5. Repeated miss: mark for review and continue.

No modal is used for an ordinary retry. Use an inline message with a **Listen again** action.

## Grouped Tamil Reading Practice

```text
+--------------------------------+
| Grouped reading practice       |
|                                |
| Consonant groups               |
| [Group 1: ட்  ப்  ம்]           |
| [Group 2: ச்  க்  த்]           |
| ...                            |
| Vowels and vowel-sign series   |
+--------------------------------+

+--------------------------------+
| Group 1 · Letter practice      |
| 1 / 3                          |
|             ட்                 |
|                                |
| [ட்] [ப்] [ம்]                 |
| [delete]                       |
|                                |
| [Continue]                     |
+--------------------------------+

+--------------------------------+
| Group 1 · Word practice        |
|             டம்பம்             |
|                                |
| [ட] [ம்] [ப] ...              |
|                                |
| [Continue]                     |
+--------------------------------+
```

Flow:

1. Pick a grouped set from the consonant or vowel section.
2. Read each target and tap its Tamil grapheme keys in order; delete a key to retry.
3. After all letters in the set, continue to its worksheet word list.
4. Finish the words and return to the group list.
5. In vowel-sign groups, consult the cropped handwritten joining figure while practising letters.

The supplied sheet is marked draft pending Tamil-teacher review. This activity is separate from the existing listen/trace/speech lesson and does not change that lesson's behavior.

## Trace Screen

```text
+------------------------------+
| Trace: க                     |
|                              |
|  [animated letter outline]   |
|  [finger tracing canvas]     |
|                              |
| [Hear]  [Clear]  [Check]     |
+------------------------------+
```

For low-level devices, reduce the stroke animation frame count and pre-render the letter outline.

## Read-Aloud Screen

```text
Phone
+--------------------------------+
| X   Read aloud       [Settings]|
| [word] [word] [TARGET] [word]  |
|                                |
|       [tap target to hear]     |
|                                |
| [Mic on - say the sentence]    |
| [Try again] [I said it]        |
+--------------------------------+

Tablet
+----------------------+----------------------+
| Sentence             | Support              |
| [word] [word]        | [big target]         |
| [TARGET] [word]      | [picture]            |
|                      | [hear] [split]       |
| [progress]           | [try] [I said it]    |
+----------------------+----------------------+
```

### Read-Aloud Flow

1. Highlight the current word and play it once.
2. Start recording with an obvious, accessible microphone state.
3. Normalize recognition text and identify target mismatches by grapheme clusters.
4. If accurate, advance and celebrate briefly.
5. If uncertain, offer **Try again**, **I said it**, or **Hear the word**.
6. If incorrect, open the correction state.

## Letter-by-Letter Correction

```text
+------------------------------+
| Let's break it apart         |
|                              |
|   [க]  [ை]                   |
|                              |
| Hear each part:              |
| [க] [play]   [ை] [play]     |
|                              |
| [Blend] --> [கை]             |
|                              |
| [Try the whole word]         |
+------------------------------+
```

The app:

1. Splits the word through the grapheme-aware utility.
2. Highlights one unit at playback.
3. Plays units slowly with their approved unit audio.
4. Blends the units in sequence with approved whole-word audio.
5. Reopens the microphone and asks for another attempt.

After the configurable retry limit, mark the item for spaced review but keep the child in control.

## Picture Exercise

```text
+------------------------------+
| "Which one is மாமா?"         |
|                              |
| [picture A] [picture B]      |
| [picture C] [picture D]      |
|                              |
| [Hear again]                 |
+------------------------------+
```

Every picture exercise has an audio prompt and a visible label in Tamil and optionally English.

## Reward Screen

```text
+------------------------------+
| Great practice!              |
|                              |
|  [avatar]                    |
|  +20 XP   2 stars            |
|                              |
| [sticker]                    |
|                              |
| [Continue] [View sticker]    |
+------------------------------+
```

Rewards:

- Show XP and stars immediately.
- Give a random collectible only after the lesson is complete.
- Keep the shop free and non-monetary.
- Do not hide practice content behind extra payment or failed days.

## Parent Dashboard

```text
+------------------------------------+
| (no PIN: opens directly)           |
+------------------------------------+

+-----------------------------------------------+
| Aun                   [Edit] [Settings]       |
| Today 12/15 min    Streak 4                  |
|                                               |
| Letters mastered 18/247    Needs practice 6   |
| [line chart]           [unit heat map]       |
|                                               |
| Weak items                                    |
|  கி  ம  ரு   [Listen] [Practice]              |
|                                               |
| [Set goal] [Manage profiles] [Export report]  |
+-----------------------------------------------+
```

Tablet:

```text
+-----------------------+------------------------+
| Profiles              | Selected child          |
| [Aun] [Maya] [+]      | 7 days / 45 minutes     |
|                       | mastered / weak chart   |
|                       | unit list               |
|                       | goal / export controls  |
+-----------------------+------------------------+
```

## Settings

- UI language
- Audio speed
- Sound and haptics
- High contrast and text scaling
- Microphone mode
- Offline mode (user choice)
- Daily reminder time
- Data export and deletion

All settings should expose the same behavior in both phone and tablet layouts.

## Accessibility

- Minimum 48dp touch targets, ideally 56dp in child screens.
- 4.5:1 contrast for meaningful text and 3:1 for large text and controls.
- TalkBack labels for Tamil symbols and for pictures.
- Avoid requiring drag-only interaction; provide an equivalent tap sequence.
- Provide text and picture alternatives for sound prompts.
- Respect system text scaling up to the tested maximum.
- Never communicate correctness by color alone.
- Use reduced-motion variants for every celebration.

## Analytics and Privacy UX

- The parent view explains exactly what progress is stored.
- The app is fully usable offline. Any online feature stays off until the user turns it on.
- Microphone permission is requested only immediately before recording.
- Exported reports contain the selected child's progress only.
- No crash reporting, analytics or trackers.
- The app provides a visible delete/reset action.

## Implementation Status

| Screen / flow | Status |
|---|---|
| Profile picker, create / edit / delete / switch | Built |
| Parent dashboard (no PIN) with profiles card | Built |
| Free jumping: letter grids, vocabulary, quiz, stories, custom reader | Built |
| Home path with lands, daily goal, streak and the next stop bouncing | Built |
| Letter Songs and Everyday Talk | Built |
| Interface and learning language pickers | Built, in the menu |
| Grouped Tamil reading practice (letters then words) | Built; source content review pending |
| Locked learning path | Not built; still to be decided |
| Onboarding (language, mic explanation, daily goal) | Built: welcome with app language, learning language, child's name and picture, daily goal, microphone. No age band, language exposure or baseline check |
| Settings screen (incl. offline mode) | Not built |
| Finish page after a lesson | Built with stars and confetti; streak, goal and stickers are not on it |
| Bottom navigation | Planned (drawer menu today) |
| Tablet two-pane layouts | Not built |
