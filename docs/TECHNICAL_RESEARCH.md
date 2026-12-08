# Technical research and legal review

**Date:** 8 December 2026 UTC. See [`COMPETITIVE_ANALYSIS.md`](COMPETITIVE_ANALYSIS.md) for full per-product assessment and source paths, and [`FEATURE_MATRIX.md`](FEATURE_MATRIX.md) for the feature-by-feature table and decision record.

## Repository / implementation research notes

### A. Vivi Music

- Kotlin Android application with Compose, Gradle Kotlin DSL, a single large app and several integration/library projects (`innertube`, `jiosaavn`, `spotify`, `lastfm`, `lyricsProvider`, `shazamkit`, artwork modules). Manifest/version catalog and `settings.gradle.kts` establish this structure.
- `app/src/main/kotlin/com/music/vivi/playback/MusicService.kt` builds Media3 ExoPlayer within a MediaLibraryService/MediaSession service, coordinating queue, source resolution, notifications, audio focus, cache/download support, DSP, history and integrations. This is platform-capable but service ownership is broad.
- `db/MusicDatabase.kt`, `DatabaseDao.kt`, and entities use Room for songs, events and lyrics; app preferences use DataStore (visible in service and preference classes). Queue persistence is part of the player/service flow.
- `lyrics/LyricsProvider.kt`, `LyricsProviderRegistry.kt`, helper and multiple provider files provide a registry and fallback/order mechanism. This gives flexibility but each remote provider adds failure and terms obligations.
- `eq/EqualizerService.kt` connects custom Media3 audio processors and profiles, with capabilities represented in app code. Compose player/queue, lyric UI, audio control, recognition, artwork and settings are present.
- Dependencies include Media3, Room, Hilt, Compose, Ktor/OkHttp/Coil and assorted source integrations; the full catalog contains many optional packages. API versions drift; pin/refresh only after compatibility and license checks.
- `LICENSE`: GNU GPL v3.0. No reference code/assets are carried into Auralis.

### B. Echo Music

- Android Kotlin/Compose project with module boundaries including `domain`, `playback`, `lyrics`, `audio-dsp`, `dsp-core`, `metadata`, and `core` plus optional provider/integration modules.
- `playback/src/main/kotlin/.../crossfade/StandbyCrossfadeScheduler.kt` states explicit scheduler states and queue/tick/cancel/release contract; `StandbyCrossfadeSchedulerTest` covers scheduler policy. `playback` includes queues, source handling and service-related code.
- `domain` contains song/playlist models, repository contracts and use cases; test sources exist. `lyrics` exposes a provider contract and ordered registry (`LyricsProvider.kt`, `LyricsProviderRegistry.kt`) and tests provider ordering. `audio-dsp` and `dsp-core` separate processing/controller logic; EQ/DSP unit tests exist.
- `app/.../playback/MusicService.kt` remains a large composition root with Media3, database, lyrics, queue, sources and settings, so further boundary enforcement is needed.
- README describes discovery, recognition and optional source extensions; README specifically scopes some audio tiers to extensions. `docs/ECHO_CONNECT.md` discusses cross-device sync/handoff, but this research is not a deployment/security/API validation of that service.
- Gradle catalog includes Media3, Room, Compose, Hilt, Ktor and related dependencies. Do not copy bundled binary/native libraries; independently evaluate the licenses of every dependency if selected.
- `LICENSE`: GNU GPL v3.0. No reference code/assets are carried into Auralis.

### C. Mochy Music

- Kotlin Android/Compose project, app code plus `modules/api`, `modules/pack`, `modules/bridge` and individual provider/pack modules. `settings.gradle.kts` enumerates built-in and pack projects; `modules/catalog.json` and signed essentials metadata show an explicit module-catalog concept.
- `app/.../playback/MusicService.kt` integrates Media3 playback/session, download/cache code, source modules, Room, EQ/audio routing, queue, lyrics and car support. It has broad responsibility like the other apps despite the product's richer module boundaries.
- Inspectable code includes Room DB and entities, local import/repair/sidecars/transfer, `LyricsAutoSync` and alignment, `CrossmixPlanner`, Android Auto/car lyric/service packages, stream inspector, Audio Lab and native tooling under `tools/` and C++ sources.
- Module API/packs bridge first-party sources, while dynamic skins/web/code-related module surfaces raise explicit signing, sandbox and threat-model requirements. This is a useful extensibility study, not a model to enable unreviewed dynamic execution.
- README labels project beta and cautions that it does not officially provide FLAC/hi-res sources. This is adopted as a truthfulness standard, not as a source integration.
- Dependency catalog has Media3, Room, Compose, Hilt, Ktor, native and FFmpeg-related dependencies. Native codecs, licenses and ABI maintenance require a separate bill of materials before use.
- `LICENSE`: GNU GPL v3.0. No reference code/assets are carried into Auralis.

