# IndicConformer in the test build

The test build (`-PspeechTest`, "BoliMoli offline test") checks a word with AI4Bharat IndicConformer when the model
is on the phone, and with the acoustic comparison when it is not. Word practice only. The normal app is unchanged.

## Build
Put `sherpa-onnx-2.0.4.aar` (58117176 bytes, sha256 `1a0408dd...05efc`, from the sherpa-onnx v2.0.4 release) in
`app/libs`, then `gradlew :app:assembleDebug -PspeechTest`.

## Copy the model to the phone
From `parismitaglobalsolutions/indicconformer-sherpa-onnx` on Hugging Face, revision `9721eb71`:
`ta/model.int8.onnx` (198 MB) and `tokens.txt`. After installing the app (Git Bash, `MSYS_NO_PATHCONV=1`):

```sh
P=com.openpaperlabs.bolimoli.offline
adb push ta/model.int8.onnx /data/local/tmp/indic_ta.onnx
adb push tokens.txt /data/local/tmp/indic_tokens.txt
adb shell run-as $P mkdir -p files/indic/ta
adb shell run-as $P cp /data/local/tmp/indic_ta.onnx files/indic/ta/model.int8.onnx
adb shell run-as $P cp /data/local/tmp/indic_tokens.txt files/indic/tokens.txt
adb shell rm /data/local/tmp/indic_ta.onnx /data/local/tmp/indic_tokens.txt
```

Uninstalling the app deletes the model and the saved recordings.

## Before this could ship
These model files are a third party's re-export of AI4Bharat's gated originals: the licence terms need reading.
How parents would get 198 MB per language without the INTERNET permission is not decided.
