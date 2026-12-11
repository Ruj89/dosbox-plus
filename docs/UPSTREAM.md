# Upstream dosbox-libretro

`scripts/fetch-libretro.sh` downloads commit
`a563bb5e9753f207d74e9d8c417d793b784fa4be` of `libretro/dosbox-libretro`,
checks its SHA-256 value, and expands it under `app/src/main/jni`. That directory
is intentionally untracked reproducible upstream source.
This revision is based on `dosbox-core`. The fetch script applies
`patches/dosbox-libretro-android.patch`, which retains the interpreter on
both ARM ABIs and records the pinned version without requiring Git in the
image. It also lets the core's emulation thread finish
after notifying the frontend of a DOS exit, so an immediate frontend stop
can join it without blocking on another frame.
`scripts/build-libretro-android-deps.sh` builds the bundled Munt library from
source for `arm64-v8a` and `armeabi-v7a` before Gradle invokes `ndk-build`.

The local `libretro_host.cpp` implements the Android frontend callbacks and is
compiled in the same NDK build. Release source bundles must contain both this
repository and the pinned core source, as required by GPL-2.0-or-later.

## Session lifecycle

The core runs DOSBox on a separate thread and joins it during shutdown.
The JNI host loads `libretro.so` with `dlopen` on the frontend worker thread
for each session and closes it after `retro_unload_game`/`retro_deinit`. This
resets the core's session globals and the frontend thread ID captured when
the library loads. `APP_MODULES` packages both libraries in each APK; the JNI
host has no link-time dependency on `retro`.

The host explicitly selects `RETRO_DEVICE_KEYBOARD` on port 0 after loading.
This registers the keyboard callback for touchscreen input. The host selects
the core's fixed 60 Hz timing and disables automatic gamepad mapping and
CPU speed by release year. The app still launches staged game folders via
generated `.conf` files; ZIP and Android URI support in the core do not
change the app's import workflow.

`scripts/test-core-session.sh` exercises the real pinned core on Linux using
an original, tiny DOS program that animates using BIOS ticks and exits on Esc.
It checks successive launches, changing video, keyboard input, explicit
frontend shutdown, DOS-requested shutdown and a frontend stop just after
the exit key. This is a host-side regression test; device/ABI-specific
behavior still needs Android execution.
