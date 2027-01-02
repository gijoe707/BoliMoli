# BoliMoli — Premium Features & Subscription Monetization Plan

> **Guiding Principle:** Everything currently in BoliMoli remains **100% free forever**. Premium subscriptions unlock *new* adaptive tools, studio content, party games, and parent/educator superpowers—built once as **language-agnostic engines** driven by JSON data packs so every feature works uniformly across **all 22 official Indian languages** (plus any language added later), while staying calm, ad-free, tracker-free, and offline-first.

---

## 1. Free Forever Baseline (Existing App)

To protect user trust, Play Store ratings, and organic word-of-mouth, the following stay free:

- All **22 official Indian (Eighth Schedule) languages**
- Core learning path: vowels, consonants, consonant families, syllables, and guided lessons
- Basic `TracingCanvas` letter tracing
- Vocabulary & speech practice, Talk coach, Grouped reading practice, and Quiz
- Built-in songs, stories, and hands-free read-along with Kili mascot
- `CustomTextReaderScreen` (pasted text reader)
- On-device offline speech recognition via Sherpa-ONNX (Play Asset Delivery packs)
- Multi-child profiles (`ProfileStore`) and basic Parent Dashboard (`ParentDashboardScreen` — including accurate mastery counts once Section 9 fixes hardcoded values)

---

## 2. Subscription Feature Catalog (33 Features)

Each feature notes its **Retention Role** (*Convert* = drives trial signup, *Habit* = weekly use, *Retain* = prevents cancellation, *Expand* = higher tier / B2B) and **Server Cost** (*$0* = fully offline/on-device, *Low* = static CDN packs, *Med* = optional cloud/API).

## Build status (2027-01-02)

New interface text is a draft awaiting native review.

Paywall: everything in the "Built" and "Partly" rows needs BoliMoli Plus, except the Act and guess game, one
practice page, one photo of a page (kept on My Shelf), spaced review, stickers, avatar items and streaks. A family that stops paying can still play, share and
delete its recordings and remove its goals. A build made with `-PunlockPlus` opens everything for testing; a bundle
cannot be built with it. The app still has no INTERNET permission: Google Play handles the payment.

| State | Features |
|---|---|
| Built | 1 Snap & Read with My Shelf, 3 worksheets, 5 tricky sounds, 6 sound hints, 7 placement check, 10 voice games, 15 bedtime, 16 bilingual bridge, 17 keepsakes, 18 insights and plan, 19 goals and rewards, 21 family cheers, 24–27, 29, 30 party games, Forbidden Word from 31 |
| Partly | 8 spaced review (existing), 22 sky themes and stickers, 23 shared weekly goal and certificates |
| Waiting on the owner (see [BACKLOG.md](BACKLOG.md)) | 2, 4, 9, 11–14, 20, 28, 31 riddles, 32, 33 |

Differences from the descriptions below: the transliteration fader became hints under story words that fade as letters
are learned; bedtime has no lullaby or special folktales; keepsakes are not noise-trimmed.

### A. Smart Reading, Writing & Speech Tools

1. **Snap & Read (Textbook / Storybook OCR Scanner)** — *Convert · $0–Low*
   - **What it does:** Parents photograph a printed Tamil, Hindi, or regional textbook page or storybook. OCR extracts the text and opens it straight inside `CustomTextReaderScreen` with syllable/word read-along and grading.
   - **Enhancement:** Auto-save scanned pages into a personal **"My Shelf"** library (tagged by chapter/grade) so kids can re-read homework passages all week.

2. **Snap & Grade Handwriting (Paper Check)** — *Convert · $0–Low*
   - **What it does:** Companion to Snap & Read—children write letters or words on real paper (or in a notebook), snap a photo, and get gentle visual feedback highlighting well-formed shapes and one letter to try again.
   - **Why parents pay:** Bridges screen learning with real school handwriting exams.

3. **Personalized Printable PDF Worksheets & Activity Kits** — *Convert / Retain · $0*
   - **What it does:** Auto-generates A4 printable PDFs tailored strictly to a child's `NEEDS_PRACTICE` letters (building on `ParentAnalyticsModels.kt` and `Tamil_Reading_Practice_Sheet.pdf`).
   - **Enhancement:** Offer **4 printable modes**—dotted tracing sheets, cut-out syllable flashcards, "find & circle the letter" puzzles, and monthly themed reading-bingo mats—ready to print or share via WhatsApp.

