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

## IndicConformer live on the phone (2026-12-26)
Same speaker, Tamil word practice in the test build, 25 words, about 0.17 s a check.

- **Genuine attempts:** 27 of 28 accepted. The one rejection was மாசி written as மசி; the next try passed.
- **Deliberately wrong words:** 0 of 13 accepted. They included close ones: நாக்கு for நான்கு, கை for தை.
- One attempt with no speech heard.

The speaker said which rejections were deliberate; accepted attempts are taken to be genuine. கார்த்திக் was accepted
for கார்த்திகை. `WordMatching` asks for 70 % of the letters, so one wrong letter can pass in a word of four or more.
Still one adult speaker: no child has been tested.
