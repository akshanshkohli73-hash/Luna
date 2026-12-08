# Auralis application audit — phase 1 implementation review

**Audit date:** 8 December 2026 UTC. Scope: current Auralis branch after initial MediaStore and Media3 integration. This is a source-level audit, not a build, security assessment, battery measurement or device validation. Severity reflects ship risk, not a verified defect where marked “unknown”.

## Summary

The project has a coherent local-first boundary and a single Media3 player/session owner. The implemented surface is intentionally small. No external catalog, downloader, lyrics provider, account, telemetry, equalizer or playlist path is present. The largest release blockers are currently lack of a verified APK/build, no Android integration test evidence, and lack of durable library/queue persistence. These are tracked as actual gaps, not represented as complete features.

## Findings

| ID | Severity | Finding | Status / next action |
|---|---|---|---|
| AUD-01 | **Release blocker** | The sandbox has no JDK or Android SDK. Wrapper cannot launch and no APK can be produced locally. | CI is configured to lint, unit-test, assemble and upload a debug APK artifact. The workflow has not run yet; build and artifact must pass before delivery. |
| AUD-02 | **High** | Playback, notifications, audio focus, MediaStore permission behavior, route changes, process death and battery behavior have not been run on Android. | Validate on an emulator/device across API 26 and current API; record exact hardware/API and results. |
| AUD-03 | **High** | Queue and library metadata live only in memory/MediaStore scan. No Room database, resume snapshot, liked items, playlists or listening history yet. | Next data milestone: add Room schema/migrations and transactional queue/playlist persistence; index incrementally and test process recreation. |
| AUD-04 | **High** | Player transport now exposes play/pause/seek/next/previous, Media3 shuffle, repeat-off/all/one and playback-speed selection. There is still no queue editor, sleep timer, explicit transition policy or asynchronous playback-error recovery UX. | Repeat-cycle policy has unit tests; integration remains unverified. Add queue/timer/error behavior only with lifecycle/persistence and Media3 command tests. |
| AUD-05 | **Medium** | MediaStore scan materializes all matching rows and search derives a filtered list. Very large libraries may stress memory and update latency. | Benchmark a large fixture; move to Room-backed incremental indexing and paged search before claiming scale. Search filtering currently runs off the main dispatcher. |
| AUD-06 | **Medium** | Album artwork/metadata enrichment is not implemented; fallback glyph is honest but limits player polish. | Read user-accessible embedded/MediaStore art with bounded caching; do not download or invent artwork. |
| AUD-07 | **Medium** | The player UI reads state on a visible-lifecycle polling loop; background polling is stopped. | Measure recomposition and state freshness. If supported by the MediaController callback contract, replace periodic position sampling with event updates plus a visible-only position ticker. |
| AUD-08 | **Medium** | Current local-search tests cover token matching only; MediaStore mapping, permission changes, service/session behavior and Compose navigation lack automated tests. | Add pure queue/lyrics policies plus Android tests for permission and session/service, then device tests. |
| AUD-09 | **Medium** | Platform services can fail after connection; UI catches synchronous queue-start exceptions but does not yet surface asynchronous player errors. | Add a Player.Listener-backed, lifecycle-aware playback error state and retry/remove/unavailable UI before release. |
| AUD-10 | **Low** | Android 13+ media notification visibility, OEM lock-screen styling, Android Auto and multiple window sizes are not assessed. | Include in later compatibility/automotive gate; do not claim support meanwhile. |

## Audit fixes in this phase

- Added lifecycle-aware permission re-check on activity resume so revocation is reflected and a subsequent grant can trigger a rescan.
- Re-throw coroutine cancellation from library scan and queue construction rather than treating cancellation as a normal read/playback failure.
- Move local search and MediaItem queue conversion off the UI dispatcher; transport mutations remain on the controller/UI dispatcher.
- Stop player position polling while the Activity lifecycle is below `STARTED`.
- Added a foreground media playback service declaration, media playback foreground-service permission and ExoPlayer local wake mode for intended screen-off playback. These permissions/behaviors still need device verification.

## Security/privacy review

- App manifest requests no `INTERNET` permission; implementation contains no remote client, analytics or account code.
- Media permission is requested from a user action. `READ_EXTERNAL_STORAGE` is capped at API 32; `READ_MEDIA_AUDIO` is used on newer Android.
- Android app backup is disabled in the initial build; future export/import should be explicit rather than implicit cloud backup.
- Only user-visible MediaStore metadata and content URIs are used. No audio sample, credentials or external catalog data is committed.
- The service is exported for platform/media controller interoperability; test the accepted controller permissions and MediaSession command surface on device before distribution.
- No automated dependency/license/SBOM audit has run. Resolve exact Gradle dependency artifacts, scan licenses and generate notices before a release binary.

## APK release gate

A debug APK may be delivered only after CI completes `lintDebug`, `testDebugUnitTest` and `assembleDebug`, and the artifact is retrievable. A successful assembly is not evidence of audio playback behavior. A release APK additionally requires signed release configuration, dependency/license review, Android permissions/policy review, crash/ANR checks and device-level regression testing. Never attach an APK that was not produced by the current source revision.