4. **Guided Stroke-Order Tracing Coach** — *Convert · $0*
   - **What it does:** Upgrades `TracingCanvas` with animated step-by-step stroke demos, directional arrows, start-point dots, and per-stroke accuracy feedback. *(Roll out Tamil first, expanding as native reviewers verify stroke orders.)*

5. **Confusing-Sound Deep Dive** — *Retain · $0*
   - **What it does:** Targeted micro-drills for notoriously tricky phonetic pairs (e.g., Tamil `ழ / ள / ல`, `ற / ர`, `ண / ந / ன`; Hindi aspirated vs. unaspirated pairs; retroflex vs. dental sounds).
   - **Includes:** Side-by-side playback of the child's recording vs. the guide voice, mouth/tongue tip illustrations, and minimal-pair listening games.

6. **Transliteration Fader (Training Wheels Mode)** — *Habit / Retain · $0*
   - **What it does:** Displays soft Roman/English phonetic hints above words for beginners, then automatically **fades them out letter-by-letter** as the child masters each grapheme—removing the crutch smoothly instead of all at once.

7. **Smart Placement Check & Custom Pace** — *Convert · $0*
   - **What it does:** A 2-minute playful spoken/tap diagnostic for older kids (ages 7–10) or heritage speakers. Skips already-known vowels/consonants on the recommended path and surfaces a personalized **"Ready to learn next"** plan (free jumping stays available for everyone).

---

### B. Adaptive Learning & Voice Games

8. **Kili's Memory Garden (Spaced Repetition Engine)** — *Habit / Retain · $0*
   - **What it does:** Tracks every missed letter, syllable, and word, then resurfaces it at optimal intervals (1 day → 3 days → 7 days → 21 days) as quick 3-minute "water the flowers" daily refreshers.
   - **Why it keeps subscribers:** Gives parents visible proof that last month's lessons aren't being forgotten.

9. **Reading Comprehension & Voice Q&A** — *Retain · $0–Low*
   - **What it does:** After finishing a story, Kili asks 2–3 gentle spoken or picture-tap questions (*"Who ate the mango?"*, *"What happened first?"*) to verify understanding—not just pronunciation.

10. **Voice-Powered Mini-Games ("Sound Safari")** — *Habit · $0*
    - **What it does:** Short speaking-driven arcade games across the five lands: *Echo Kili* (repeat rhythm), *Hold the Long Vowel* (distinguish short vs. long `அ/ஆ`, `இ/ஈ`), *Syllable Bridge* (join consonant + vowel live), and *Wake the Animal* (say the target letter softly/loudly).

11. **School Board & Heritage Exam Prep Packs** — *Convert / Retain · Low*
    - **What it does:** Structured word lists, reading passages, and mock oral quizzes mapped to **TN Samacheer Kalvi, CBSE/NCERT, ICSE, State Boards**, and diaspora heritage syllabi (e.g., US/UK/SG Tamil & Hindi grade levels, Grades 1–5).
    - **Why parents pay:** Clear ROI—directly improves school grades and weekend language exams.

---

### C. Premium Content, Voices & Daily Rituals

12. **Graded Cultural Story Packs (Monthly Drops)** — *Convert / Retain · Low*
    - **What it does:** Illustrated, level-tiered stories (*Beginner → Early Reader → Independent*)—Panchatantra, Tenali Raman, Thirukkural for Kids, regional folk tales, science/nature mini-books, and festival specials (Pongal, Diwali, Onam, Bihu, Ugadi, Eid).
    - **Retention hook:** A **new mini-pack every month** gives annual subscribers an ongoing reason to renew.

13. **Studio Native Voice Packs & Accent Options** — *Convert / Retain · Low*
    - **What it does:** Optional downloadable, warm **human-recorded** storyteller voices (replacing robotic phone TTS)—including **regional dialect/accent options** (e.g., Indian Tamil & Sri Lankan Tamil, gentle slow-teaching voice, expressive story narrator).
    - **Why it's massive:** Voice quality is one of the first things parents notice when comparing kids apps.