## Comparison of architectural approaches

| Concern | What research found | Auralis architecture choice |
|---|---|---|
| Playback engine | Each uses Media3/ExoPlayer and Android media session/service integration. | Media3 ExoPlayer + MediaSessionService as infrastructure, behind a single playback/session owner and domain-facing controller. No player object in composables or global service locator. |
| UI | Jetpack Compose screens with rich animation and artwork. | Compose with app-owned semantic components, Material 3 foundations, motion preference and artwork-independent contrast. |
| Persistence | Room entities/DAOs alongside DataStore preferences; player queue state stored in service/app. | Room database, migrations and repositories for library/playlist/lyrics/history/queue; DataStore only for low-volume settings. Persisted queue is an explicit reliability milestone. |
| Lyrics | Multiple provider registries, line/word timings, synced player views; Mochy has alignment tooling. | Parser/domain contract independent from UI/provider; embedded + SAF sidecars first; network adapters opt-in. Tests for LRC/offset and playback-position mapping before animation. |
| Audio lab | Media3 processors, platform effects and/or native DSP with differing scope. | Start with observable platform capability and bypassable standard bands; no JNI/native DSP until product need and license/performance are justified. |
| Discovery/catalog | Source extractors, provider modules and optional add-ons. | A `CatalogProvider` boundary, local-only default, provider-specific capabilities and provenance; ship no unauthorized or assumed catalog. |
| Extensibility | Mochy offers broader pack/module architecture; other apps use provider modules. | Compile-time modules initially, no remotely downloaded executable code. Revisit declarative/signed extension manifests after threat model and API lifecycle. |
| Quality | Echo exposes useful targeted tests; Mochy includes profiling tools; all three need OEM/provider-specific validation. | Separate JVM policy tests, Android instrumentation for permissions/media service, then real-device matrix and benchmark reports. |

## Legality, licensing and content policy

1. All three repository root license files are **GNU GPL version 3.0**. That license is not a blanket permission to copy arbitrary third-party assets, provider data, service access or separately licensed dependencies. A combined derivative containing copied GPL code can create corresponding distribution/source obligations.
2. Auralis is being implemented independently and does **not** copy or adapt reference source files, distinctive graphics, logos, screen captures, wording or bundled binaries. It adopts generic product ideas and Android platform patterns only.
3. Proposed Auralis project license: **Apache License 2.0** for independently authored code. It is selected for explicit patent grant and broad reuse. This choice is only safe while the codebase remains clean-room and all incorporated dependencies/components are separately inventoried and compatible. It does not supersede copyright or the terms of third-party content/services. Review before distribution.
4. AndroidX/Jetpack and Media3 are generally distributed under Apache-2.0; any dependency actually introduced must be verified at the precise version and included in a third-party notices/SBOM process. No reference repo dependency is inherited automatically. Native/codec packages, fonts and artwork need individual review.
5. MediaStore/SAF access is to user-selected/device-owned files. Auralis will not redistribute audio. Remote download, stream extraction, login automation, DRM bypass or circumvention is out of scope. Each future provider must have official API or clear permission, documented terms, attribution, credential handling and a removal/failure path.
6. Lyrics and artwork are content with separate rights. Provider access and caching must follow source terms; user-provided embedded/sidecar files remain on device. Privacy disclosures list any network provider and data sent.
7. Secrets are never committed. If an official integration requires credentials, use build-time/local configuration with placeholders documented, separate debug/release configuration, least privilege and a provider-specific privacy review.

This is an engineering diligence record, not legal advice. If ownership/authority to publish under Apache-2.0 is unclear, publish no binary until the rights holder resolves it.

## Research gaps / validation gates

- The initial clones were shallow; commits shown describe current snapshot only. No exhaustive blame/history or every transitive dependency/license was audited.
- Upstream music service terms, lyrics provider terms, authentication flows, API quotas and ongoing operator ownership are not verified here; no network catalog is enabled by this research alone.
- No APK was built or tested during research. No behavior, quality, safety, battery, memory or performance assertions are claimed absent test evidence.
- Test on Android API 26+ and current Android releases; explicitly cover notification permission, foreground service restrictions, MediaStore versioned permissions, audio focus, headset unplug, Bluetooth, process death, scoped storage, screen reader, large fonts, tablet/foldable and low-memory devices.
- Before release, create a dependency SBOM and third-party notices; scan for GPL/AGPL/incompatible licenses, bundled assets, secrets, analytics and unexpected network destinations.
