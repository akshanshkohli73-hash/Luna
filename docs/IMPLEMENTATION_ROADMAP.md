# Implementation Roadmap

Milestones follow the mission's 14-phase plan. The repo is kept buildable at
every milestone.

## M1 — Source-code research ✅
Cloned all three repos (`depth 1`), inspected modules, licenses (all GPL-3.0),
and key files. → `docs/COMPETITIVE_ANALYSIS.md`, `FEATURE_MATRIX.md`,
`TECHNICAL_RESEARCH.md`.

## M2 — Comparative feature matrix ✅
`docs/FEATURE_MATRIX.md` (honest Implemented / Planned / Unavailable).

## M3 — Product specification & identity ✅
`docs/PRODUCT_SPECIFICATION.md`, `docs/ARCHITECTURE.md`, original "Luna"
branding, color/type system in `core:ui`.

## M4 — Architecture & dependency decisions ✅
`docs/TECH_STACK.md`, `DEPENDENCY_DECISIONS.md`, `INTEGRATION_STRATEGY.md`,
`SOURCE_CODE_INTEGRATION.md`.

## M5 — Project init & design system 🟡 (this delivery)
Gradle multi-module skeleton, version catalog, `core:ui` theme, `core:model`,
`providers:api`. Repo docs/license/CI.

## M6 — Playback engine 🟡
`core:playback`: `LunaMusicService`, `PlaybackEngine`, `SleepTimer` (fade),
`EqualPowerCurve` crossfade, `SilenceDetector`, `StreamUrlCache`,
`PlayerConnection`. Android Auto callback (VIVI pattern).

## M7 — Core navigation, home, search
`app` shell, `feature:home`, `feature:search`, repository + Room wiring.

## M8 — Full-screen & mini player
`feature:player`: full-screen sheet, mini-player, queue sheet, speed, repeat.

## M9 — Lyrics & Audio Lab
`core:lyrics` (`LyricsOrchestrator`, `LrcParser`, `Translator`); `core:dsp`
equalizer UI; bass/treble; playback/output info.

## M10 — Library & playlists
`feature:library`, Room CRUD, favorites, history, playlist reorder, import/export.

## M11 — Offline ecosystem
ExoPlayer `DownloadManager` + `Cache`, progress UI, storage management.

## M12 — Advanced integrations
Recognition (shazamkit) behind `Recognizer`; provider packs (Spotify/Navidrome)
behind `providers:api`; USB audio (deferred).

## M13 — Testing & optimization
Unit tests for `core:dsp`, `core:lyrics`; instrumented tests for playback;
memory/battery review; fix over hide.

## M14 — Release prep
`CHANGELOG`, signed build, F-Droid/IZZY metadata, final docs pass.

Legend: ✅ done · 🟡 in-progress/partial in this delivery · ⬜ pending.

### Delivered in this session
- All required `/docs` research & integration documents.
- GPL-3.0 `LICENSE`, `NOTICE`, `README`, `CONTRIBUTING`, `CHANGELOG`, CI.
- Buildable Gradle multi-module skeleton + version catalog.
- **Fully implemented, attributed modules**: `core:dsp` (Echo reuse + tests),
  `core:lyrics` (`LrcParser` + tests), `core:model`, `providers:api`,
  `core:common`, `core:playback` components, `core:database` schema, `core:ui`
  theme, `app` Compose shell (home/player/library/search/settings).
