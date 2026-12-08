# Changelog

All notable changes to Luna are documented here. The format is based on
[Keep a Changelog](https://keepachangelog.com/); the project adheres to
[Semantic Versioning](https://semver.org/).

## [Unreleased]

### Added
- Initial unified Luna project: multi-module Gradle (Kotlin + Jetpack Compose +
  Media3).
- `core:dsp` — parametric Biquad equalizer reused from Echo `dsp-core`, with
  AutoEq `.txt` import/export and unit tests.
- `core:lyrics` — `LrcParser` (plain + word-level enhanced), multi-provider
  `LyricsOrchestrator` (Echo `LyricsHelper` pattern), translation interface.
- `core:playback` — Media3 `MediaSessionService` engine architecture, sleep
  timer with fade, equal-power crossfade (`EqualPowerCurve`), silence detector
  (gapless), stream-URL cache.
- `core:database` — Room schema for library/history/favorites/playlists with
  exported migration schemas.
- `providers:api` — provider abstraction (catalog + library) adapted from
  Mochy `modules/api`.
- `core:ui` — dynamic Material 3 theming derived from album art.
- `app` — Compose shell: Home, Search, Library, full-screen + mini player,
  Settings, Audio Lab entry.
- Full research & integration documentation set under `docs/`.
- `LICENSE` (GPL-3.0), `NOTICE` (attribution), CI workflow.

### Known limitations
- Build not executed in the authoring sandbox (no Android SDK); validated by CI.
- Recognition (shazamkit), USB audio, and native JamesDSP are interface-only /
  deferred (see `docs/SOURCE_CODE_INTEGRATION.md`).
- No lossless/hi-res claims; actual stream bitrate is displayed.

[Unreleased]: https://github.com/akshanshkohli73-hash/Luna/commits/main
