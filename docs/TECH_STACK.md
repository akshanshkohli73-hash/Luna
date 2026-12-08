# Tech Stack

| Layer | Choice | Rationale (from research) |
|---|---|---|
| Language | **Kotlin 2.x** | Universal across all three repos; null-safety, coroutines. |
| UI | **Jetpack Compose** (Material 3) | All three use Compose; enables the dynamic, fluid UX. |
| Build | **Gradle Kotlin DSL + Version Catalog + Wrapper** | All three use it; maximizes reusable build logic. |
| Media | **AndroidX Media3 (ExoPlayer + MediaSession)** | Universal engine; `MediaSessionService` gives notification/lock-screen/Android Auto. |
| DI | **Hilt** | All three; stable, AGP-integrated. |
| Async | **Coroutines + Flow** | All three; natural for playback/lyrics streams. |
| Persistence | **Room** + **DataStore** | All three; Room for library, DataStore for settings. |
| Serialization | **kotlinx-serialization-json** | Used by Echo `dsp-core`, Innertube models. |
| Networking | **OkHttp / ktor** + **kotlinx.serialization** | Innertube/Echo providers. |
| DSP | **core:dsp (reused Echo BiquadFilter)** + Media3 Equalizer | Pure-Kotlin, testable, GPL-3.0 compatible. |
| Navigation | **Compose Navigation** | All three. |
| Images | **Coil** | Async album-art loading with palette support. |
| Testing | **JUnit + Turbine + Robolectric (where needed)** | Echo/Mochy ship unit tests we mirror. |
| CI | **GitHub Actions** | All three use `.github/workflows`. |

## Toolchain versions (target)
- `compileSdk` / `targetSdk`: 35
- `minSdk`: 26 (Android 8.0)
- Kotlin: 2.0.x (Compose compiler aligned)
- AGP: 8.5+
- Gradle: 8.9+
- Media3: 1.4.x
- Compose BOM: 2024.09+

## Why Android-native (not Flutter/React Native)
The brief prefers native "unless research establishes a compelling reason
otherwise." All three reference apps are **native Kotlin/Compose** with deep
Media3/ExoPlayer and (in Mochy) native C++ DSP integration. Reuse is only
possible natively; a cross-platform framework would discard 100% of the
inspectable source. Hence **Android-native** is the only integration-faithful
choice.
