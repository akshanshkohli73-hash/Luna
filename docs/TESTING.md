# Testing & Verification

## 1. What was verified
- **Repository research**: all three repos cloned and source-inspected
  (modules, licenses, key classes). License = GPL-3.0 for all three (verified
  via GitHub License API + `LICENSE` files).
- **Pure-Kotlin modules authored to compile**: `core:dsp` (Echo reuse) and
  `core:lyrics` (`LrcParser`) are standard Kotlin with no Android APIs and are
  the most portable to run under a Kotlin compiler.
- **Unit tests authored**: `BiquadFilterTest`, `ParametricEQParserTest`
  (ported from Echo `dsp-core`), `LrcParserTest` (Luna). These encode the
  expected behavior of the reused algorithms.

## 2. Environment limitation (honest)
This build sandbox has **no Android SDK, no `javac`, and no `kotlinc`**. The
Gradle/Android toolchain cannot run here, so the following could **not** be
executed in this environment:
- `./gradlew assembleDebug` / `build`
- `./gradlew testDebugUnitTest`
- `./gradlew connectedAndroidTest`
- Lint / detekt

All Kotlin is written to **compile against the declared dependencies** and
follows the patterns of the upstream projects (which do build in CI). This is a
known, documented constraint, **not** a claim of success. CI (GitHub Actions)
is configured to run these checks on a standard Android runner.

## 3. Test plan (to run in a proper Android environment)
```
./gradlew :core:dsp:testDebugUnitTest      # Biquad + EQ parser
./gradlew :core:lyrics:testDebugUnitTest    # LRC parser (plain/enhanced/malformed)
./gradlew :app:testDebugUnitTest            # ViewModel/repository logic
./gradlew :app:connectedAndroidTest         # playback, notification, lock-screen
```

### Mandatory functional checks (from the brief)
- [ ] App startup & bottom-nav navigation
- [ ] Search returns results across enabled providers
- [ ] Audio playback (load/pause/resume/seek/next/prev)
- [ ] Queue operations (add/reorder/shuffle/repeat)
- [ ] Background playback + notification controls
- [ ] Lock-screen / MediaSession controls
- [ ] Lyrics sync from ≥2 providers; word-level active line
- [ ] Equalizer audibly changes output; custom profile import/export
- [ ] Playlist create/reorder; favorites; history persists
- [ ] Offline playback of downloaded media
- [ ] Room migration on schema bump
- [ ] Theme re-tint on artwork change
- [ ] Network failure degrades gracefully (cached/offline)
- [ ] Memory/battery review; crash recovery on service restart

## 4. Known limitations / deferred
- Recognition (`shazamkit`), USB audio, native JamesDSP: interfaces defined,
  behavior deferred (see `SOURCE_CODE_INTEGRATION.md` INT-013/014/015).
- No lossless claim; bitrate shown is the *actual* stream metadata.
- Cross-device sync: not present in any source; local-only by design.

## 5. Quality gates (CI)
- Build debug + run unit tests on `ubuntu-latest` with JDK 17 + Android SDK.
- Fail build on lint errors and on any failing unit test.
- Keep `main` green; feature work on branches; squash-merge.
