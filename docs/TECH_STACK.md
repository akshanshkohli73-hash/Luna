# Auralis technology stack

## Platform decision

**Choose native Android with Kotlin and Jetpack Compose.** All three required references are Android-native Kotlin products with Compose and Media3/ExoPlayer, and the mission prioritizes background playback, lock-screen controls, audio focus, local audio access, Android Auto and hardware effects. Those capabilities benefit from Android APIs and are not improved by adding a cross-platform runtime. No source is copied from the references.

## Proposed stack

| Layer | Choice | Why / guardrail |
|---|---|---|
| Language / build | Kotlin; Gradle Kotlin DSL; version catalog; pinned Gradle + Android Gradle Plugin + Kotlin versions; checked-in Gradle 8.14.3 wrapper. | Common Android ecosystem. Wrapper scripts/JAR were taken from the official Gradle 8.14.3 source tree and the JAR Git blob hash was verified. Pin all release builds. |
| UI | Jetpack Compose + Material 3, custom semantic Auralis theme and adaptive layouts. | Reactive declarative UI; avoid a generic Material template by creating distinct typography, spacing, artwork and transport components. Respect dynamic system colors as optional, not the only palette. |
| Architecture | ViewModel + StateFlow, repository/use-case boundary, constructor injection via Hilt only if module count/graph warrants it. | Reactive state and test seams. Keep DI minimal; plain factory/manual composition is acceptable for a very small initial app. |
| Playback | AndroidX Media3 ExoPlayer + MediaSessionService / MediaLibraryService, MediaSession/MediaController. | Platform background playback, notification/lockscreen/remote controls and audio focus. A single service owns player lifecycle. |
| Local persistence | Room + Kotlin Flow; DataStore Preferences for small settings. | Indexed local metadata, migrations and transactional queue/playlist updates. No Room entity exposed in UI. |
| Media discovery | MediaStore + Storage Access Framework, optional system metadata/artwork extraction. | Permission-scoped access and user-selected files; no catalog assumption. |
| Async/network later | Kotlin coroutines/Flow; add Ktor or OkHttp only with a reviewed provider. | Cancellation/timeouts/test clients; no HTTP stack in an offline-only feature. Never place secrets in source. |
| Image loading | Coil only if remote/local artwork flows require it; otherwise platform URI loading. | Bounded memory/disk cache and placeholders that are honest; no unbounded animated image playback. |
| Testing | JUnit, kotlinx-coroutines-test, AndroidX test/Compose UI test, Media3 test utilities as appropriate. | JVM policy coverage plus platform tests; do not represent JVM tests as real device playback verification. |
| CI | GitHub Actions: JDK 17/21 pinned as required, Android SDK setup, lint, JVM unit tests, debug assemble. | CI cannot prove OEM behavior; instrumented tests/device matrix remain separate. No secrets in workflow. |

## Version policy

The reference repos' catalogs inspected at the snapshot date include recent Media3 1.7.1, Room 2.8.x, Kotlin/Compose and Android plugin ecosystems. Auralis will select mutually compatible stable versions from official release metadata when initializing the Gradle project, then lock/pin them. This document intentionally avoids asserting one future dependency version is current without checking official release notes. Use the lowest dependency set that enables a tested capability. Enable Gradle dependency verification/lockfiles when CI network resolution is established.

**Baseline Android support proposal:** minSdk 26 (Android 8), target/compile SDK at current stable Android release at implementation time. Verify Media3 and required APIs on the minimum supported device; revise only with a documented user/compatibility reason. A desktop build or browser app is not in scope.

## Dependencies intentionally not selected for v1

- Unofficial YouTube/music extractors, private APIs, API-key sharing or login scraping.
- Native/FFmpeg codecs, USB bit-perfect routing and audio processing frameworks before an explicit, licensed requirement and device benchmark.
- Dynamic runtime modules that execute downloaded code.
- Cloud account, cross-device sync, social/collaborative listening, telemetry/ads or mandatory backend.
- Multiple networking stacks, analytics frameworks, generic plugin frameworks, broad serialization/reflection libraries without use cases.

## Licensing and dependency hygiene

- Proposed first-party license is Apache-2.0, conditional on clean-room source and contributor rights; see [`TECHNICAL_RESEARCH.md`](TECHNICAL_RESEARCH.md).
- Verify each dependency's license at the exact selected version; generate third-party notices and an SBOM before binary distribution.
- GPL-3.0 reference repositories are not source/dependency inputs to this project. Never assume dependencies/assets bundled by those apps are Apache-compatible.
- Keep font, icon, artwork, codec, native binary and attribution licenses alongside dependency metadata. Do not add copyrighted music samples to tests or Git.

## Build constraints in this workspace

At research time, the checkout had no Android SDK (`ANDROID_HOME` unset), JDK or Gradle executable in PATH. A wrapper has since been added, but it cannot run without a JDK and the Android SDK is still absent. No Android build is reported as successful. CI is configured to provision the toolchain. Every build report must state the actual command/result and distinguish compilation from device behavior testing.
