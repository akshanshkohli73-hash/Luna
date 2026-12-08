# Dependency Decisions & License Compatibility

## 1. License baseline
- All three upstream repos are **GPL-3.0**. A unified derivative must be GPL-3.0
  → Luna is GPL-3.0 (`LICENSE`, `NOTICE`).
- **Copyleft implication**: any source we distribute that links the reused GPL-3.0
  code must also be GPL-3.0. We do **not** relicense any reused file; each keeps
  its GPL-3.0 header and is credited in `NOTICE` + source header.

## 2. Runtime libraries (unmodified dependencies)
These are used **unmodified** and are compatible with GPL-3.0 distribution:

| Dependency | License | Use | Compatible? |
|---|---|---|---|
| AndroidX (Core, Lifecycle, Media3, Room, DataStore) | Apache-2.0 | Platform/framework | ✅ (permissive, fine with GPL) |
| Jetpack Compose / BOM | Apache-2.0 | UI | ✅ |
| Hilt / Dagger | Apache-2.0 | DI | ✅ |
| kotlinx-coroutines | Apache-2.0 | Concurrency | ✅ |
| kotlinx-serialization | Apache-2.0 | JSON | ✅ |
| OkHttp / ktor | Apache-2.0 | Networking | ✅ |
| Coil | Apache-2.0 | Images | ✅ |
| JUnit / Turbine / Robolectric | Apache-2.0 / MIT | Testing | ✅ |
| Media3 ExoPlayer | Apache-2.0 | Playback | ✅ |

GPL-3.0 permits distributing combined works that include Apache-2.0/MIT
dependencies (the combined work stays GPL-3.0; the deps keep their notices).

## 3. Reused *source* (GPL-3.0) decisions
| Reused source | From | Decision | Notes |
|---|---|---|---|
| `dsp-core` (Biquad/ParametricEQ/parser) | Echo | **Reuse verbatim (L1)** | Pure-Kotlin, no Android dep, carries tests. |
| Crossfade `EqualPowerCurve` | Echo | **Reuse (L1)** | Trivially portable. |
| `SleepTimer` | Echo/VIVI | **Adapt (L2)** | Bound to Luna `PlaybackEngine`. |
| `SilenceDetectorAudioProcessor` | Echo/VIVI | **Adapt (L2)** | Media3 `AudioProcessor`. |
| `LyricsHelper` orchestration | Echo | **Adapt (L2)** | Generalized provider list. |
| `MusicService` architecture | VIVI | **Reference (L2)** | Pattern, not verbatim copy. |
| `modules/api` abstraction | Mochy | **Adapt (L2)** | Renamed interfaces. |

All carry attribution in `NOTICE` and per-file headers.

## 4. Rejected / deferred dependencies
- **Mochy JamesDSP C++ engine**: powerful but NDK build + license review needed
  → deferred (roadmap). Not vendored.
- **shazamkit binary assets**: not redistributed; recognition behind an
  interface, deferred until the module is added.
- **Any proprietary/closed SDK**: rejected (conflicts with GPL-3.0 + mission).

## 5. Security constraints applied
- No API keys in source. Translation/provider keys: user-supplied
  `DataStore` values, sent only to the user-chosen endpoint.
- Network responses validated before parsing.
- No analytics/telemetry by default (privacy-first, per VIVI principle).
- We do **not** circumvent DRM, subscriptions, or auth.

## 6. Version policy
- Centralized in `gradle/libs.versions.toml`.
- Dependencies pinned; renovate-style updates recommended post-release.
- Do not bump app version arbitrarily (per VIVI AGENTS.md guidance adopted as
  policy for forked code).
