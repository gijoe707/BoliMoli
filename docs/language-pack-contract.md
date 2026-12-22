# Language Pack Contract v1

A pack is a set of bundled JSON assets under `app/src/main/assets/curriculum/<language-id>/`.

## Required metadata (`pack.json`)

- `schemaVersion`: integer, currently `1`
- `id`: two- or three-letter language ID
- `nativeName`, `englishName`, `script`, `direction`
- `ttsLocale`, `sttLocale`
- `reviewStatus`: `draft` or `reviewed`
- `speechRules`: optional pack-driven carrier/virama and twin rules

## Required content files

- `units.json`: stable unit records
- `groups.json`: ordered teaching groups
- `words.json`: graded dictionary records
- `stories.json`: original or public-domain stories
- `reading-practice.json`: reading progression
- `prompts.json`: learning-language feedback and exercise copy
- `exercises.json`: references to shared exercise template IDs only

Stable unit IDs use `<language-id>:<local-id>`. Legacy un-namespaced IDs are migrated on read.
Exercise templates are named in shared Kotlin; JSON must not contain code, callbacks, or class names.
