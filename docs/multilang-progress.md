# Multi-language progress ledger
Last updated: 2026-12-22   Build: GREEN   Tests: 34 passing / 34 total
## NEXT ACTION
Continue native-review gates and remaining screen engine routing. Pack loading, Tamil golden parity, Hindi draft content, 22-locale fallbacks, active-pack grids/lessons, and TTS/STT locale routing are implemented.
## Task table
| ID | title | status | files touched | tests added | notes |
|---|---|---|---|---|---|
| P0.1 | Golden baseline test | [x] | docs ledger, app test tree | TamilGoldenBaselineTest, ProfileLogicTest, PackValidatorTest, LocaleResourceParityTest | 247 units, exercise sequence and pools verified |
| P0.2 | Existing tests | [x] | none | existing suites | 27/27 unit tests green |
| A1 | Pack contract and schema | [~] | docs/language-pack-contract.md, assets ta/hi | no | Contract and generated Tamil/Hindi JSON assets added |
| A2 | Pack model and registry | [~] | core/language | 5 tests | Validator/registry/draft metadata, JSON parser and AssetManager runtime loader added |
| B1 | Learning language in profile | [x] | ChildProfile/ProfileStore | ProfileLogicTest | Backward-compatible 3-field decode and 4-field persistence |
| B2 | Per-language progress | [~] | ProgressStore | no | Namespaced files and legacy ID migration implemented; draft preview/picker is now visible |
| C1-C6 | UI localization | [~] | res/values*, locales_config.xml, drawer | LocaleResourceParityTest | 22 locale config/fallback resources and live selector added; drawer/settings labels and accessibility labels now use resources |
| D1-D5 | Shared engines | [~] | LessonScreen, LetterGridScreens, MainActivity, AppAudioEngine, SpeechRecognizerEngine, StreamingSpeechListener, SpeechTextRules | SpeechTextRulesTest | Pack units reach grids/lessons; TTS/STT/streaming locale and carrier/virama rules are configurable; shared audio API names are neutral |
| E1-E4 | Additional packs | [~] | assets curriculum/hi | no | Hindi draft metadata and 49-unit asset added; native content unreviewed |
| F1-F4 | Hardening/docs | [~] | ledger/docs | no | Build/lint/assembly green; runtime pack loading and full docs remain |
## Decisions log pointer
docs/multilang-decisions.md
## Blockers pointer
docs/multilang-blockers.md
