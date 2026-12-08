# Architecture

## 1. Guiding principles

1. **Single source of truth for playback**: one `ExoPlayer` instance inside a
   long-lived `MediaSessionService`. Compose reads it through a `StateFlow`
   connection (reuse of VIVI's `PlayerConnection` pattern).
2. **Module boundaries** follow Echo's decomposition: `playback`, `dsp`,
   `lyrics` are independent, testable modules with no UI dependency.
3. **Provider abstraction** follows Mochy's `CatalogModule`/`ServiceIntegration`
   split so any backend (Innertube, Spotify, Navidrome, …) plugs in behind a
   stable interface.
4. **Offline-first**: library, history, favorites, and downloaded media live
   on-device; network is an enhancement, not a prerequisite for local playback.
5. **Unidirectional data flow**: UI (Compose) → ViewModel (Hilt) → UseCase →
   Repository → (local Room / remote Provider).

## 2. Module graph

```
app (compose UI, navigation, DI wiring)
 ├── feature:home, feature:search, feature:player, feature:library
 └── depends on ──► core:*
core:model        (shared domain models: Song, Album, Artist, Playlist…)
core:common       (coroutines, extensions, result types, constants)
core:database     (Room: library, history, favorites, playlists; migrations)
core:preferences  (DataStore: settings, EQ profile, provider order)
core:playback     (LunaMusicService, PlaybackEngine, SleepTimer, crossfade,
                   SilenceDetector, StreamUrlCache, EqualPowerCurve)
core:dsp          (REUSED Echo dsp-core: BiquadFilter, ParametricEQ, parser)
core:lyrics       (LyricsOrchestrator, LrcParser, Translator)
core:ui           (theme, DynamicTheme, reusable Compose components)
providers:api     (REUSED Mochy abstraction: CatalogProvider, LibraryProvider,
                   ProviderHost)
providers:innertube (YouTube Music catalog/library implementation)
providers:lrclib  (synced-lyrics provider)
```

## 3. Layering (clean-ish)

```
Presentation (Compose + ViewModel)
        │
Domain (use-cases, models in core:model)
        │
Data (repositories: Room + Provider)
        │
Framework (Media3, Room, DataStore, Hilt)
```

- **Repositories** expose `Flow<T>`; ViewModels expose `StateFlow`/`UiState`.
- **Playback** is intentionally *not* in the ViewModel layer — it lives in a
  service and is observed via `PlaybackEngine` (a stable API surface) so screen
  rotation, backgrounding, and Android Auto all share one player.

## 4. Playback engine design

```
LunaMusicService (MediaSessionService)
   └─ ExoPlayer (single instance, source of truth)
        ├─ AudioProcessors: SilenceDetector (gapless)
        ├─ Equalizer: Media3 Equalizer + core:dsp ParametricEQ (post-EQ)
        └─ MediaSession (notification + lock-screen + Android Auto)

PlaybackEngine (domain API)
   ├─ play/pause/seek/next/previous
   ├─ shuffle/repeat/speed
   ├─ queue (ListQueue model)
   ├─ sleepTimer (fade)
   └─ crossfade (EqualPowerCurve, two-player arm)

PlayerConnection (StateFlow bridge to Compose)
```

## 5. Lyrics pipeline

```
LyricsOrchestrator.getLyrics(media)
  → race enabled LyricsProvider(s) [lrclib, kugou, local]
  → dedup in-flight (ConcurrentHashMap)
  → cache (LruCache)
  → prefer synced (.lrc) via LyricsUtils.hasSyncedLyrics
  → optional Translator (DeepL, user key)
  → parse with LrcParser → List<LyricLine> (word-level aware)
  → Player observes playback position → active line index
```

## 6. Provider integration

`CatalogProvider` (search/home/artist/album/stream) and `LibraryProvider`
(playlists/history/favorites) are fulfilled per backend. `providers:innertube`
implements both for YouTube Music. New backends implement the same interfaces
(no changes to UI or playback).

## 7. Persistence & migrations

- `core:database` exports schemas (`room.schemaLocation`) for safe migrations.
- Versioned `Migration` objects; never silently wipes user data.
- `core:preferences` holds non-relational settings (theme, EQ profile id,
  provider order, playback speed).

## 8. Theming

`core:ui.DynamicTheme` computes a `Palette` from the current artwork bitmap and
exposes Material 3 `ColorScheme` overrides via CompositionLocal, so the entire
player re-tints per track without recomposing the world.

## 9. Why this architecture

- **Echo** proved module separation makes the DSP/lyrics/playback testable →
  adopted.
- **VIVI** proved a single robust `MusicService` + `MediaLibrarySessionCallback`
  gives the most reliable background/Auto experience → adopted for the engine.
- **Mochy** proved a provider boundary keeps the app backend-agnostic → adopted
  for `providers:api`.
