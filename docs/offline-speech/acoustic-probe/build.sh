#!/bin/sh
# Builds and signs the probe APK without Gradle. Usage: sh build.sh <output dir outside the repo>
set -e
HERE=$(cd "$(dirname "$0")" && pwd -W 2>/dev/null || pwd)
ROOT="$HERE/../../.."
OUT="$1"; mkdir -p "$OUT/assets" "$OUT/classes"
SDK="$LOCALAPPDATA/Android/Sdk"; BT="$SDK/build-tools/36.0.0"; JAR="$SDK/platforms/android-36/android.jar"
KHOME="/c/Program Files/Android/Android Studio/plugins/Kotlin/kotlinc"
SPEECH="$ROOT/app/src/main/java/com/openpaperlabs/bolimoli/core/speech"
cp "$ROOT/../testset/words.tsv" "$OUT/assets/"
echo "${PROBE_LANGS:-brx hi kn ks mai ml mni pa sd ta te}" > "$OUT/assets/langs.txt"
"$KHOME/bin/kotlinc.bat" -jvm-target 11 -classpath "$JAR" -d "$OUT/classes" "$HERE/ProbeActivity.kt" "$HERE/Timing.kt" \
  "$SPEECH/SoundFingerprint.kt" "$SPEECH/WavDecoder.kt" "$SPEECH/AcousticSoundMatcher.kt" "$SPEECH/WordAcousticMatcher.kt"
"$BT/d8.bat" --min-api 33 --lib "$JAR" --output "$OUT" $(cd "$OUT/classes" && find . -name '*.class' | sed "s|^\.|$OUT/classes|") "$KHOME/lib/kotlin-stdlib.jar"
"$BT/aapt2.exe" link -I "$JAR" --manifest "$HERE/AndroidManifest.xml" -A "$OUT/assets" -o "$OUT/unsigned.apk"
(cd "$OUT" && jar uf unsigned.apk classes.dex)
"$BT/zipalign.exe" -f 4 "$OUT/unsigned.apk" "$OUT/probe.apk"
"$BT/apksigner.bat" sign --ks "$HOME/.android/debug.keystore" --ks-pass pass:android "$OUT/probe.apk"
ls -l "$OUT/probe.apk"
