# Luna

<p align="center">
  <img src="docs/assets/luna_banner.svg" alt="Luna banner" width="720"/>
</p>

<p align="center">
  <b>Your music, your way — one calm, powerful player.</b><br/>
  A unified, privacy-first Android music app built by researching and integrating
  the strongest capabilities of <a href="https://github.com/vivizzz007/vivi-music">VIVI</a>,
  <a href="https://github.com/EchoMusicApp/Echo-Music">Echo</a>, and
  <a href="https://github.com/realidkroo/Mochy-Music">Mochy</a>.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/license-GPL--3.0-blue.svg"/>
  <img src="https://img.shields.io/badge/Kotlin-2.x-purple.svg"/>
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4.svg"/>
  <img src="https://img.shields.io/badge/Media3%20ExoPlayer-audio-green.svg"/>
</p>

---

## Why Luna?

Luna is **not** a clone of any single app. It takes the best, source-verified
pieces from three open-source music clients and unifies them:

| Strength | Borrowed from | How |
|---|---|---|
| Reliable, feature-rich player + Android Auto | **VIVI** | Media3 `MediaSessionService` engine, queue, downloads |
| Clean, testable module architecture + DSP & lyrics code | **Echo** | `core:dsp` (parametric EQ), `LyricsOrchestrator`, crossfade |
| Provider-agnostic abstraction | **Mochy** | `providers:api` (catalog + library provider interfaces) |

Every reused file is attributed in [`NOTICE`](NOTICE) and traced in
[`docs/SOURCE_CODE_INTEGRATION.md`](docs/SOURCE_CODE_INTEGRATION.md).

## Features

- **Playback engine** — one Media3 `ExoPlayer` source of truth; background
  playback; notification & lock-screen controls; audio focus; headphone
  disconnect; sleep timer (fade); playback speed; shuffle/repeat; gapless
  (silence detector); crossfade (equal-power).
- **Home & discovery** — personalized home, recently played, recommendations,
  charts, new releases, mood & genres, search suggestions + history.
- **Lyrics** — multi-provider synced lyrics, word-level karaoke, translation,
  full-screen mode.
- **Audio Lab** — parametric equalizer (reused Echo `dsp-core`), custom
  AutoEq import/export, presets, bass/treble, playback & output info.
- **Library** — songs/albums/artists/playlists/favorites/history (Room,
  offline-first).
- **Offline** — ExoPlayer `DownloadManager` + `Cache`, progress, storage mgmt.
- **Personalization** — listening stats, dynamic theming from album art.

> Luna shows the **actual** stream bitrate and never advertises unsupported
> lossless/hi-res playback. It does not bypass DRM, subscriptions, or auth.

## Architecture

Multi-module Gradle (Kotlin + Jetpack Compose + Media3). See
[`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

```
app ─ feature:* (home/search/player/library)
   └─ core:* (model, common, database, preferences, playback, dsp, lyrics, ui)
        └─ providers:* (api, innertube, lrclib)
```

## Build

Requirements: **Android SDK 35**, **JDK 17**, **Gradle 8.9+** (wrapper included).

```bash
git clone https://github.com/akshanshkohli73-hash/Luna.git
cd Luna
./gradlew assembleDebug
```

Run unit tests (pure-Kotlin, no device needed):

```bash
./gradlew :core:dsp:testDebugUnitTest
./gradlew :core:lyrics:testDebugUnitTest
```

> ⚠️ **Note on this repository's build verification:** the environment used to
> author Luna had no Android SDK, so Gradle builds were not executed here.
> The code is written to compile against the declared dependencies and is
> validated by CI (GitHub Actions) on a standard Android runner. See
> [`docs/TESTING.md`](docs/TESTING.md).

## Documentation

| Document | Purpose |
|---|---|
| [`docs/COMPETITIVE_ANALYSIS.md`](docs/COMPETITIVE_ANALYSIS.md) | Repo-by-repo comparison |
| [`docs/FEATURE_MATRIX.md`](docs/FEATURE_MATRIX.md) | Implemented / planned / unavailable |
| [`docs/TECHNICAL_RESEARCH.md`](docs/TECHNICAL_RESEARCH.md) | Build/stack/media research |
| [`docs/SOURCE_CODE_INTEGRATION.md`](docs/SOURCE_CODE_INTEGRATION.md) | File-to-file traceability |
| [`docs/PRODUCT_SPECIFICATION.md`](docs/PRODUCT_SPECIFICATION.md) | Unified product spec |
| [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) | Module & layering design |
| [`docs/TECH_STACK.md`](docs/TECH_STACK.md) | Technology choices |
| [`docs/DEPENDENCY_DECISIONS.md`](docs/DEPENDENCY_DECISIONS.md) | Licensing & deps |
| [`docs/INTEGRATION_STRATEGY.md`](docs/INTEGRATION_STRATEGY.md) | Reuse/adapt decisions |
| [`docs/IMPLEMENTATION_ROADMAP.md`](docs/IMPLEMENTATION_ROADMAP.md) | Milestones |
| [`docs/TESTING.md`](docs/TESTING.md) | Verification & limits |

## License

**GNU General Public License v3.0.** All three upstream projects are GPL-3.0,
so Luna is distributed under the same license. See [`LICENSE`](LICENSE) and
[`NOTICE`](NOTICE) for attribution.

This software is not affiliated with, nor endorsed by, YouTube, YouTube Music,
Spotify, Apple Music, JioSaavn, Navidrome, or any other music service.
