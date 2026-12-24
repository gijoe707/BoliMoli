# Curriculum Design

The teaching method and the Tamil order. The file format is in [language-pack-contract.md](language-pack-contract.md), content per language in [language-status.md](language-status.md), open work in [TASKS.md](TASKS.md).

## Curriculum Principles

- Teach **sound and meaning before letter-name terminology**.
- Introduce small sets that are easy to discriminate visually and auditorily.
- Blend only units that the child has learned.
- Pair every unit with a native-speaker audio asset and a clear picture keyword.
- Expose grapheme boundaries to the learner as syllable units, not as individual Unicode code points.
- Mark pronunciation and grouping decisions as **teacher review required** until approved.

## Two Ways to Learn

Today the home path guides the child to the first unfinished stop, and everything can be opened at any time. The locked path below is a design that is not built; whether it is still wanted is an open decision.

| Mode | How it works |
|---|---|
| **Locked learning path** (Duolingo-style) | An ordered path that follows the teaching groups below. A node unlocks when the previous one is finished; the current node is highlighted; each node shows stars. |
| **Free jumping** | Vowel and consonant grids, quiz, stories, custom reader and direct "Practice" jumps. Anything can be opened at any time. No locks. |

Rules:

- Free jumping is never blocked by the path. Locks apply only inside the locked path.
- Both modes work fully offline and save to the same active profile (stars, streak, study time, completed letters).
- Proposed, to confirm: a letter finished through free jumping also counts toward the path, so a child is never forced to repeat it.

## Initial Tamil Inventory

| Type | Characters |
|---|---|
| Uyir vowels | அ, ஆ, இ, ஈ, உ, ஊ, எ, ஏ, ஐ, ஒ, ஓ, ஔ |
| Mei consonants | க், ங், ச், ஞ், ட், ண், த், ந், ப், ம், ய், ர், ல், வ், ழ், ள், ற், ன் |
| Aytham | ஃ |
| Uyirmei patterns | Each mei consonant combined with vowel signs, excluding or including forms that the native-teacher reviewer approves |

## Proposed Letter-Sound Teaching Groups

The order below prioritizes common, easy-to-distinguish units and usable picture keywords. It is a starting sequence, not a linguistic claim; a native Tamil curriculum reviewer must approve sound distinctions and words.

| Group | Units | Teaching purpose | Suggested keyword examples |
|---|---|---|---|
| 1 | அ, ஆ | Short/long vowel contrast | அன்னம்/approved object; ஆ |
| 2 | க், க | Common consonant and basic அ combination | கடல் or approved keyword |
| 3 | த், த | Common consonant and basic அ combination | தலை or approved keyword |
| 4 | ப், ப | Common consonant and basic அ combination | பல் or approved keyword |
| 5 | ம், ம | Common consonant and basic அ combination | மலை or approved keyword |
| 6 | இ, ஈ, இ, ஈ + earlier consonants | Vowel contrast in learned uyirmei | கி/கீ, தி/தீ, பி/பீ, மி/மீ |
| 7 | ச், ச; ட், ட | Add two contrast sets | approved keyword per unit |
| 8 | எ, ஏ, ஐ | Short/long/diphthong vowel patterns | reviewed keyword sets |
| 9 | உ, ஊ | Vowel contrast | கு/கூ and comparable forms |
| 10 | ஒ, ஓ, ஔ | Remaining long/open vowel patterns | reviewed keyword sets |
| 11 | ந், ண், ந, ண | Common nasal distinction | teacher-reviewed examples |
| 12 | ஞ், ஞ; ங், ங | Less frequent or visually demanding units | teacher-reviewed examples |
| 13 | ல், ல; ள், ள; ழ், ழ; ற், ற | Distinct r/l-series sounds | teacher-reviewed examples |
| 14 | ர், ர; ய், ய; வ், வ | Remaining common consonants | teacher-reviewed examples |
| 15 | ன், ன | Remaining consonant | teacher-reviewed examples |
| 16 | ஃ | Aytham | use only after all regular unit types and with specialist review |

