#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
core="$(realpath "${1:-$root/app/src/main/jni/dosbox-libretro}")"
work="$(mktemp -d "${TMPDIR:-/tmp}/dosbox-session-test.XXXXXX")"
trap 'rm -rf "$work"' EXIT

# Disable GNU-unique symbols on the Linux test build so dlclose can unload it,
# matching Android's Clang/Bionic build. Use the bundled headless SDL shims.
make -C "$core/libretro" -j"${JOBS:-4}" NUMPROC="${JOBS:-4}" \
    GIT_VERSION=a563bb5 WITH_DYNAREC= WITH_FAKE_SDL=1 WITH_ALSA_MIDI=0 \
    WITH_BASSMIDI=0 WITH_FLUIDSYNTH=0 WITH_VOODOO=0 BUNDLED_AUDIO_CODECS=0 \
    CXX="${CXX:-g++} -fno-gnu-unique"
"${CXX:-g++}" -std=c++17 -pthread -I"$root/app/src/main/cpp" -I"$core/libretro/deps/common/include" \
    "$root/app/src/test/cpp/core_session_test.cpp" -ldl -o "$work/core-session-test"
as --32 "$root/app/src/test/cpp/live_video.S" -o "$work/live.o"
objcopy -O binary -j .text "$work/live.o" "$work/LIVE.COM"
mkdir "$work/soundfonts"
cat > "$work/test.conf" <<EOF
[cpu]
core=normal
cycles=10000
[autoexec]
mount c "$work"
c:
LIVE.COM
exit
EOF
timeout 30s "$work/core-session-test" "$core/libretro/dosbox_libretro.so" "$work/test.conf" "$work"
