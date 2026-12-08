# Competitive analysis — Auralis

**Research snapshot:** 8 December 2026 (UTC). This is a clean-room product study, not a code-porting plan. Repository references were shallow-cloned at their current default-branch heads; repository tree, manifests, source contracts/implementations, license files, README feature claims and recent GitHub commit API history were inspected. A shallow clone exposes the current checked-out commit only; the recent-commit observations below come from GitHub's public commits endpoint. Network/API behavior, provider terms and all device-dependent claims still require independent validation before release.

## Executive summary

The three projects are Android/Kotlin products built around Media3/ExoPlayer and Compose, but optimize for different goals:

- **Vivi Music** is a broad, mature-feeling streaming client with a sizeable source/provider ecosystem, dynamic artwork, lyrics and customization. Its current service demonstrates substantial real playback integration, but also illustrates the cost of concentrating many responsibilities in one playback service.
- **Echo Music** makes the clearest attempt at separating playback, domain, lyrics and DSP into Gradle modules, with tests around important edge behavior. It combines discovery, playback and an ambitious audio/lyrics feature set. Its own README describes source/extension-dependent high-quality audio and Echo Connect; these must not be treated as universal guarantees or as first-party audio supply.
- **Mochy Music** stands out for explicit module/extension architecture, local-first/privacy positioning, metadata/import tooling, Android Auto, crossmix and advanced audio routing. Its README explicitly says the app is beta and warns that it does not officially provide FLAC/hi-res sources. The breadth of a plugin surface also expands compatibility, security and maintenance risks.

**Product decision:** build **Auralis**, an independently branded Android-native, local-first player with a documented provider boundary. Ship a dependable local library and playback core first. Add remote catalogs, lyric providers and optional integrations only where terms, APIs and operational constraints are confirmed. No music source, authentication bypass, DRM evasion, proprietary assets, reference code or reference-specific UI is adopted.

## Research method and evidence boundaries

| Project | Snapshot / recent history | Structure examined | License |
|---|---|---|---|
| Vivi Music (`vivizzz007/vivi-music`) | Checked-out `v7.0.4` commit `f2637c3` (2026-12-06); recent commits include release 7.0.4 and UI/docs updates. | `app/src/main/kotlin/com/music/vivi/playback/MusicService.kt`, `db/`, `lyrics/`, `eq/`, player/queue screens, module settings, `settings.gradle.kts`, version catalog, README and privacy document. | Repository `LICENSE` is GNU GPL v3.0. |
| Echo Music (`EchoMusicApp/Echo-Music`) | Checked-out head `1be767c` (2026-12-08); recent commits include lyrics timing/style work and lyrics share/export parity. | `playback/`, `domain/`, `lyrics/`, `audio-dsp/`, `dsp-core/`, app service, tests for crossfade, DSP and lyrics, module build scripts, README, `docs/ECHO_CONNECT.md`. | Repository `LICENSE` is GNU GPL v3.0. |
| Mochy Music (`realidkroo/Mochy-Music`) | Checked-out `mochy-10.1.0` commit `c534cb8` (2026-12-08); recent commits include module catalog, module rows and store charts/download counts. | `app/src/main/kotlin/com/mochyy/mochymusic/{playback,lyrics,db,modules,importer,car,crossmix,eq}`, `modules/` API/bridge/packs, native tools, README, Roadmap and Gradle graph. | Repository `LICENSE` is GNU GPL v3.0. |

This is source inspection, not a security audit, performance benchmark or legal opinion. Readme statements are distinguished from code evidence; optional extensions, external providers and vendor APIs may be unavailable or change without notice. Some app code is intentionally large and source-specific; line-level quality findings are recorded only where directly observed. Recent history is a moving snapshot, not a guarantee of release contents.

## Comparative findings by product

### Vivi Music

**What it is good at.** A Kotlin/Compose application with a single app plus feature/integration modules (`innertube`, lyrics providers, JioSaavn, Spotify, Last.fm, ShazamKit, artwork). `MusicService.kt` uses Media3 ExoPlayer and MediaLibraryService/MediaSession, handles audio focus/notifications, cache/download plumbing, queue and persisted state, and wires source resolution, EQ, lyrics, history and integrations. The app includes a Room music database, DataStore preferences, a provider registry with ordered lyrics fallback, multiple lyrics backends, a custom audio processor EQ, dynamic artwork/canvas, recognition and extensive appearance/player settings.

**Tradeoffs.** The service is a wide orchestration surface: inspection shows hundreds of imports spanning platform service concerns, source resolution, persistence, DSP, lyrics and third-party integrations. That density raises change blast-radius and testability costs, irrespective of individual feature quality. Several source and lyrics integrations depend on upstream APIs not controlled by the app. README marketing language (including privacy and source quality) needs separate verification and does not establish what every build flavor or integration actually does. Deep customization is powerful but risks preference overload.

**Worth learning from:** provider ordering/fallback, persistent library/queue concepts, Material You/artwork color, optional feature controls. **Improve:** isolate transport/session, repositories, provider contracts and settings; make data/source provenance visible; keep discovery useful when remote integrations are disabled.

### Echo Music

**What it is good at.** Clearer Gradle boundaries than a single-module application: `domain`, `playback`, `lyrics`, `audio-dsp`, `dsp-core`, metadata and provider modules. The app still owns much coordination, but key behavior can be tested independently. The lyrics provider contract and registry support ordered providers. Playback has an explicit standby crossfade scheduler interface and tests. The DSP layer includes custom EQ, reverb/spatial processors and controller abstractions with unit tests. Its player, lyrics and search surfaces are integrated with discovery and personalization features. README calls out Echo Connect, recognition, recommendations, podcast/browse destinations and source extensions for some audio tiers.