14. **Personalized "Book About Me" Story Builder** — *Convert · $0 (template engine)*
    - **What it does:** Parents pick the child's name, favourite animal, family member (Amma/Appa/Paati/Thatha), festival, and current reading level—generating a custom illustrated read-along mini-book using **only the letters the child has already learned** (decodable reader!).
    - **Zero server cost:** Built from curated offline templates and controlled vocabulary pools.

15. **Bedtime Audio Stories & Sleepy-Time Mode** — *Habit / Retain · Low*
    - **What it does:** Dim warm-night palette, gentle background lullaby/tanpura ambiance, slower narration, and an auto-sleep timer (10 / 20 / 30 min) with calm folktales.
    - **Why it slashes churn:** Turns BoliMoli into a **daily 15-minute evening family ritual**.

16. **Bilingual Bridge Mode (Tap-to-Translate)** — *Convert · $0*
    - **What it does:** Built for NRI and multilingual homes—tap any word inside stories or custom text for instant meaning in the interface language, transliteration, audio, and script comparison across Indian languages (e.g., compare how Hindi and Tamil write the same everyday word).

17. **Audio Keepsakes & Story Postcards** — *Convert / Viral Growth · $0*
    - **What it does:** Records a child's proudest story read or song clip cleanly (noise-trimmed) into a shareable audio postcard with a cute card frame—built for private WhatsApp sharing with grandparents (free organic referrals!).

---

### D. Parent Power Tools & Family Convenience

18. **Fluency Insights, WPM & Weekly Practice Plans** — *Retain · $0*
    - **What it does:** Goes far beyond static mastery buckets—tracks real **words-per-minute fluency growth**, hesitation/retry hotspots, weekly streaks, and generates a 1-tap **"This Week's 3-Minute Plan"** targeting the child's top 3 weak sounds.
    - **Anti-churn moment:** Monthly "Growth Snapshot" card (*"Arjun improved from 14 → 27 words/min this month!"*) proves the subscription is working.

19. **Parent-Assigned Goals & Real-World Rewards** — *Habit · $0*
    - **What it does:** Parents pin specific stories, songs, or weak letters for the week and link completion to a custom family milestone (e.g., *"Finish 3 stories → Sunday ice cream!"* or unlock a Kili accessory).

20. **Optional Multi-Device Family Cloud Sync** — *Retain · Med (opt-in)*
    - **What it does:** End-to-end encrypted backup syncing up to **5 child profiles** across Mom's phone, Dad's phone, and the family tablet. Strictly opt-in so offline-first families remain zero-cloud.

21. **Family Voice Encouragement (Amma / Paati Mode)** — *Convert / Retain · $0 (local)*
    - **What it does:** Parents or grandparents record 5–8 short encouragement clips once (*"Shabash!"*, *"Arumai!"*, *"Let's try that word slowly!"*) plus optional bedtime voice greetings—so the child hears a loved one's voice while practicing.

---

### E. Kid-Safe Themes, Family Play & Milestones

22. **Kili Worlds, Sky Themes & Reading Collectibles** — *Habit · $0*
    - **What it does:** Seasonal themes extending `SkyScene.kt` (monsoon rain, temple festival lanterns, starry night, harvest Pongal morning), sticker albums, and Kili mascot hats/scarves unlocked strictly through **reading effort** inside the subscription (no loot boxes, no coins, no manipulative timers).

23. **Sibling Reading Co-Op & Milestone Certificates** — *Habit / Viral Growth · $0*
    - **What it does:** Gentle household-only co-op goal (*"Read 50 words together this week to unlock Kili's kite!"* — zero public leaderboards or stranger chat) plus beautiful printable PDF/PNG milestone certificates (*"Mastered all 12 Tamil Uyir letters!"*).

---

### F. Family & Party Games Arcade (Pass-and-Play · Offline)

> **Why party games are a growth engine:** One phone at a Diwali/Pongal dinner, road trip, or weekend class turns 4–8 relatives into players—creating laugh-out-loud memories and organic downloads while keeping BoliMoli 100% offline and stranger-safe.

