#!/usr/bin/env bash
set -euo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
src="$(mktemp -d)"
trap 'rm -rf "$src"' EXIT
git -C "$src" init -q
git -C "$src" fetch -q --depth=1 https://github.com/libretro/tgbdual-libretro.git 0392c9c469e653205e471114c7949c07c83bfce9
git -C "$src" checkout -q FETCH_HEAD
python3 "$here/link.py" "$src/libretro/libretro.cpp"
cd "$src"
if [[ "${GITHUB_ACTIONS:-}" == true ]]; then
    g++ -std=c++17 -D__LIBRETRO__ -DFRONTEND_SUPPORTS_RGB565 -I. -Igb_core -Ilibretro \
        gb_core/*.cpp libretro/*.cpp "$here/link-test.cpp" -o probe
    ./probe
    net="$here/../cartridge-libretrodroid/src"
    g++ -std=c++17 -pthread -D__LIBRETRO__ -DFRONTEND_SUPPORTS_RGB565 -I. -Igb_core -Ilibretro -I"$net" \
        gb_core/*.cpp libretro/*.cpp "$net/netplay.cpp" "$here/link-lan.cpp" -o lan
    timeout 25 ./lan
    g++ -std=c++17 -pthread -I"$net" "$net/netplay.cpp" "$net/../test/netplay_test.cpp" -o network
    timeout 60 ./network
fi
sed -i 's|LOCAL_PATH := $(call my-dir)|LOCAL_PATH := $(abspath $(call my-dir))|' jni/Android.mk
sed -i '/include $(BUILD_SHARED_LIBRARY)/i LOCAL_LDFLAGS += -Wl,-z,max-page-size=16384' jni/Android.mk
"$1/ndk-build" -j2 APP_ABI="arm64-v8a x86_64" APP_PLATFORM=android-24 APP_SUPPORT_FLEXIBLE_PAGE_SIZES=true
for abi in arm64-v8a x86_64; do
    install -Dm755 "libs/$abi/libretro.so" "$2/$abi/libtgbdual_libretro_android.so"
done
