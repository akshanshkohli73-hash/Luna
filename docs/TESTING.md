# Testing & verification

## Build requirements

The project uses Android Gradle Plugin 8.5.2, Kotlin 2.0.21, Gradle 8.9,
JDK 17, and compile/target SDK 35. The GitHub Actions workflow installs JDK 17,
Android SDK platform 35 and build-tools 35.0.0, accepts SDK licenses, executes
unit tests and assembles `:app:assembleDebug`. A successful run uploads
`app/build/outputs/apk/debug/app-debug.apk` as the `Luna-debug-apk` artifact.

Run locally with a configured Android SDK and JDK 17:

```sh
./gradlew testDebugUnitTest --no-daemon
./gradlew :app:assembleDebug --no-daemon
```

## Verification status (2026-12-08)

- The remote development branch's first CI run reached the Android SDK setup
  step but failed there; the subsequent test, APK assembly and artifact steps
  did not run. No workflow artifact/APK was produced by that run.
- A second CI workflow attempt likewise failed before build execution. The
  workflow has since been simplified to use the committed Gradle 8.9 wrapper,
  the Ubuntu runner's preinstalled Android SDK (verified before use), a strict
  APK existence check and artifact upload. This revision still requires a completed Actions run to verify it.
- The current Agent Mode environment has no Java runtime or Android SDK, so a
  local Gradle build, unit-test run, APK generation and device test cannot be
  performed here. Do not treat source presence or workflow configuration as a
  successful compilation.
- Unit tests exist for DSP filter/EQ parser and LRC parsing. They have not been
  run in this environment.
- No instrumentation tests or actual Android-device validation have been
  performed. Playback, permissions, navigation, persistence and notification
  behavior remain unverified on-device.

## Functional validation checklist

- [ ] Launch and bottom navigation
- [ ] Home and search, including provider/network failures
- [ ] Local audio permission and library scanning
- [ ] Playback, pause/resume, seek, next/previous and queue operations
- [ ] Mini player, background playback, notification and lock-screen controls
- [ ] Room persistence for favorites, playlists and listening history
- [ ] Lyrics retrieval and synchronization
- [ ] Audio Lab/equalizer behavior
- [ ] Settings persistence
- [ ] Offline/network failure behavior and service recovery

## Known limitations

Recognition, USB audio and native JamesDSP behavior are deferred as noted in
`SOURCE_CODE_INTEGRATION.md`. No claims of device-level functionality are made
until these checks are run on a device or emulator.