24. **Antakshari Express (Word & Sound Chain)** — *Habit / Viral Growth · $0*
    - **What it does:** The timeless Indian word-chain game, upgraded with Kili listening live! Say a word starting with the last syllable/letter of the previous word (with gentle handicap options: kids get hints & extra seconds; adults get a fast timer).

25. **Heads-Up Dumb Charades (Act & Guess)** — *Convert / Viral Growth · $0*
    - **What it does:** Hold the phone to your forehead while family acts out animals, foods, festivals, vehicles, or actions in the learning language (picture + word cards so early readers can play too). Tilt down when guessed, tilt up to pass, with a hilarious recap reel.

26. **Letter Housie / Tambola (Bingo)** — *Convert / Retain · $0*
    - **What it does:** Kili acts as the lively caller for letters, vowel signs, or vocabulary words while family or a classroom marks matching tiles—pairs directly with **auto-generated printable Tambola tickets** from the PDF kit tool.

27. **Hot Potato (Rapid-Fire Tabla Beat)** — *Habit · $0*
    - **What it does:** A playful rhythmic tabla/mridangam beat speeds up while players pass the phone, shouting a word for the shown letter or category (*fruits, colors, animals*) before the beat stops. Funny Kili dance challenge instead of harsh elimination.

28. **Tongue-Twister Showdown** — *Viral Growth / Retain · $0*
    - **What it does:** Traditional, kid-friendly Indian tongue twisters (e.g., Tamil `ழ / ள / ல` twists, Hindi *kachcha papad pakka papad*, regional classics). Record each player's attempt, replay the funniest takes back-to-back, and award family vote stickers!

29. **Family Relay Reading Race** — *Habit · $0*
    - **What it does:** 2-team pass-and-play (*Kids vs. Grown-ups*, or sibling teams). Each player reads one sentence of a silly folk tale aloud; BoliMoli scores accuracy & speed live with confetti handoffs and a dramatic photo-finish summary.

30. **Living-Room Treasure Hunt ("Find It & Say It!")** — *Habit · $0*
    - **What it does:** Kili calls out a letter sound (*"Bring something starting with ம / म!"*). Players race to find a real household object, tap "Found it!" (optional photo stamp card for the round), and say its name aloud to earn team stars.

31. **Riddle Night ("Vidukathai" / "Paheli" Battle) & Forbidden Word** — *Retain · $0*
    - **What it does:** Two modes for older kids (7–12) and parents/grandparents: **Riddle Showdown** (classic regional riddles, proverbs, & festival trivia with game-show sounds) and **Don't Say It!** (describe a word in the learning language without using 2 forbidden words).

---

### G. B2B / Educator Tier (Long-Term)

32. **BoliMoli Schools & Tutors (Classroom Mode)** — *Expand · Med*
    - **What it does:** Built for weekend diaspora language schools (Tamil Sangams, Balavihars, Hindi schools) and tuition teachers.
    - **Includes:** Roster for 15–30 students, assigned weekly passages (or scanned textbook chapters), class-wide letter struggle heatmap, homework completion checks, and one-click term report PDFs. *(Plus big-screen classroom mode for Letter Housie, Antakshari & Riddle Night!)*

33. **Festival & Road-Trip Party Bundles** — *Convert / Retain · Low*
    - **What it does:** Curated seasonal game packs (Pongal, Diwali, Onam, Bihu, Ugadi, Summer Flight/Car-Ride Packs) with custom card decks, themed music beats, and printable party kits—fresh drop every major holiday.

---

## 3. Subscription Packaging & Pricing Matrix

| Tier | Target Audience | Pricing Idea | What's Included |
| :--- | :--- | :--- | :--- |
| **Free Forever** | All learners (acquisition & ratings) | **$0 / ₹0** | Entire current BoliMoli app (all 22 languages, core path, basic tracing, built-in stories/songs, pasted reader, accurate basic dashboard, offline speech packs). |
| **BoliMoli Plus** *(Family Plan — up to 5 kids)* | Parents & NRI diaspora families | **India:** ₹99–₹149/mo · ₹799–₹1,199/yr<br>**NRI (US/UK/CA/SG/AU):** $4.99–$6.99/mo · $39.99–$49.99/yr | All features in **Sections 2A–2F**, including monthly story drops, downloadable voice packs, PDF worksheets, OCR, spaced repetition, bedtime mode, fluency reports, and the full **Family & Party Games Arcade**. **7-day free trial** on annual plan. |
| **Founders Lifetime** *(Limited launch promo)* | Early believers & launch funding | **India:** ₹2,499–₹3,499 one-time<br>**NRI:** $99–$129 one-time | Lifetime access to Plus features (excluding any heavy cloud-API add-ons if introduced later). Cap by date or first 500–1,000 families. |
| **BoliMoli Schools** *(Phase 3)* | Weekend schools & tutors | Annual per-class license (e.g., $99–$199/yr per 25 seats; India school pricing ₹4,999–₹9,999/yr) | Everything in Plus + classroom roster, assignments, struggle heatmaps, bulk term PDF reports. |

