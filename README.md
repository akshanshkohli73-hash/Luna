# Auralis

**Quietly yours.** Auralis is an independently designed, local-first Android music player. Its first playable increment browses device audio, searches the local library and plays a selected queue through an Android media session. It does not include a streaming catalog, account system, remote downloader, telemetry or bundled music.

> Early development: this is a small working foundation, not a claim that the full roadmap is complete. Lyrics, durable library/queue persistence, playlists, equalizer, downloads, Android Auto and remote discovery are not implemented yet.

## Product decisions

Auralis was researched against [Vivi Music](https://github.com/vivizzz007/vivi-music), [Echo Music](https://github.com/EchoMusicApp/Echo-Music) and [Mochy Music](https://github.com/realidkroo/Mochy-Music). The comparative research, feature matrix, product decisions, architecture, design system and roadmap live in [`docs/`](docs/). Their repositories are GPL-3.0. Auralis is a clean-room implementation: no reference source, artwork, branding or bundled binaries are copied.

## Current capability

- Reads user-accessible audio from Android MediaStore after an explicit permission prompt.
- Searches local track, artist and album metadata on-device.
- Starts a local track queue and exposes pause, resume, seek, previous/next through a Media3-backed MediaSessionService.
- Shows current-track controls while browsing and a full-screen Now Playing view.
- Supports Media3 shuffle, repeat-off/all/one cycling and five playback speeds in Now Playing.
- Saves liked local track IDs on-device and lets the listener filter the library to liked tracks.
- Honors system light/dark mode with an original ink, warm-paper and coral-accent visual system.
- Has no account/network dependency for the implemented flow.

The UI currently uses a truthful generated music-note glyph when track artwork is unavailable; it does not claim to have downloaded album artwork.

## Build

Requirements: JDK 17, Android SDK platform 36 and Android Build Tools from a compatible Android Studio installation. Ensure `ANDROID_HOME` (or `ANDROID_SDK_ROOT`) is configured and SDK licenses accepted. The Gradle 8.14.3 wrapper is included.

```bash
./gradlew --version
./gradlew lintDebug testDebugUnitTest assembleDebug
```

The wrapper scripts and JAR come from the official Gradle 8.14.3 source distribution; the JAR's GitHub API blob hash was checked against the downloaded bytes. The sandbox checkout did not include a JDK or Android SDK, so the Android build and unit tests could not be run here. CI provisions the toolchain.

## Permissions and privacy

Audio permission is requested only when you choose to grant local-library access. Auralis queries MediaStore metadata and plays content URIs through the Android media stack. It does not copy or upload audio in this build. Denial leaves the rest of the app available. No analytics or background network calls are implemented.

## Project map

```text
app/src/main/java/com/auralis/music/
  MainActivity.kt
  library/       MediaStore repository and local search policy
  playback/      MediaSessionService player owner
  ui/            Compose app shell, library/search screens and player controls
  ui/theme/      Auralis semantic palette and layout tokens
app/src/test/    local search policy tests
docs/            competitive analysis, feature matrix, research, architecture and roadmap
.github/workflows/ CI
```

## License

First-party source code is licensed under Apache-2.0; see [`LICENSE`](LICENSE). Third-party software and content retain their respective licenses. The reference projects are not dependencies. Before distributing a release, verify each resolved dependency's license, create a dependency inventory/third-party notices, and complete the provider/content rights review described in [`docs/TECHNICAL_RESEARCH.md`](docs/TECHNICAL_RESEARCH.md).

## Roadmap and contributions

See [`docs/IMPLEMENTATION_ROADMAP.md`](docs/IMPLEMENTATION_ROADMAP.md) and [`CONTRIBUTING.md`](CONTRIBUTING.md). Bug reports must not include personal music files, account tokens or private device paths.
