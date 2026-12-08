# Competitive Analysis — VIVI, Echo, Mochy

> Methodology: This analysis is based on **direct inspection of the actual
> source code** (Kotlin/Compose, Gradle modules, CI, licenses) of the three
> reference repositories, not on READMEs or marketing. Repository sizes,
> module graphs, key classes and file paths were verified by cloning each
> project at `depth 1` and reading the relevant files. See
> `docs/SOURCE_CODE_INTEGRATION.md` for exact file-to-file mappings.

## 1. Repositories at a glance

| Attribute | VIVI (`vivizzz007/vivi-music`) | Echo (`EchoMusicApp/Echo-Music`) | Mochy (`realidkroo/Mochy-Music`) |
|---|---|---|---|
| Language | Kotlin | Kotlin | Kotlin |
| UI | Jetpack Compose + Material 3 | Jetpack Compose + Material 3 | Jetpack Compose (+ Canvas/Web) |
| License | GPL-3.0 | GPL-3.0 | GPL-3.0 |
| Primary backend | YouTube Music (Innertube) | YouTube Music (Innertube) | Multi-provider (Apple/Spotify/Navidrome/JioSaavn) |
| Gradle modules | `:app`, `:innertube`, `:kizzy`, `:lastfm`, `:shazamkit`, `:artistvideo`, `:Motionartwork`, `:jiosaavn`, `:spotify`, `:lyricsProvider` | `:app`, `:innertube`, `:paxsenixlyrics`, `:kugou`, `:betterlyrics`, `:lrclib`, `:simpmusic`, `:youlyplus`, `:shazamkit`, `:artistvideo`, `:canvas`, `:echomusiccanvas`, `:applecanvas`, `:unison`, `:core`, `:lyrics`, `:playback`, `:usbaudio`, `:metadata`, `:dsp-core` | `:app`, `:providers:lastfm`, `:providers:shazamkit`, `:modules:api`, `:modules:pack`, `:modules:bridge`, `:modules:applemusic`, `:modules:spotify`, `:modules:navidrome`, `:modules:jiosaavn`, `:modules:monochrome` |
| Notable native | Motionartwork canvas (anim) | **USB audio** (`:usbaudio`), JamesDSP-like DSP | **JamesDSP / EEL2 C++** audio engine |
| Approx. Kotlin LOC | ~6.9M bytes | ~7.6M bytes | ~16M bytes |

All three are **GPL-3.0**, which makes a combined, copyleft-compatible
unified product legally straightforward (destination license = GPL-3.0).

## 2. User experience

| Area | VIVI | Echo | Mochy |
|---|---|---|---|
| Home / discovery | `HomeScreen`, `ExploreScreen`, `ChartsScreen`, `NewReleaseScreen`, `MoodAndGenresScreen`, `BrowseScreen` | Home + `StatsScreen`, `ListeningSummaryScreen` | `CatalogBackend`, provider-driven home |
| Navigation | `NavigationBuilder`, bottom nav | bottom nav + `NavigationBuilder` | bottom nav, provider-aware |
| Search | `search/` (suggestions, history) | `search/` + `SearchSuggestions` | provider `searchSuggestions`/`search` |
| Player | full-screen `ui/player`, mini player, `backdrop` | full-screen player + `usbaudio` panel | full-screen player |
| Animated artwork | **`Motionartwork`** module, canvas visualizer | `canvas` / `echomusiccanvas` / `applecanvas` | Canvas (web/Compose) |
| Social | `ListenTogether`, `CommentTogether`, `LoginScreen` | — | — |
| Year-in-music | `wrapped/`, `StatsScreen`, `ListeningSummary` | `StatsScreen` | — |

**Read**: VIVI leads on expressive/animated UX and social; Echo leads on
modular, maintainable UI; Mochy leads on provider-portability of UX.

## 3. Playback

| Capability | VIVI | Echo | Mochy |
|---|---|---|---|
| Engine | `MusicService` (207 KB) on Media3 `ExoPlayer` + `MediaLibrarySession` | `:playback` module, Media3 | Media3 + native DSP |
| Background playback | ✅ (`ExoDownloadService`, foreground `MediaSessionService`) | ✅ | ✅ |
| Android Auto | ✅ `MediaLibrarySessionCallback` | (partial) | — |
| Queue mgmt | `queues/`, `PlayerConnection` | `queues/` (`ListQueue`, `LocalAlbumRadio`, `RadioQueuePageFilter`) | provider queue |
| Shuffle / Repeat | ✅ | ✅ | ✅ |
| Sleep timer | `SleepTimer.kt` | `SleepTimer.kt` (fade-out) | — |
| Crossfade | partial | **`crossfade/`** (`EqualPowerCurve`, `StandbyCrossfadeScheduler`, `AdaptivePreArmManager`) | (native) |
| Gapless | `SilenceDetectorAudioProcessor` | `SilenceDetectorAudioProcessor`, `ChunkingDataSource` | — |
| Playback speed | ✅ | ✅ | ✅ |
| Audio focus | Media3 default + custom | `PlaybackCutoffGuard`, `PlaybackTaskRemoval` | — |
| Headphone disconnect | Media3 `AudioManager` broadcast | ✅ | — |
| USB / external DAC | — | **`:usbaudio`** (`AudioSinkSelector`, `RoutingAudioSink`) | — |
| Lyrics while playing | `lyrics/` | `lyrics/` + sync | provider |

