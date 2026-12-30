#!/usr/bin/env bash
# BetterCallShiv/LibretroDroid GPLv3. Relocate JNI and JVM names so Cartridge remains the default.
set -euo pipefail
dir="$(mktemp -d)"
trap 'rm -rf "$dir"' EXIT
cd "$dir"
git init -q
git fetch -q --depth=1 https://github.com/BetterCallShiv/LibretroDroid.git 92e599d153a6953c1ef093295097f49970c24b13
git checkout -q FETCH_HEAD
git submodule update --init --recursive --depth 1
cd libretrodroid
git ls-files -z '*.java' '*.kt' '*.cpp' '*.h' '*.xml' '*.pro' 'build.gradle' | xargs -0 sed -i \
  -e 's/com\.swordfish\.libretrodroid/com.zonaro.alphaengine/g' \
  -e 's|com/swordfish/libretrodroid|com/zonaro/alphaengine|g' \
  -e 's/com_swordfish_libretrodroid/com_zonaro_alphaengine/g' \
  -e 's/loadLibrary("libretrodroid")/loadLibrary("alphaengine")/g'
echo 'set_target_properties(libretrodroid PROPERTIES OUTPUT_NAME alphaengine)' >> src/main/cpp/CMakeLists.txt
sed -i "/defaultConfig {/a\        ndk { abiFilters 'arm64-v8a', 'x86_64' }" build.gradle
cd ..
bash gradlew --no-daemon --max-workers=2 :libretrodroid:publishReleasePublicationToMavenLocal -PpubGroup=com.zonaro -PpubArtifact=alphaengine -PpubVersion=1.0
