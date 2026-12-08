# Contributing to Luna

Thanks for your interest in Luna! Luna is a unified, GPL-3.0 music app built by
integrating the best of VIVI, Echo, and Mochy. Contributions are welcome.

## License
By contributing, you agree your code is licensed under **GPL-3.0** and that any
reused third-party GPL-3.0 source is attributed in `NOTICE` and the source-file
header. Do not introduce proprietary or incompatible-license code.

## Development setup
1. Install **JDK 17**, **Android SDK 35**, and accept the licenses.
2. Clone and open in Android Studio (or use the Gradle wrapper):
   ```bash
   ./gradlew assembleDebug
   ```
3. Run unit tests:
   ```bash
   ./gradlew :core:dsp:testDebugUnitTest :core:lyrics:testDebugUnitTest
   ```

## Branch & commit conventions
- Keep `main` buildable and green.
- Feature work on a branch; open a PR for review.
- Commit style (from VIVI's AGENTS.md, adopted): `type(scope): short description`
  e.g. `feat(player): add equal-power crossfade`.
- Do **not** bump the app version arbitrarily.

## Source-integration rules
- Prefer **reuse (L1)** → **adapt (L2)** → **independent (L3)**.
- When you reuse/adapt upstream source, update `NOTICE` and
  `docs/SOURCE_CODE_INTEGRATION.md` with the file mapping and license.
- Never hardcode API keys; user-supplied secrets go in `DataStore`.

## Code quality
- Kotlin + Jetpack Compose; Hilt for DI; Coroutines/Flow for async.
- Pure-logic modules (`core:dsp`, `core:lyrics`) must stay Android-free and
  unit-tested.
- Keep playback in the service; UI observes via `PlaybackEngine`/`StateFlow`.
- No analytics/telemetry by default. Privacy-first.

## Reporting issues
Include device, Android version, steps, and logs. For provider-specific issues,
note which provider was active.
