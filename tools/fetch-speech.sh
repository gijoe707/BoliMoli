#!/bin/sh
# Downloads what offline speech needs and Git does not keep: the sherpa-onnx library, and one Play asset pack per
# language under speech-packs/ (the folder name must be the pack name). usage: sh tools/fetch-speech.sh all | ta [te ...]   (Git Bash on Windows works)
set -e
cd "$(dirname "$0")/.."
AAR=app/libs/sherpa-onnx-2.0.4.aar
REPO=parismitaglobalsolutions/indicconformer-sherpa-onnx
REV=9721eb71eea141fae0982cfcdb9dd2e3d4953c4a
check() { echo "$2  $1" | sha256sum -c --status || { echo "checksum mismatch: $1" >&2; rm -f "$1"; exit 1; }; }

mkdir -p app/libs
[ -f $AAR ] || curl -fsSL -o $AAR https://github.com/k2-fsa/sherpa-onnx/releases/download/v2.0.4/sherpa-onnx-2.0.4.aar
check $AAR 1a0408dd0b315e20c2f7a340476c56e5581e923f44e0dc38e9f7750640905efc

[ "$1" != all ] || set -- ta hi te kn ml bn mr gu pa or as ne ur sa kok mai sat brx doi ks mni sd

for l in "$@"; do
  dir=speech-packs/speech_$l/src/main/assets/indic/$l
  mkdir -p $dir
  cat > speech-packs/speech_$l/build.gradle.kts <<KTS
plugins { alias(libs.plugins.android.asset.pack) }

assetPack {
    packName.set("speech_$l")
    dynamicDelivery { deliveryType.set("on-demand") }
}
KTS
  # The checksum the repository lists for this file at the pinned revision
  sha=$(curl -fsSL https://huggingface.co/api/models/$REPO/tree/$REV/$l |
    sed 's/},{/}\n{/g' | grep '"path":"'$l'/model.int8.onnx"' | sed 's/.*"lfs":{"oid":"\([0-9a-f]*\)".*/\1/')
  [ -f $dir/model.int8.onnx ] || curl -fSL -o $dir/model.int8.onnx https://huggingface.co/$REPO/resolve/$REV/$l/model.int8.onnx
  check $dir/model.int8.onnx $sha
  [ -f $dir/tokens.txt ] || curl -fsSL -o $dir/tokens.txt https://huggingface.co/$REPO/resolve/$REV/tokens.txt
  check $dir/tokens.txt ee60967630213f31951817ac8b402b92ec18cce80718a24a49b388e56672dfb2
done
