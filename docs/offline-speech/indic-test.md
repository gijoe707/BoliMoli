# Offline speech with IndicConformer

Speaking practice works in two ways:

- **Offline:** AI4Bharat IndicConformer, run on the phone with sherpa-onnx, once the language has been downloaded.
- **Online:** the phone's speech recognizer (usually Google's) until then. A phone that already has its own offline
  speech for the language (often Hindi) keeps using that.

Parents download and delete languages in the parent dashboard; the learning-language step of onboarding shows the same
choice. Phones that are not 64-bit, or have under about 3 GB of memory, are offered online only.

Every screen that listens uses the downloaded model, through `SpeechRecognizerEngine` and `StreamingSpeechListener`.
In reading aloud there are no partial results: words are marked after each pause.

## Delivery
Each language is a Play on-demand asset pack (`speech_<language>`, about 200 MB), so the app still has no INTERNET
permission. Play's limits are 1.5 GB per pack and 100 packs
([Play Console Help](https://support.google.com/googleplay/android-developer/answer/9859372)).

## Build
The library and the models are not in Git. Fetch them first, naming the languages to pack:

```sh
sh tools/fetch-speech.sh ta    # or "all": the 22 languages need about 20 GB free to fetch and build
./gradlew :app:bundleDebug -PspeechTest
```

A release bundle holds only the packs that were fetched. Languages without one show as unavailable to download.

## Install on a phone with the pack
An APK installed with `adb install` has no packs. Use
[bundletool](https://developer.android.com/guide/playcore/asset-delivery/test) with local testing:

```sh
java -jar bundletool.jar build-apks --local-testing --connected-device --bundle=app-debug.aab --output=test.apks
java -jar bundletool.jar install-apks --apks=test.apks
```

This cannot test network errors or waiting for Wi-Fi. A real Play download needs an internal testing release.

## Measured on the phone (Moto G67 Power 5G, 2026-12-26)
The 19 saved Tamil recordings, run through `IndicModel` inside the test app: 17 accepted, about 0.2 s each, model load
1.4 s, peak memory of the test process 521 MB. ன/ண are treated as the same, a rule chosen after seeing these
recordings, so 17 is not an independent measure. Live results are in [real-voice.md](real-voice.md). One adult voice,
Tamil only.

## Before this could ship
- These model files are a third party's re-export of AI4Bharat's gated originals: the licence terms need reading.
- No child has tried it. On a PC with computer-generated speech, Sindhi matched 0 of 30 words, Manipuri 7 and Kashmiri 13.
- Eleven languages have not been measured at all.
- The online route and a real Play download are not yet verified.
- The new settings text is in English only.