### Optional Price/Packaging Experiments
- **Anchor on Annual:** Show Annual as the primary recommended option (*"Save ~40% · less than a cup of coffee/month"*).
- **No Single-Language Paywall Confusion:** One **All-Languages Family Pass** feels generous, simplifies billing, and delights multilingual Indian households.
- **Pause / Vacation Option:** Allow parents to pause during school exams/travel rather than cancel outright (Google Play Billing supports pause/resubscribe flows).

---

## 4. Paywall Placement & Conversion Playbook (Kid-Safe)

1. **Right Moment, Not Random Popups:**
   - Never interrupt a child mid-lesson with an upsell.
   - Surface quiet **"Plus"** entry points inside `ParentDashboardScreen` (e.g., *"Export custom worksheet"*, *"View monthly fluency report"*, *"Scan textbook page"*), plus one gentle preview of a locked story pack showing a real sample page.
2. **Aha-Moment First:**
   - Let every parent experience **1 free personalized PDF worksheet** and **1 free Snap & Read scan** (or a 7-day trial) so conversion happens after real value is felt.
3. **Monthly Proof-of-Value Digest (Local Notification / Card):**
   - *"This month: 42 new words read, 2.1 hrs practiced, fluency up 18%!"* — drives strong annual renewals with zero spam.
4. **Grandparent & Party Sharing Loop:**
   - Audio keepsakes, milestone certificates, and party game winner cards include a tasteful, unobtrusive *"Made with BoliMoli"* watermark—turning family gatherings and happy parents into your strongest organic referral channel.
   - Give free users **1 free starter party-game deck** (e.g., 10 *Dumb Charades* cards or 1 *Antakshari* round) so families immediately taste the fun and unlock the full deck/game modes for parties & festivals.

---

### 4.1 All-Language Data-Driven Architecture (Logic Abstracted from Data)

Every premium feature in Section 2 must follow BoliMoli's existing [language-pack-contract.md](language-pack-contract.md) philosophy: **zero language-specific Kotlin branches** (no `if (languageId == "ta")`, no hardcoded Tamil segmentation/rules inside engines). Adding content or a 23rd language means editing JSON only.

