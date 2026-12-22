# UI String Inventory

## Externalized
- App name and core navigation/settings labels are in `res/values/strings.xml`.
- Tamil translations exist for the core key set.
- The 20 non-Tamil non-English locale folders contain complete English fallback key sets until native translation is reviewed.

## Naming convention
User-visible keys use `screen_element_purpose`, for example `ui_learning_language`, `ui_interface_language`, and `ui_english_fallback_tag`.

## Remaining audit
The Compose screens still contain substantial direct text, including titles, prompts, dialogs, and accessibility descriptions. It remains outside the current Tamil behavior baseline and must be migrated incrementally through `strings.xml` in later passes.

## High-priority audited surfaces
- Drawer/settings: learning language and interface language use stable UI keys; bundled learning languages are available without a preview toggle.
- Curriculum: learning path title and letter-grid headings consume active pack names where supported.
- Audio: shared APIs are language-neutral; learning feedback copy remains pack-owned content and must not enter `strings.xml`.
