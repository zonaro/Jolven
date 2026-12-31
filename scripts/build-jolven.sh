#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
bash cartridge-libretrodroid/compilar.sh
bash alpha-engine/build.sh
bash gradlew :lemuroid-app:assembleFreeDynamicDebug :lemuroid-app:testFreeDynamicDebugUnitTest
apks=(lemuroid-app/build/outputs/apk/freeDynamic/debug/*.apk)
[[ ${#apks[@]} == 1 && -f "${apks[0]}" ]] || { echo "Esperado um APK universal" >&2; exit 1; }
mkdir -p dist
cp "${apks[0]}" dist/Jolven-debug.apk
