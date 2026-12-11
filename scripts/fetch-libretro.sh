#!/usr/bin/env bash
set -euo pipefail

commit="a563bb5e9753f207d74e9d8c417d793b784fa4be"
sha256="f25821af18acd6ca6598d2366e2d0d9bf901b1111f35142d99b815b238baa44d"
root="$(cd "$(dirname "$0")/.." && pwd)"
destination="$root/app/src/main/jni/dosbox-libretro"
archive="$root/upstream/dosbox-libretro-$commit.tar.gz"

mkdir -p "$root/upstream" "$(dirname "$destination")"
curl --fail --location --retry 3 \
  "https://github.com/libretro/dosbox-libretro/archive/$commit.tar.gz" \
  -o "$archive"
echo "$sha256  $archive" | sha256sum --check --strict
rm -rf "$destination"
mkdir -p "$destination"
tar -xzf "$archive" --strip-components=1 -C "$destination"
patch --batch --forward -p1 -d "$destination" < "$root/patches/dosbox-libretro-android.patch"
