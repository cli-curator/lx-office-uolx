#!/usr/bin/env bash
# LX Office 构建脚本 / LX Office build script
# 前置条件 / Prerequisites: JDK, Android SDK build-tools, apktool; set ANDROID_HOME.
# 签名可选 / Signing is optional: set KEYSTORE, KEY_ALIAS, KEYSTORE_PASSWORD, KEY_PASSWORD.
# 未设置签名时只生成未签名 APK / Without signing variables, only an unsigned APK is produced.
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_HOME:?请设置 ANDROID_HOME / Please set ANDROID_HOME}"
APKTOOL="${APKTOOL:-apktool}"
BUILD_TOOLS="$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -1)"
mkdir -p build/classes build/dex
find src -name '*.java' > build/sources.txt
javac -encoding UTF-8 -source 8 -target 8 -cp "$ANDROID_HOME/platforms/android-33/android.jar" -d build/classes @build/sources.txt
"$BUILD_TOOLS/d8" --lib "$ANDROID_HOME/platforms/android-33/android.jar" --output build/dex $(find build/classes -name '*.class')
cp build/dex/classes.dex decoded/classes2.dex
"$APKTOOL" b decoded -f -o build/unsigned.apk
"$BUILD_TOOLS/zipalign" -f 4 build/unsigned.apk build/aligned.apk
if [[ -n "${KEYSTORE:-}" ]]; then
  : "${KEY_ALIAS:?请设置 KEY_ALIAS / Please set KEY_ALIAS}"
  : "${KEYSTORE_PASSWORD:?请设置 KEYSTORE_PASSWORD / Please set KEYSTORE_PASSWORD}"
  : "${KEY_PASSWORD:?请设置 KEY_PASSWORD / Please set KEY_PASSWORD}"
  "$BUILD_TOOLS/apksigner" sign --ks "$KEYSTORE" --ks-key-alias "$KEY_ALIAS"     --ks-pass "pass:$KEYSTORE_PASSWORD" --key-pass "pass:$KEY_PASSWORD"     --out LX-Office.apk build/aligned.apk
  "$BUILD_TOOLS/apksigner" verify --verbose LX-Office.apk
else
  cp build/aligned.apk LX-Office-unsigned.apk
  echo "已生成未签名包 / Unsigned APK created: LX-Office-unsigned.apk"
fi
