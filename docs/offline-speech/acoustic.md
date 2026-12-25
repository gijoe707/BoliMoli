# Offline speech, approach `acoustic`: compare the child's word with the phone's TTS

No ASR model. The recording is compared (MFCC and DTW, the letter matcher's features) with TTS audio of the target
word and of other words. It passes when the target is practically the closest and stands out from the rest.
Code: `core/speech/WordAcousticMatcher.kt`. **It is not wired into any screen.**

**Nothing was tested with a real child, or with any human voice. No microphone was used.** All audio is synthetic
adult TTS, so read these scores as an upper bound.

## What was measured
- References: the shared test set (the phone's default TTS voice).
- Recordings (never the reference audio): `same` = the same voice at rate 0.75 and pitch 1.2; `other` = a different
  installed offline voice (gender not checked). White noise at 20 dB SNR and 0.3 s of
  padding were added to every recording. x1.25 = the child-like proxy.
- Some voice names give audio byte-identical to the default voice. Those were dropped, which leaves brx, ks, mai, mni
  and sd with no second voice.
- Constants (tie margin 1.03, stand-out ratio 0.90) were picked on hi and ta, other voice. Those rows are not held out.
- "Unknown word": the word actually said is not among the compared words. This is the honest false accept figure.
  "Word in peers": it is among them.
- Scoring ran on the PC with the app's Kotlin code. TTS synthesis and timing ran on the phone.

## Shared test set (percent, 29 other words compared)
| lang | recording voice | accept | false accept: unknown word / word in peers | top-1 | x1.25 accept | x1.25 false accept | x1.25 top-1 |
|---|---|---|---|---|---|---|---|
| brx | same | 100 | 3 / 0 | 97 | 93 | 7 / 0 | 93 |
| hi | same | 97 | 7 / 0 | 97 | 97 | 3 / 0 | 97 |
| hi | other | 100 | 7 / 0 | 100 | 97 | 0 / 0 | 93 |
| kn | same | 80 | 7 / 0 | 73 | 83 | 3 / 3 | 73 |
| kn | other | 73 | 7 / 3 | 63 | 77 | 0 / 0 | 53 |
| ks | same | 100 | 0 / 0 | 97 | 100 | 3 / 0 | 93 |
| mai | same | 97 | 10 / 0 | 93 | 93 | 13 / 3 | 90 |
| ml | same | 97 | 13 / 0 | 97 | 100 | 10 / 0 | 100 |
| ml | other | 83 | 10 / 3 | 83 | 97 | 10 / 0 | 90 |
| mni | same | 97 | 0 / 0 | 97 | 90 | 0 / 0 | 83 |
| pa | same | 100 | 0 / 0 | 100 | 100 | 0 / 0 | 100 |
| pa | other | 83 | 3 / 0 | 83 | 87 | 3 / 0 | 80 |
| sd | same | 90 | 10 / 0 | 87 | 83 | 13 / 3 | 80 |
| ta | same | 97 | 3 / 0 | 97 | 97 | 3 / 3 | 97 |
| ta | other | 70 | 7 / 7 | 57 | 83 | 7 / 7 | 63 |
| te | same | 80 | 3 / 0 | 80 | 83 | 7 / 0 | 83 |
| te | other | 80 | 7 / 0 | 80 | 70 | 10 / 0 | 67 |

| all languages: recording voice, other words compared | speed | accept | false accept unknown | false accept in peers | top-1 of 30 |
|---|---|---|---|---|---|
| other voice | 1.0 | 82 | 7 | 2 | 78 |
| other voice | 1.25 | 85 | 5 | 1 | 74 |
| other voice, 5 peers | 1.0 | 91 | 13 | 13 | 78 |
| other voice, 5 peers | 1.25 | 92 | 13 | 13 | 74 |
| other voice, 9 peers | 1.0 | 86 | 11 | 11 | 78 |
| other voice, 9 peers | 1.25 | 91 | 12 | 12 | 74 |
| same voice, slower and higher | 1.0 | 94 | 5 | 0 | 92 |
| same voice, slower and higher | 1.25 | 93 | 6 | 1 | 90 |
| same voice, slower and higher, 5 peers | 1.0 | 97 | 12 | 12 | 92 |
| same voice, slower and higher, 5 peers | 1.25 | 97 | 12 | 12 | 90 |
| same voice, slower and higher, 9 peers | 1.0 | 97 | 10 | 10 | 92 |
| same voice, slower and higher, 9 peers | 1.25 | 96 | 9 | 9 | 90 |

## Languages without test-set audio
Same method, but references and recordings were both synthesized by my probe. Not comparable with the other
approaches' shared scores.

| lang | recording voice | accept | false accept: unknown word / word in peers | top-1 | x1.25 accept | x1.25 false accept | x1.25 top-1 |
|---|---|---|---|---|---|---|---|
| as | same | 97 | 0 / 0 | 90 | 90 | 3 / 0 | 83 |
| bn | same | 100 | 3 / 0 | 97 | 97 | 3 / 0 | 93 |
| bn | other | 100 | 0 / 0 | 90 | 90 | 3 / 0 | 83 |
| doi | same | 97 | 13 / 3 | 97 | 97 | 13 / 3 | 87 |
| gu | same | 90 | 3 / 3 | 80 | 90 | 7 / 0 | 83 |
| gu | other | 83 | 3 / 3 | 77 | 80 | 3 / 3 | 70 |
| kok | same | 100 | 0 / 0 | 100 | 100 | 3 / 0 | 100 |
| mr | same | 100 | 10 / 0 | 97 | 100 | 7 / 0 | 93 |
| mr | other | 80 | 7 / 3 | 70 | 90 | 10 / 7 | 87 |
| ne | same | 97 | 7 / 3 | 90 | 100 | 10 / 0 | 100 |
| or | same | 100 | 0 / 0 | 100 | 97 | 3 / 0 | 97 |
| sa | same | 100 | 7 / 0 | 97 | 100 | 10 / 0 | 100 |
| sat | same | 100 | 3 / 0 | 100 | 100 | 3 / 0 | 100 |
| ur | same | 93 | 0 / 0 | 90 | 97 | 7 / 0 | 93 |
| ur | other | 87 | 7 / 3 | 77 | 90 | 7 / 0 | 83 |

| all languages: recording voice, other words compared | speed | accept | false accept unknown | false accept in peers | top-1 of 30 |
|---|---|---|---|---|---|
| other voice | 1.0 | 88 | 4 | 3 | 78 |
| other voice | 1.25 | 88 | 6 | 3 | 81 |
| other voice, 5 peers | 1.0 | 93 | 12 | 12 | 78 |
| other voice, 5 peers | 1.25 | 95 | 13 | 13 | 81 |
| other voice, 9 peers | 1.0 | 94 | 9 | 9 | 78 |
| other voice, 9 peers | 1.25 | 96 | 12 | 12 | 81 |
| same voice, slower and higher | 1.0 | 98 | 4 | 1 | 94 |
| same voice, slower and higher | 1.25 | 97 | 6 | 0 | 94 |
| same voice, slower and higher, 5 peers | 1.0 | 99 | 16 | 16 | 94 |
| same voice, slower and higher, 5 peers | 1.25 | 98 | 16 | 16 | 94 |
| same voice, slower and higher, 9 peers | 1.0 | 98 | 15 | 15 | 94 |
| same voice, slower and higher, 9 peers | 1.25 | 98 | 13 | 13 | 94 |

## Reading the numbers
- With the same voice it works well. With a different voice, the nearer case to a real speaker, it is weaker and
  uneven: ta 70, kn 73 accept.
- Accuracy depends on how many words it compares with. With 9 or 5 others, about 1 wrong word in 8 to 10 is accepted.
- It only says "more like this word than like those words". It does not recognise speech. Words that differ by one
  sound, mispronunciations and babble were not tested, and are the likely failures.
- Per-word cepstral mean normalisation was tried and scored worse (hi and ta, other voice).

## Size, speed, memory (Moto G67 Power 5G)
| other words compared | check per word | building references (once per word set) | process PSS |
|---|---|---|---|
| 29 | 224-422 ms (hi, ta, ml) | 402-465 ms for 30 words, after synthesis | 38-46 MB |
| 9 | 97-254 ms | 106-184 ms for 10 words | 34-49 MB |

Single thread, 10 words per cell, screen locked. PSS was sampled after each batch, so it is not a true peak.
Synthesis took roughly 0.1 s per word. Model size on disk: none. App code: one small Kotlin file.

## Licence
No third-party code or model weights are added, so there is nothing new to quote. The new code is the project's own.
The voices belong to the phone's TTS engine (Speech Services by Google, proprietary); the app calls them through
Android's `TextToSpeech` and redistributes nothing. Commercial use of the matcher is not restricted by any new
dependency. Google's terms for using synthesized audio this way were not reviewed.

## Delivery, and no offline TTS voice
The app ships nothing extra and needs no INTERNET permission. References come from the TTS engine.

- In the first probe run, 11 languages (as bn doi gu kok mr ne or sa sat ur) reported **no installed offline voice**.
  About 12 minutes later all 22 reported one. The likely cause is that the probe's `setLanguage` calls made Google TTS
  fetch them; this was not verified. **The test phone therefore probably has more voice data than before.**
- That the voices work with the network off was not verified (phone settings were not changed).
- The app cannot assume a voice is installed. With none there is no reference and this approach cannot check anything:
  check `Voice.isNetworkConnectionRequired` and `notInstalled`, ask the parent to install the voice in Android's
  text-to-speech settings (once, online), and until then keep today's behaviour. A network voice is no use offline.
- A possible fallback, untested: a parent records each word once and that recording is the reference.
- `PhoneVoice.select` only checks that the language is accepted, not that the voice is offline.

## What failed
- Recognising the word with few comparison words (see above).
- Testing with other voices in brx, ks, mai, mni, sd (and the same case in the second table): only one distinct voice
  among those tried.
- At most two extra voice names per language were tried.

## Recommendation
Do not use this as the main offline word check. It is a reasonable stopgap or "practice mode" where a wrong accept is
cheap, with at least 20 comparison words, for languages where no ASR model is good enough. Prefer an ASR approach if
`indic` or `multi` gets close to these accept rates. Before any use, record real children and re-tune the two
constants; the accept rate will probably be well below what is shown here.

## Reproduce
From `docs/offline-speech/acoustic-probe/` (Git Bash; uses Android Studio's `kotlinc` and the SDK build tools):

```sh
sh build.sh <dir>                       # probe.apk; PROBE_LANGS="as bn ..." picks other languages
adb install -r <dir>/probe.apk
adb shell am start -n com.openpaperlabs.bolimoli.acoustic/probe.ProbeActivity   # wait for "ALL DONE" (logcat -s probe)
adb shell am start -n com.openpaperlabs.bolimoli.acoustic/probe.ProbeActivity --es mode time   # after a force-stop
adb pull /sdcard/Android/data/com.openpaperlabs.bolimoli.acoustic/files/out <pulled>
adb uninstall com.openpaperlabs.bolimoli.acoustic

SP=../../../app/src/main/java/com/openpaperlabs/bolimoli/core/speech
kotlinc -include-runtime -d score.jar Score.kt $SP/{WordAcousticMatcher,AcousticSoundMatcher,SoundFingerprint,WavDecoder}.kt
java -jar score.jar <testset dir> <pulled>/out          # add "tune" or "extra"
```
