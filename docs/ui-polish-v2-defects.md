# UI polish v2 defects

| ID | Status | Notes |
|---|---|---|
| D1 | [x] | Gloss is drawn after `clip(shape)` |
| D2 | [x] | Lip uses the same shape as the face |
| D3 | [x] | KidsDepth no longer calls fillMaxWidth; chips wrap |
| D4 | [x] | Nunito variable `wght` axis per weight |
| D5 | [~] | Noto Sans Tamil and Baloo Thambi 2 are bundled. Many screens still pass a raw fontSize |
| D6 | [x] | SkyScene is full-screen; scaffold is transparent; kidsSky is a no-op when hosted |
| D7 | [x] | Top bar is the only back. Inner levels (reading group, vocabulary category, story, pasted text) register `NestedBackHandler`. Lesson keeps its close button (Phase 4). Quiz empty-state Back and lesson completion Back to path stay as content actions |
| D8 | [~] | Labels are columns beside the nodes. Road uses measured centers. Ribbons wrap. Not screenshot-checked |
| D9 | [x] | Node label is one line, smaller when the word is long |
| D10 | [x] | Track defaults to BoliTrack; white tracks are remapped |
| D11 | [~] | Quiz question column takes the remaining height instead of another full screen |
| D12 | [~] | Kili sits in the column above "I said it!". The stage can still be tall |
| D13 | [~] | Choice tiles use amber + retry icon. Some mic buttons still use BoliError |
| D14 | [ ] | Drawer and AlertDialog unchanged |
| D15 | [~] | Star, flame, check and retry are drawn. Other emoji remain |
| D16 | [~] | Sky titles use ink. Not every screen was restyled |
| D17 | [~] | Letter glyph sits in a fixed 48 dp box |
| D18 | [~] | Semantic colors added. Art.kt is still the illustration dump |
