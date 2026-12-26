# Offline speech on a real voice (2026-12-26)

19 recordings of 7 Tamil words, one speaker, recorded in the word practice screen of the test build on the Moto.
The speaker is taken to have said the word on screen each time. No child was tested.

| Check | Right word accepted | Words passed at least once | Wrong word accepted |
|---|---|---|---|
| Acoustic (in the test app) | 5/19 | 5/7 | not measured |
| IndicConformer Tamil, transcript with `WordMatching` | 15/19 | 6/7 | 0/684 |
| Omnilingual 300M, CTC verification at -3.44 | 16/19 | 6/7 | 16/684 (2.3 %) |
| Omnilingual 300M, CTC verification at -4.65 | 17/19 | 6/7 | 54/684 (7.9 %) |

- Models ran on the PC, the acoustic check on the phone.
- "Wrong word accepted" scores each recording against 36 other Tamil words. Nobody said a wrong word on purpose,
  and near-misses of one sound were not tested.
- All four IndicConformer rejections are ஆனி, written as ஆணி three times and ஆ நீ once. ன and ண sound alike in
  everyday Tamil, so the word check should probably treat them as the same.
