#!/usr/bin/env bash
set -euo pipefail

root="$(cd "$(dirname "$0")/.." && pwd)"
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:?Set ANDROID_HOME to the Android SDK path}}"
ndk="$sdk/ndk/27.2.12479018"
cmake="$sdk/cmake/3.22.1/bin"
core="$root/app/src/main/jni/dosbox-libretro/libretro"

export PATH="$cmake:$PATH"
for abi in arm64-v8a armeabi-v7a; do
    make -C "$core" -f deps/munt.makefile munt \
        "DEPS_BIN_DIR=$core/deps_bin/$abi" \
        CMAKE="$cmake/cmake" CMAKE_GENERATOR=Ninja CMAKE_BUILD_TYPE=Release NUMPROC="${JOBS:-4}" \
        "EXTRA_CMAKE_FLAGS=-DCMAKE_TOOLCHAIN_FILE=\"$ndk/build/cmake/android.toolchain.cmake\" -DANDROID_ABI=$abi -DANDROID_PLATFORM=android-26 -DANDROID_STL=c++_static"
done