**Prerequisite rule (applies to the locked path only; free jumping stays open):** Uyirmei forms do not unlock until the child demonstrates the relevant mei and vowel-sign units. Some vowel signs change the meaning and pronunciation of a consonant; native-speaker review is mandatory.

## Five-Skill Lesson Sequence

Each unit uses the same 8-12 minute structure:

1. **Hear and see** - warm, slow audio plus a culturally relevant picture.
2. **Say and act** - short action and native-speaker chant.
3. **Listen and choose** - hear the unit and select the matching picture or symbol.
4. **Trace** - animated stroke order, finger tracing, and completion tolerance.
5. **Blend** - join known units in approved syllables or words.
6. **Find the sound** - locate the unit in a spoken-word prompt.
7. **Recall** - mini spaced-repetition check.
8. **Reward** - stars only; no harsh failure state.

### Language-independent teaching contract

The sequence and teaching method are shared by every learning language. Selecting a language changes the curriculum content and language-specific services, not the lesson flow, exercise semantics, scoring, or progression rules. The current Tamil implementation's sequence is the regression baseline: precursor sound, listening recognition, reading/word association, guided tracing when a template is available, freehand practice, speech, and optional single-letter meaning.

Keep three concerns distinct:

- Android string resources localize app interface chrome and generic UI labels.
- Bundled, versioned JSON language packs contain learning content: units, teaching order, words and meanings, reading prompts/options, stories, and references to supported exercise templates/assets.
- Shared Kotlin code owns exercise types/renderers, answer evaluation, distractor selection rules, lesson sequencing, and progression behavior. JSON selects and supplies content for these behaviors; it must not encode executable behavior.

### Letter Formation

- Use animated stroke order and a finger-trace validator.
- A completed trace can be accepted from a stroke even if it differs slightly from the template.
- Do not gate reading mastery solely on perfect handwriting; require the formation activity but treat it as an optional objective for motor-skill development.

### Tricky Words

Maintain a separate `trickyWords` list because Tamil compound letters and irregular pronunciations require content-specific rules. A tricky word should include:

- Display text
- Grapheme units
- Approved syllable split
- Audio asset
- Review reason
- Native-teacher review status

## Exercise Mix

| Exercise | Default share | Minimum skill coverage |
|---|---|---|
| Listen + pick picture | 20% | Discrimination and meaning |
| See picture + pick word/unit | 15% | Recognition |
| Match unit to picture | 10% | Association |
| Drag units to build word | 15% | Blending and order |
| Listen + tap first unit | 10% | Starting-sound identification |
| Trace | 10% | Formation |
| Say word/unit | 15% | Speech and correction |
| Fill missing unit | 5% | Recall |

Rotate without repeating the same format more than twice consecutively. Every lesson should include listening, a picture, a recall prompt, and at least one active practice item.

## Progressive Levels

| Level | Content | Exit target |
|---|---|---|
| 1 | Vowels and first mei/uyirmei units | 80% across 10 required units |
| 2 | Two-unit words built from mastered sounds | 80% accuracy across 12 words |
| 3 | Three-unit words and common compounds | 80% accuracy across 15 words |
| 4 | Longer words and approved compound patterns | 80% accuracy across 18 words |
| 5 | Short phrases | 80% accuracy across 12 phrases |
| 6 | Short sentences | 80% accuracy across 10 sentences |
| 7 | Short stories and comprehension | 80% comprehension and reading accuracy |

The thresholds and required exercise counts are configuration values. Defaults:

```json
{
  "accuracyThreshold": 0.80,
  "minimumAttempts": 5,
  "newItemsPerSession": 3,
  "maxFailuresBeforeEaseOff": 3,
  "successStreakForStepUp": 5,
  "retryLimitBeforeMarkReview": 3,
  "reviewLapseLimit": 2
}
```

## Adaptive Engine Rules