**Tradeoffs.** Modular decomposition is valuable only when module boundaries remain stable and responsibilities stay narrow; it carries build and dependency-management overhead. The available audio tier claims are extension/source-dependent, not an intrinsic guarantee. External integrations create their own auth, privacy, availability and licensing surface. A test suite around pure policy/DSP is useful but does not by itself validate Android background behavior, device audio paths or real catalog reliability. App-level service wiring remains broad.

**Worth learning from:** independently testable domain/playback/lyrics/DSP contracts, opt-in crossfade, ordered lyric sources, separate settings. **Improve:** start with fewer modules; add DSP only after correct audio session ownership and listening tests; label source and actual codec/bitrate, never infer fidelity from a setting.

### Mochy Music

**What it is good at.** A distinctive, strongly extensible product direction. `modules/api`, `pack`, `bridge`, provider modules, catalog metadata and skin/module infrastructure make the extension mechanism a first-class product capability. There is substantial local media import/repair and sidecar/playlist transfer work, lyrics alignment/auto-sync, crossmix planning, playback/stream inspection, audio routing, Android Auto/car lyrics, and dedicated research/performance tools. The project separates audio-source packs from the host and describes local-only data handling. README clearly warns about beta status and about not officially providing FLAC/hi-res sources—an excellent expectation-setting practice.

**Tradeoffs.** The README identifies the app as beta; extensive plugin/module, native DSP, platform integration and authentication scopes represent an unusually large attack surface and maintenance load. Dynamic modules/packs require signing, provenance, API compatibility, sandboxing and permission policy; those mechanisms need threat-model review before adoption. Crossmix, auto-sync and audio-routing logic need device/track coverage and conservative fallbacks. Connecting third-party accounts is optional but adds token protection and provider-terms obligations; local-only claims must be verified against every enabled module and build flavor.

**Worth learning from:** explicit source/module boundaries, user-owned local audio, import/repair, Android Auto, clear hi-res caveats, performance tooling. **Improve:** defer arbitrary runtime code/skins and broad auth; prefer a constrained, signed, declarative provider capability model and local-only defaults.

## Cross-product synthesis

1. **Use Media3 as an Android transport primitive, not as the architecture.** Keep the player behind a playback/session boundary; UI and persistence depend on app-owned contracts, not a global player singleton.
2. **Offline-first means local music works with no account or network.** The only release-one source is user-selected audio via MediaStore/Storage Access Framework. Remote discovery remains a provider capability, not an assumed catalog.
3. **Lyrics should degrade gracefully.** Start with embedded/sidecar/plain/LRC files; provider lookup is explicit and optional, supports attribution and cancellation, and stores user edits locally. Word-level karaoke and translation are later phases contingent on source timing and rights.
4. **DSP must be truthful and safe.** Device equalizer capability is queried at runtime; custom effects are opt-in, tested and bypassable. Expose actual stream format where measurable; never claim lossless/high-resolution unless provenance and decoder/output path justify it.
5. **Providers require policy.** No scraping/unauthorized endpoints, login automation, DRM circumvention or redistribution. Each integration requires API/terms review, privacy disclosure, failure semantics and a kill switch.
6. **Keep intelligence local by default.** Recents, playlists and recommendation signals begin on-device. Sync, recognition, scrobbling and analytics are opt-in and separately explained.
7. **Use a coherent own design language.** Auralis uses a quiet editorial layout, warm paper/ink palette with a restrained luminous coral accent, expressive typography, artwork as content (not a wallpaper effect), and a persistent transport surface. Initial navigation is Library / Search / About (a real privacy/product-information destination, not an empty settings shell); Now Playing is a deliberate full-screen destination. Playback/appearance settings are planned for a later milestone. No screenshot/layout/assets are copied.

## Known limitations and risks to carry forward

- Unofficial catalog extractors and provider endpoints can break or violate terms; do not make them a core dependency.
- Lyrics may be unsynchronized, translated incorrectly or unavailable; show source and timing confidence, retain manual offset and disable word karaoke for line-only files.
- Crossfade and audio effects can conflict with offload, gapless decoding, Bluetooth codecs, external DACs, audio focus and OEM audio pipelines; disable or adapt when unsupported.
- The repository snapshots are shallow and dated to this research window. Before any integration or release, re-check the exact upstream license, dependency licenses, recent source, release notes, provider terms and Android policy.
- No measured battery, memory, performance, privacy or compatibility conclusions are claimed here.

## Source references

- Vivi: [repository](https://github.com/vivizzz007/vivi-music), inspected service `app/src/main/kotlin/com/music/vivi/playback/MusicService.kt`, lyrics `app/src/main/kotlin/com/music/vivi/lyrics/`, database `app/src/main/kotlin/com/music/vivi/db/`, EQ `app/src/main/kotlin/com/music/vivi/eq/`, [license](https://github.com/vivizzz007/vivi-music/blob/main/LICENSE).
- Echo: [repository](https://github.com/EchoMusicApp/Echo-Music), inspected `playback/`, `domain/`, `lyrics/`, `audio-dsp/`, tests and `app/src/main/kotlin/com/music/echo/playback/MusicService.kt`, [Echo Connect notes](https://github.com/EchoMusicApp/Echo-Music/blob/main/docs/ECHO_CONNECT.md), [license](https://github.com/EchoMusicApp/Echo-Music/blob/main/LICENSE).
- Mochy: [repository](https://github.com/realidkroo/Mochy-Music), inspected app service, module API/bridge/packs, importer, lyrics sync, crossmix and car directories, [roadmap](https://github.com/realidkroo/Mochy-Music/blob/main/Roadmap.md), [license](https://github.com/realidkroo/Mochy-Music/blob/main/LICENSE).
