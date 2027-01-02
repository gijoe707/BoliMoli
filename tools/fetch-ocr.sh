#!/bin/sh
# Downloads the text recognition models for photos (Tesseract tessdata_fast, Apache 2.0), which Git does not keep,
# each into its own Play asset pack under ocr-packs/. usage: sh tools/fetch-ocr.sh   (Git Bash on Windows works)
set -e
cd "$(dirname "$0")/.."
while read -r sha file; do
  file=${file#\*}
  m=${file%.traineddata}
  pack=ocr-packs/ocr_$m
  dir=$pack/src/main/assets/tessdata
  mkdir -p $dir
  cat > $pack/build.gradle.kts <<KTS
plugins { alias(libs.plugins.android.asset.pack) }

assetPack {
    packName.set("ocr_$m")
    dynamicDelivery { deliveryType.set("on-demand") }
}
KTS
  [ -f $dir/$file ] || curl -fsSL -o $dir/$file https://github.com/tesseract-ocr/tessdata_fast/raw/4.1.0/$file
  echo "$sha  $dir/$file" | sha256sum -c --status || { echo "checksum mismatch: $file" >&2; rm -f $dir/$file; exit 1; }
done < tools/ocr-models.sha256
