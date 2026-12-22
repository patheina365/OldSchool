#!/bin/bash
set -e
ROOT=$(cd "$(dirname "$0")" && pwd)
SDK=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}
if [ -z "$SDK" ]; then
  for d in "$HOME/Library/Android/sdk" "$HOME/Android/Sdk" "$HOME/Android/sdk"; do
    if [ -d "$d" ]; then SDK=$d; break; fi
  done
fi
if [ -z "$SDK" ] || [ ! -d "$SDK" ]; then
  echo "Android SDK not found; set ANDROID_HOME" >&2
  exit 1
fi
if [ -n "$BUILD_TOOLS" ]; then
  BT=$BUILD_TOOLS
elif [ -d "$SDK/build-tools/36.0.0" ]; then
  BT=$SDK/build-tools/36.0.0
else
  BT=$(ls -d "$SDK"/build-tools/* 2>/dev/null | sort | tail -1)
fi
AJ=$SDK/platforms/android-10/android.jar
OUT=$ROOT/build
KS=$ROOT/debug.ks

if [ ! -f "$AJ" ]; then
  echo "Missing $AJ; run: sdkmanager platforms\\;android-10" >&2
  exit 1
fi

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
