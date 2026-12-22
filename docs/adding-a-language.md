# Adding a language pack

1. Add `app/src/main/assets/curriculum/<id>/` with `pack.json`, `units.json`, `groups.json`, `words.json`, `stories.json`, `reading-practice.json`, `prompts.json`, and `exercises.json`.
2. Set `reviewStatus: "draft"` until a native reviewer approves it. Never generate or claim recordings, tracing, or stroke data.
3. Use stable namespaced IDs such as `<id>:unit_<local-id>`.
4. Set TTS/STT locale tags and optional pack speech rules.
5. Register the pack in `LanguageRegistry`.
6. Run `tools/sync_locale_strings.py` for UI fallback parity and the unit/locale validation tests.
7. Test Tamil and the new pack without a network. Native speech and font checks remain real-device blockers.