**Read**: Echo has the **cleanest, most reusable playback architecture**
(`SleepTimer`, `EqualPowerCurve`, `SilenceDetector`, queue abstractions).
VIVI's `MusicService` is the most **battle-tested monolith** and is the
best reference for Android Auto + download integration. Mochy's native
DSP is the most **advanced signal path**.

## 4. Audio capabilities (Audio Lab)

| Capability | VIVI | Echo | Mochy |
|---|---|---|---|
| Equalizer | `eq/data`, `equalizer/` (incl. **`axion/AxionEq`**) | `:dsp-core` (parametric Biquad EQ) | **JamesDSP C++ engine** |
| Bass boost | (Media3) | (Media3) | ✅ native |
| Presets | `EQViewModel`, `EQState` | `SavedEQProfile`, `ParametricEQ` | ✅ |
| Custom EQ import | (limited) | **`ParametricEQParser`** (AutoEq/.txt format) | ✅ |
| Playback info | ✅ | ✅ | ✅ |
| Output info | partial | `:usbaudio` output routing | ✅ |

**Read**: Echo's `:dsp-core` is **pure-Kotlin, unit-tested, and directly
reusable** (BiquadFilter, ParametricEQ, parser). Mochy's JamesDSP is the
most powerful but is C++ and not trivially portable. Luna adopts Echo's
`dsp-core` as `core:dsp` and documents JamesDSP as a future native
extension.

## 5. Lyrics

| Capability | VIVI | Echo | Mochy |
|---|---|---|---|
| Synced (.lrc) | ✅ `lyricsProvider` | ✅ multi-provider | provider |
| Word-level / karaoke | ✅ | ✅ `BetterLyricsProvider` | — |
| Multiple providers | `lyricsProvider` | **`LyricsHelper` orchestrates lrclib, kugou, betterlyrics, paxsenix, youlyplus, simpmusic** | `shazamkit` (recognition) |
| Translation | ✅ DeepL | ✅ DeepL/Mistral/OpenRouter | — |
| Manual sync | — | (roadmap) | — |
| Full-screen mode | ✅ | ✅ | ✅ |

**Read**: Echo's `LyricsHelper` is the **best orchestration pattern**
(multi-provider racing, LRU cache, synced-priority selection). VIVI adds
translation. Luna reuses Echo's orchestration + adds VIVI-style
translation.

## 6. Music library, offline, intelligent features

- **Library (local + cloud)**: all three implement Songs/Albums/Artists/
  Playlists/Favorites/History via Room. VIVI & Echo store locally in a
  private DB; Mochy aggregates across providers.
- **Offline**: VIVI `ExoDownloadService` + `DownloadUtil` (ExoPlayer
  `DownloadManager` with `Cache`). Echo similar. Mochy offline per
  provider.
- **Intelligent**: VIVI `wrapped/`, `StatsScreen`, `ListenTogether`;
  Echo `StatsScreen`, `ListeningSummary`; Mochy personalized shelves via
  `ServiceIntegrationModule.personalizedShelves()`.
- **Recognition**: all three ship `shazamkit`.

## 7. Technical quality

| Dimension | VIVI | Echo | Mochy |
|---|---|---|---|
| Architecture | Monolithic `:app` + helper modules | **Clean multi-module** | **Provider-pack modular** |
| Test coverage | low | **has unit tests** (`dsp-core`, `lrclib`, `paxsenixlyrics`) | has `TrackMatcherTest`, `modules/api` tests |
| DI | Hilt | Hilt | Hilt |
| Build health | Renovate, crowdin | Renovate, lint | Renovate, `build.sh` |
| CI | `.github` workflows | `.github` workflows | fastlane + vercel |

**Overall read**: Echo wins on **architecture & testability**; VIVI wins
on **feature completeness & polish**; Mochy wins on **provider
abstraction & DSP depth**. Luna therefore borrows: VIVI's feature set &
Android-Auto reliability, Echo's module boundaries & DSP/Lyrics code,
Mochy's provider abstraction.

## 8. Licensing & compliance

- All three = **GPL-3.0** (verified via GitHub License API).
- Destination repo **must** be GPL-3.0 → done (`LICENSE`, `NOTICE`).
- No proprietary/non-free dependency blocks combination (AndroidX,
  Compose, Media3, Hilt, Room are Apache-2.0/MIT — compatible with
  GPL-3.0 as runtime libraries; we do not modify them).
- We **do not** bypass DRM, subscriptions, or auth; streaming uses only
  user-provided credentials / public endpoints at the user's risk.

See `docs/DEPENDENCY_DECISIONS.md` and `docs/SOURCE_CODE_INTEGRATION.md`.
