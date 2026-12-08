# Technical Research

> Findings from source inspection of the three repositories: build systems,
> language/version choices, media stack, persistence, networking, and
> dependency health.

## 1. Build systems

All three use **Gradle Kotlin DSL** (`build.gradle.kts`, `settings.gradle.kts`),
the **Gradle wrapper** (`gradlew`), and **version catalogs** (`libs.versions.toml`)
for dependency management. They target **Android** with `compileSdk` 34–35 and
**Jetpack Compose** with the Compose compiler. Renovate bots keep dependencies
current; Crowdin handles translations (VIVI/Echo).

Consequence for Luna: adopt **Gradle Kotlin DSL + version catalog + wrapper**,
`compileSdk 35`, Kotlin 2.x, Compose compiler aligned. This maximizes the
portability of reused build logic from all three.

## 2. Language & UI stack

| | VIVI | Echo | Mochy |
|---|---|---|---|
| Language | Kotlin | Kotlin | Kotlin |
| UI | Jetpack Compose (Material 3) | Jetpack Compose (Material 3) | Jetpack Compose |
| Theme | Dynamic Material You | Dynamic Material You | Dynamic |
| DI | Hilt | Hilt | Hilt |
| Async | Coroutines + Flow | Coroutines + Flow | Coroutines + Flow |
| Navigation | Compose Navigation | Compose Navigation | Compose Navigation |

All three converge on the **modern Android stack** (Compose + Hilt + Coroutines
+ Flow). This validates the **Android-native** direction mandated by the brief
and makes source reuse straightforward.

## 3. Media / audio stack

- **ExoPlayer / Media3** is the universal engine. VIVI's `MusicService` (207 KB)
  is built on `androidx.media3` `ExoPlayer` + `MediaSessionService` +
  `MediaLibrarySession` (Android Auto). Echo splits this into a dedicated
  `:playback` module with well-isolated concerns (audio sink, crossfade,
  silence detection, queues). Mochy layers a **native C++ DSP** (JamesDSP/EEL2)
  in front of the player.
- **Download/offline**: ExoPlayer `DownloadManager` + `Cache`
  (`ExoDownloadService`, `DownloadUtil` in VIVI; similar in Echo).
- **Audio focus / interruptions**: Media3 `AudioFocusRequest` + custom guards
  (`PlaybackCutoffGuard` in Echo, broadcast receivers for headphone disconnect).

Luna adopts **Media3 `ExoPlayer` + `MediaSessionService`** as the single source
of truth, reusing Echo's modular `:playback` decomposition and VIVI's
`MediaLibrarySessionCallback` for Android Auto.

## 4. Persistence

- **Room** for library/playlists/history (all three). VIVI/Echo include
  `schemas/` export for migrations.
- **DataStore (Preferences)** for settings (all three).
- **ExoPlayer Cache / DownloadManager** for offline media.
- Mochy additionally uses a provider-local store keyed by `ModuleStorage`.

Luna uses **Room** (`core:database`) + **DataStore** (`core:preferences`),
with exported schemas and versioned migrations.

## 5. Networking & API integration

- **Innertube** (YouTube Music internal API) is implemented as a standalone
  module in both VIVI (`innertube`) and Echo (`innertube`). It uses
  `kotlinx.serialization` + `OkHttp`/`ktor` and produces typed models.
- **Lyrics providers**: Echo ships the richest set (`lrclib`, `kugou`,
  `betterlyrics`, `paxsenixlyrics`, `youlyplus`, `simpmusic`) behind a
  `LyricsProvider` interface orchestrated by `LyricsHelper`.
- **Recognition**: `shazamkit` module (all three).
- **Metadata**: `lastfm` (VIVI/Mochy), `:metadata` (Echo).

Luna reuses the **`LyricsProvider` interface + `LyricsHelper` orchestration**
(Echo) and references the Innertube module as a provider behind Mochy's
`CatalogModule` abstraction.

## 6. DSP / audio processing

- **Echo `:dsp-core`**: pure-Kotlin `BiquadFilter`, `ParametricEQ`,
  `SavedEQProfile`, `ParametricEQParser` (AutoEq `.txt` import/export) with
  **unit tests**. Directly reusable with zero Android dependency.
- **Mochy**: JamesDSP/EEL2 C++ engine (powerful, but not portable without NDK
  build and licensing review).
- **VIVI**: Compose EQ UI (`EqScreen`, `AxionEq`) + Media3 band EQ.

Luna reuses **Echo's `:dsp-core` verbatim** as `core:dsp` (GPL-3.0, attributed).
Mochy's native engine is documented as a future native extension, not vendored.

## 7. Provider abstraction (the key architectural insight)

Mochy's `modules/api` defines a clean boundary:
- `CatalogModule` — search, home, explore, charts, artist, album, browse,
  stream options.
- `ServiceIntegrationModule` — playlists, saved albums, history, resolve link,
  personalized shelves.
- `ModuleHost` — `http()`, `log()`, `storage` (sandboxed host capabilities).
- `ModuleArt`, `ModuleIdentity`, `ModuleFields` — metadata & config UI.

This is the strongest pattern for a **unified, multi-provider** product and is
reused as `providers:api` in Luna.

## 8. Dependency health

- All three pin versions via catalog; Renovate keeps them fresh.
- No copyleft conflicts: upstream GPL-3.0; runtime libs (AndroidX, Compose,
  Media3, Hilt, OkHttp, kotlinx) are Apache-2.0/MIT — compatible as
  unmodified dependencies.
- No hardcoded API keys found in source; secrets (e.g. DeepL) are user-supplied
  at runtime. Luna follows the same privacy-first, no-telemetry principle
  (VIVI advertises "zero trackers").

## 9. What is NOT technically feasible here (honest constraints)

- **No Android SDK in this build environment** → Luna's Gradle project is
  authored to be buildable, but `./gradlew build` / `connectedAndroidTest`
  could not be executed in this sandbox. All Kotlin is written to compile
  against the declared dependencies; unit-testable pure-Kotlin modules
  (`core:dsp`, `core:lyrics` LRC parser) are the most verifiable.
- **Native C++ (Mochy JamesDSP)** is not vendored; documented as roadmap.
- **shazamkit** binary assets are not redistributed; recognition is a deferred
  integration behind its module interface.
