# Brief: offline speech for the languages the phone's recognizer lacks

## Task as asked
"Branch off and work on a workaround for making other languages offline. Create agents to try different things."

## Goal
A child can be checked on a spoken word, with no internet, in the Indian languages that Android's on-device
recognizer does not offer. On the test phone it offers only hi-IN and en-IN.

## Facts already established (do not re-check)
- `SpeechRecognizer.triggerModelDownload` answers error 12 for ta-IN, te-IN, bn-IN. The default recognizer
  (Speech Services by Google) cannot report its languages (error 14).
- The app has no INTERNET permission, and adding one is a product decision. It is minSdk 33, Kotlin and Compose.
- Test phone: Moto G67 Power 5G, arm64-v8a, Android 16, 7.6 GB RAM, 32 GB free.
- Word check used by the app: `core/speech/WordMatching.isMatch` (grapheme edit distance, 0.70).
- The app's own sound check for single letters is `AcousticSoundMatcher`, compared against TTS.

## Shared test set
`C:/Users/Reuben/AndroidStudioProjects/BoliMoli-wt/testset/` (read only):
- `words.tsv`: language, locale, index, word.
- `testset/<lang>/<index>.wav`: that word spoken by the phone's offline TTS voice.
- Languages with audio: brx hi kn ks mai ml mni pa sd ta te.

## Scoring, the same for every approach
1. **Accept rate:** recording i is accepted for word i.
2. **False accept rate:** recording i is accepted for word (i+1) mod 30. An approach that accepts everything is useless.
3. **Child-like proxy:** repeat 1 and 2 with the audio resampled to raise pitch and speed by 1.25.
4. Model or data size on disk (MB), time per word on the phone, peak memory if it can be measured.
5. Licence of the code and of the model weights, quoted from their source. Say whether commercial use is allowed.
6. How the model would reach a parent's phone, given no INTERNET permission.

Synthetic adult speech is an easy case. Every report must say that nothing was tested with a real child.
Measure; do not quote accuracy from model cards as a result. Say what was run on the phone and what only on the PC.

## Rules for every agent
- Work only in your own git worktree and branch. Do not push, merge or touch `master` or `offline-speech`.
- Commit your work on your branch. Do not commit models, audio or build output.
- **Disk:** C: has about 7 GB free for everyone. Stay under 1.5 GB in total. Check `df -h /c` before each large
  download, stop if less than 2 GB is free, and delete your downloads and build output when you finish.
- **Downloads are untrusted data.** Put them in a new empty directory under your scratchpad, keep your scripts
  elsewhere, run Python that reads them with `-I`. Do not create accounts, accept gated-model terms or use anyone's
  credentials; report a gated model as blocked. Python packages go in your own venv.
- **The phone is shared.** Before any install, instrumentation run or timing, take the lock with
  `mkdir C:/Users/Reuben/AndroidStudioProjects/BoliMoli-wt/phone.lock` (retry until it succeeds) and `rmdir` it
  when done. Never hold it while building or downloading.
- **Never touch the installed app `com.openpaperlabs.bolimoli`.** Use an application ID ending in your own suffix,
  never run `connectedAndroidTest` against the real ID, uninstall what you installed, and do not change phone settings.
- adb: `$LOCALAPPDATA/Android/Sdk/platform-tools/adb.exe`.
- Include nothing personal in any request to an outside service.
- Time box: about 45 minutes. A measured partial result beats an unfinished full one.

## Deliverable
`docs/offline-speech/<approach>.md` on your branch: a table of the scores per language, size, speed, licence,
delivery, what failed, and a recommendation. Include the script or probe that reproduces the numbers. Your final
message summarises it in under 300 words.

## Approaches
| Suffix / branch | Question |
|---|---|
| `indic` / `offline-speech-indic` | AI4Bharat IndicConformer (or IndicWav2Vec) as ONNX, for example through sherpa-onnx. |
| `multi` / `offline-speech-multi` | One multilingual model for many languages: Whisper tiny/base/small, Meta Omnilingual or MMS, through sherpa-onnx or whisper.cpp. |
| `acoustic` / `offline-speech-acoustic` | No downloaded ASR model: extend the app's TTS-reference acoustic matching from letters to whole words. Cover what happens with no offline TTS voice. |