1. Schedule every mastered or new unit as a review card.
2. Failed items return in the same session once and enter a shorter review interval afterward.
3. After 3 consecutive failures, reduce the next prompt count and add a listen/blend support step.
4. After 5 consecutive successful attempts for an item, extend the interval and allow a harder word.
5. Remove an item from the active weak list only after a successful review; do not mark it mastered after one success.
6. Keep adaptation explainable to the parent dashboard and configurable for classroom use.

No child should lose XP or require payment for retries.

## 200-300 Word Bank Plan

Create 200-300 approved child-friendly words in equal progression rather than one size-fits-all list.

| Stage | Suggested count | Example use |
|---|---|---|
| Level 1 | 30-40 | Learned vowels and basic uyirmei |
| Level 2 | 40-50 | Two-unit words |
| Level 3 | 50-60 | Three-unit words |
| Level 4 | 40-50 | Longer/compound patterns |
| Level 5 | 20-30 | Phrases |
| Level 6 | 20-30 | Sentences |
| Level 7 | 10-20 | Story passages |

Each bank item requires approved Tamil text, transliteration, segment split, meaning, image asset, audio asset, difficulty, and teacher-review status. Example strings must not be treated as validated curriculum content until native review.

## Grouped Tamil Reading Practice

### Requirement

Add a separate, optional reading-practice activity that follows the original `23colourGOOD.pdf` group order and the supplied reformatted practice sheet's staged content. Within each group, the learner first reads and taps out each displayed letter, then practises words from that group. The practice remains reading-led and does not change the existing lesson sequence, scoring, or exercise behavior.

### Design and content

- Keep the worksheet material in the bundled `curriculum/ta/reading-practice.json` asset, not Android UI strings. Its schema has sections, ordered groups, letter targets, word targets, and a flag for the handwritten reference.
- Preserve the worksheet progression: six consonant groups, independent vowels, then the ten vowel-sign series supplied by the sheet.
- Use one shared tap-to-type interaction for letter and word targets. The full Tamil grapheme is the touch key, so learners practise reading and reproducing a target without requiring a physical keyboard or splitting combining marks.
- Show the selected handwritten vowel-sign figure from the original chart during vowel-series letter practice as a visual reference. It is an aid, not a tracing template or a claim that the worksheet's spelling has been validated.
- Bundle the activity offline and expose it from both the learning path and Practice menu.
- Imported worksheet words remain draft content until checked by a Tamil teacher. The re-formatted sheet may contain transcription or spelling errors.

## Items Requiring Native Review

- Complete teaching order for mei and uyirmei.
- Short/long vowel and consonant sound distinctions.
- Keyword words for every unit.
- The meaning of the aytham placeholder and teaching sequence.
- Grantha, compound, and tricky-word coverage.
- Dialect choice and voice direction.
- Stroke and syllable segmentation rules.

## Implementation Status

| Area | Design | Current build |
|---|---|---|
| Lesson | 8 steps | 5 steps: precursor sound, listening test, reading test, tracing, speech test |
| Learning order | 16 groups, locked unlocking | Free jumping built; home path bounces the first unfinished stop; no locks |
| Levels | 7 levels: units, words, phrases, sentences, stories | Quiz levels 1-7+; Grade 1-3 words, reading groups and stories; everyday phrases. No comprehension questions |
| Exercise mix | 8 exercise types by share | Partly built; audit against the table pending |
| Word bank | 200-300 approved words with image and audio | At least 240 words in every language, all drafts; no recordings |
| Songs | A short song per letter | Built, spoken as a chant by the phone's voice; some letters only in a recap song |
| Tricky words | Separate reviewed list | Not built |
| Teacher review | Required for all units and words | Pending |
| Content storage | Versioned, validated JSON | Built for 21 languages; Tamil letters, words and stories are still in Kotlin |
| Adaptive engine | Spaced repetition and ease-off rules | Not built |

Open questions are listed in [TASKS.md](TASKS.md#open).
