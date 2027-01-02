#!/bin/sh
# Downloads the text recognition models for photos (Tesseract tessdata_fast, Apache 2.0), which Git does not keep.
# usage: sh tools/fetch-ocr.sh   (Git Bash on Windows works)
set -e
cd "$(dirname "$0")/.."
dir=app/src/main/assets/tessdata
mkdir -p $dir
for m in $(sed 's/.* \*\{0,1\}//; s/\.traineddata$//' tools/ocr-models.sha256); do
  [ -f $dir/$m.traineddata ] || curl -fsSL -o $dir/$m.traineddata https://github.com/tesseract-ocr/tessdata_fast/raw/4.1.0/$m.traineddata
done
(cd $dir && sha256sum -c ../../../../../tools/ocr-models.sha256) || { echo "checksum mismatch: delete $dir and run again" >&2; exit 1; }