| Shared Abstraction Layer | What Lives in Kotlin (Engine) | What Lives in `curriculum/<id>/` (Data) |
| :--- | :--- | :--- |
| **Script & Grapheme Ops** | One `ScriptAdapter` interface using `LetterSplitter`, `pack.direction` (`ltr`/`rtl`), sentence terminators, `speechRules` (`loneConsonantCarrier`, `virama`), and `unit.text`/`base`/`vowel` links | `pack.json` + `units.json` (letters, syllable joins, multi-char stems, `sampleForms`, `containsOnly`) |
| **Tracing & PDF Worksheets** | `TracingCoachEngine` + `WorksheetPdfGenerator` (renders A4 PDFs, stroke animations, hit corridors in `dp`) | Optional `stroke-guides.json` (`unitId` → verified normalized stroke paths + arrows); falls back to free tracing / outline tracing if absent |
| **Confusing-Sound Drills** | `MinimalPairDrillEngine` (side-by-side record/replay, scoring, progress) | Optional `sound-pairs.json` (e.g., `["ழ", "ள", "ல"]` for `ta`, aspirated/unaspirated pairs for `hi`/`bn`/`mr`, retroflex vs. dental, etc.) + optional `tipKey` |
| **Graded Stories & Q&A** | `StoryReaderEngine`, `ComprehensionEngine`, `BedtimePlayer` | Extended `stories.json` (`packId`, `tier`, `level`, `isPremium`, optional `questions[]` with `prompt`, `choices[]`, `correctIndex`, `audioAssetKey`) |
| **Book About Me (Decodable)** | `StoryTemplateEngine` (fills slots & filters strictly by the child's mastered `units.json` IDs!) | `story-templates.json` (grammar-safe sentence templates per language with `{childName}`, `{animal}`, `{family}`, `{festival}`, `{word}` slots—never machine-translated word-by-word) |
| **Bilingual Bridge** | `CrossLanguageBridge` (joins words across any two packs via `concept` keys) | Existing `words.json` `concept` keys (no duplicate translation tables needed!) |
| **Spaced Repetition & Fluency** | `MemoryGardenEngine` (SM-2 intervals), `FluencyTracker` (WPM, hesitation pauses, weekly plan) | Purely keyed by `<languageId>:<unitId>` / `wordId` / `storyId`—automatically works for all 22 languages |
| **Smart Placement Check** | `PlacementEngine` (binary/adaptive sampling across `units.json` `difficulty` & `reading-practice.json` grades) | Existing `units.json` + `reading-practice.json` |
| **Transliteration Fader** | `TransliterationFadeEngine` (fades hint opacity per mastered unit ID) | Existing `unit.transliteration` + `word.transliteration` |
| **Party Games Arcade** | One engine per game (`AntakshariEngine`, `CharadesEngine`, `TambolaEngine`, `HotPotatoEngine`, `TongueTwisterEngine`, `RelayRaceEngine`, `TreasureHuntEngine`, `RiddleEngine`, `ForbiddenWordEngine`) | Shared `game-decks.json` (`charades`, `taboo`, `treasureHunt`—preferring `concept` refs so decks translate cleanly across packs!), `tongue-twisters.json`, `riddles.json`, plus automatic reuse of `units.json`, `words.json`, and `stories.json` |
| **Exam Prep & Party Bundles** | `BundleCatalog` + `PackEntitlementGate` (unlocks packs by `bundleId` & `isPremium`) | `bundles.json` (e.g., Samacheer/CBSE/diaspora grade mappings, Pongal/Diwali/Onam/Bihu festival decks) |
| **Studio Native Voices** | `VoicePackManager` (on-demand Play Asset Delivery / CDN download, seamless fallback to TTS) | Optional `voices.json` (`voiceId`, `accentLabel`, `style`: `teacher`/`storyteller`/`bedtime`, `audioIndex`) |

#### Non-Negotiable Rules for Multi-Language Parity
1. **Migrate Tamil off Kotlin first:** Move Tamil's remaining hardcoded letters, words, and stories into `assets/curriculum/ta/*.json` so all 22 languages execute the **exact same code paths**.
2. **Honest capability gating (no faking):** Every optional premium data file uses `schemaVersion: 1`, `reviewStatus: "draft" | "reviewed"`, and `shortfalls`. If a language does not yet have verified `stroke-guides.json`, `sound-pairs.json`, or `tongue-twisters.json`, that specific sub-feature gracefully hides (or labels *"Coming soon for <language>"*) instead of crashing or showing guessed content.
3. **Script- & RTL-safe engines:** Every game, worksheet PDF, story card, OCR post-processor, and UI layout must honor `pack.direction` (`ltr`/`rtl`), use `LetterSplitter` / `ScriptAdapter` (never Tamil-only code), and resolve fonts per `languageId` (never forcing Tamil font onto other scripts).
4. **Concept-first content reuse:** Author universal packs (`charades`, `treasure_hunt`, `taboo`, `book_about_me` categories, `tambola` word mode) by referencing `words.json` `concept` IDs wherever possible—adding a word once unlocks it across vocabulary, quiz, bridge mode, *and* party games!
5. **Automated 22-language contract tests:** Extend the existing `content/` test suite with `PremiumPackValidator` checking schema, ID immutability, grapheme rules (e.g., `Antakshari` starting-letter extraction, `Tambola` tile uniqueness), RTL strings, and `shortfalls` across **all 22 folders**.

---

## 5. Phased Rollout Roadmap (Prioritized by Cost & Impact)

### Phase 1 — High-Margin, $0-Server Launch (Ship First)
- **Contract-first foundation:** Migrate Tamil to JSON packs + build `ScriptAdapter`, `EntitlementState`, and `PremiumPackValidator` across all 22 languages (zero `if (languageId == "ta")` code)
- Billing entitlement layer (`SubscriptionManager` / Play Billing) behind a parental gate
- Personalized printable PDF worksheets & activity kits (4 templates from `NEEDS_PRACTICE` units)
- Kili's Memory Garden (local spaced repetition)
- Fluency Insights (WPM, streaks, weekly 3-minute plan) & Milestone Certificates
- Guided stroke-order overlay on `TracingCanvas` (starting with Tamil)
- Transliteration Fader & Smart Placement Check
- Seasonal `SkyScene.kt` themes & illustrated Kili accessories
- First 2–3 graded cultural story packs (Tamil & Hindi) + "Book About Me" offline template builder
- First 2 low-effort, high-joy party games: **Antakshari Express** & **Heads-Up Dumb Charades** (plus printable **Letter Housie** tickets)

### Phase 2 — Breakout Differentiators & Daily Rituals
- Snap & Read OCR textbook scanner + **"My Shelf"** saved scans
- Bedtime Audio Stories & Sleepy-Time Mode
- First downloadable studio **Native Voice Packs** (Tamil Indian/Sri Lankan + Hindi)
- Audio Keepsakes & Story Postcards (WhatsApp sharing)
- Bilingual Bridge tap-to-translate stories + Reading Comprehension Voice Q&A
- Family Voice Encouragement (local grandparent/parent recordings)
- Full Party Games Arcade (**Hot Potato**, **Tongue-Twister Showdown**, **Family Relay Reading Race**, **Treasure Hunt**, **Riddle Night / Forbidden Word**) + first **Festival Party Bundle**

### Phase 3 — Scale, Retention & B2B Revenue
- School Board & Heritage Exam Prep Packs (Samacheer, CBSE, diaspora grades)
- Snap & Grade Handwriting (on-paper photo check)
- Confusing-sound deep dives & "Sound Safari" voice mini-games
- Optional end-to-end encrypted Family Cloud Sync
- **BoliMoli Schools & Tutors** Classroom Mode

---

## 6. Key Policy & Architecture Decisions to Update

> **Important alignment with `docs/TASKS.md` Section 7 ("Settled Decisions"):** Before shipping monetization, explicitly revisit these two prior constraints so the project docs stay consistent:
> 1. `TASKS.md` currently states *"No PIN and no parental gate. No ads, purchases, analytics, trackers or crash reporting."* → Update to: **No ads, no third-party trackers, no manipulative child purchases; add a lightweight parental gate strictly around Play Billing subscriptions.**
> 2. `TASKS.md` currently states *"No INTERNET permission."* → Adding Google Play Billing and optional cloud/CDN packs requires network permission and an updated Play Store **Data Safety** declaration.

### Compliance & Technical Checklist
- **Privacy Promise:** Keep all core child audio, speech recognition (Sherpa-ONNX), and profile progress **100% on-device** unless a parent explicitly opts into Family Cloud Sync.
- **Google Play Families Policy:** Every price, trial badge, and purchase button **must** sit behind a parental gate with clear renewal dates, price after trial, and one-tap link to manage/cancel in Play Store.
- **Offline Resilience:** Cache verified entitlement state locally with a generous grace window (e.g., 7–14 days) so traveling/offline families never lose access to paid features they already bought, and free features **never** block on billing checks.
- **Data-driven engines:** Games like *Antakshari Express*, *Heads-Up Dumb Charades*, *Letter Housie*, and *Treasure Hunt* ship for **all 22 languages simultaneously** on day one because they read directly from `units.json`, `words.json`, and `concept` IDs; hand-curated content (`stroke-guides.json`, `sound-pairs.json`, `tongue-twisters.json`, `riddles.json`) rolls out incrementally via JSON with zero app releases needed once the engines exist.
- **Key Metrics to Track (Privacy-Safe Play Console / Aggregated Only):** Trial start rate, trial-to-paid conversion, Day-30 / Annual retention, monthly vs. annual split, and top parent feature clicked before subscribing.
