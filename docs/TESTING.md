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

- Earlier Actions runs failed before Gradle. The job logs are not retrievable
  in this environment (the GitHub Actions log download endpoint returned EOF).
- Investigation of `android-actions/setup-android@v3` identified its default
  package list as `tools platform-tools`. The legacy `tools` SDK package has
  been retired and causes current SDK managers to exit with an error. The
  workflow now overrides this with `packages: platform-tools`; platform 35 and
  build-tools 35.0.0 are installed explicitly afterward.
- The workflow performs `java -version`, `./gradlew --version`, `./gradlew
  test`, and `./gradlew assembleDebug`, then validates the APK archive and
  application ID before artifact upload. This correction still requires a
  completed Actions run to verify an APK and downloadable artifact.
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
