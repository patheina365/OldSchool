#!/bin/bash
# OldSchool build: no Gradle (AGP needs minSdk >= 24) -> aapt2 + javac + d8 + apksigner.
set -e
ROOT=$(cd "$(dirname "$0")" && pwd)
SDK=${ANDROID_HOME:-$HOME/Library/Android/sdk}
BT=${BUILD_TOOLS:-$SDK/build-tools/36.0.0}
AJ=$SDK/platforms/android-10/android.jar
OUT=$ROOT/build
KS=$ROOT/debug.ks

rm -rf "$OUT"
mkdir -p "$OUT/classes" "$OUT/gen" "$OUT/dex"

if [ -d "$ROOT/res" ] && [ -n "$(find "$ROOT/res" -type f | head -1)" ]; then
  $BT/aapt2 compile --dir "$ROOT/res" -o "$OUT/res.zip"
  $BT/aapt2 link -o "$OUT/base.apk" --manifest "$ROOT/AndroidManifest.xml" -I "$AJ" \
    --min-sdk-version 10 --target-sdk-version 10 --java "$OUT/gen" "$OUT/res.zip"
else
  $BT/aapt2 link -o "$OUT/base.apk" --manifest "$ROOT/AndroidManifest.xml" -I "$AJ" \
    --min-sdk-version 10 --target-sdk-version 10 --java "$OUT/gen"
fi

javac -source 8 -target 8 -bootclasspath "$AJ" -d "$OUT/classes" \
  $(find "$ROOT/src" "$OUT/gen" -name '*.java')

$BT/d8 --min-api 10 --lib "$AJ" --output "$OUT/dex" $(find "$OUT/classes" -name '*.class')
(cd "$OUT/dex" && zip -q "$OUT/base.apk" classes.dex)

$BT/zipalign -f 4 "$OUT/base.apk" "$OUT/aligned.apk"

if [ ! -f "$KS" ]; then
  keytool -genkeypair -keystore "$KS" -alias debug -storepass android -keypass android \
    -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=OldSchool Debug,O=OldSchool,C=US" 2>/dev/null
fi

$BT/apksigner sign --ks "$KS" --ks-pass pass:android --key-pass pass:android \
  --v1-signing-enabled true --v2-signing-enabled false --min-sdk-version 10 \
  --out "$ROOT/OldSchool.apk" "$OUT/aligned.apk"
echo "Built $ROOT/OldSchool.apk"
