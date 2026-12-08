# Auralis architecture

**Status:** initial architecture baseline; validated against source research, not yet validated against an Android build/device. See the decision matrix in [`FEATURE_MATRIX.md`](FEATURE_MATRIX.md), technology details in [`TECH_STACK.md`](TECH_STACK.md), and product tokens in [`DESIGN_SYSTEM.md`](DESIGN_SYSTEM.md).

## Product and system boundaries

Auralis is an Android-native, local-first music player for audio the listener can access on their device. Remote catalogs, recognition, lyric providers, scrobbling, handoff and download capabilities are independent opt-in integrations; none are required for startup or local playback. The app does not supply or redistribute music.

```text
Compose UI (screens, design system)
          │ UI state / user intents
          ▼
Presentation (ViewModels, immutable StateFlow)
          │ use cases / repository contracts
          ▼
Domain (track, queue, playlist, lyrics, capabilities)
          │ ports
     ┌────┴──────────┐
     ▼               ▼
Data/local       Playback/session
 Room, MediaStore Media3 service, cache
 preferences      MediaSession/Controller
     │               │
     └──── optional provider adapters ────┘
         (policy-reviewed, attributed, cancellable)
```

### Ownership rules

- **Playback service owns the player.** A Media3 MediaSessionService creates/releases ExoPlayer, owns the MediaSession and notification controls, reacts to audio focus/platform lifecycle, and serializes transport mutations. UI communicates with `MediaController` and renders observed state; composables never own or directly construct a player.
- **Domain is Android-free where practical.** Track identity, playback state, queue policy, playlist operations, lyrics timestamp mapping and provider capabilities use Kotlin types/interfaces. Platform URIs stay in data/platform boundaries or a small validated value object.
- **Repositories are the persistence boundary.** Room DAO details do not leak into UI. Database writes/queue reorder are transactional; Flow query emissions are the UI source. Migrations and destructive reset policy are explicit.
- **No hidden source assumptions.** Every remote Track has provider/source identity, attribution/availability metadata and a resolvable stream capability. Local Track uses stable media-store/file identity and a content URI; streams are not silently downloaded.
- **Security and privacy by default.** No account/telemetry at boot, no secret literals, minimum runtime permissions, user-triggered network integrations, cancellation/timeouts, safe HTTP defaults, and local data clear/export controls.

## Proposed project modules

Start with a small Gradle graph; split only when a stable contract and build/test benefit exist.

| Module | Responsibility | Depends on |
|---|---|---|
| `:app` | Application composition, DI, navigation, platform theme, app lifecycle. | `:core:design`, `:feature:*`, `:data:*`, `:playback` |
| `:core:domain` | Models, repository/provider contracts, use cases and policies. | Kotlin/coroutines only |
| `:core:design` | Auralis semantic colors, type, spacing, shapes, reusable Compose components/icons. | Compose UI/Material 3 |
| `:data:local` | Room database/DAO, MediaStore and SAF library access, metadata/sidecar parsing, repository implementations. | `:core:domain`, Room, Android |
| `:playback` | Media3 service/session/controller adapter, queue transport, audio capabilities. | `:core:domain`, Media3, Android |
| `:feature:library` | Library/list/artist/album views, library state. | `:core:domain`, `:core:design` |
| `:feature:search` | Indexed local search, optional remote source coordination. | domain/design |
| `:feature:player` | Now Playing, queue, mini-player state and intents. | domain/design, controller contracts |
| `:feature:lyrics` (later) | Lyrics parser/view/sync interaction, provider selection. | domain/design |
| `:feature:settings` (later) | Appearance, privacy, playback preferences. | domain/design |

Initial scaffold may keep app-level implementations until the first tested seams make module extraction safe. Do not create a module for each screen or introduce a framework solely to appear modular.

## Key data model (initial)

- `Track`: stable `TrackId`; title/artist/album; duration; optional artwork URI; source kind (`LOCAL`/future catalog), source ID, media URI; media metadata such as MIME, bitrate/sample rate only when observed; last-known availability.
- `QueueEntry`: unique entry ID (same track may occur more than once), track ID, queue position, origin, optional playback bookmark. Ordered queue operations are transactional.
- `Playlist`: local UUID, name, ordered entries, created/updated timestamps. M3U import/export is a later adapter with explicit URI handling.
- `PlaybackSnapshot`: current entry, timeline position/duration, playWhenReady, buffering/error, shuffle/repeat/speed and audio capabilities; platform player remains the authority for live transport.
- `LyricsDocument`: format, attribution/source, language, synced/unsynced timing precision, lines/words, offset. A parsed but unsynced text document cannot enter word-level karaoke state.
- `ListeningEvent`: local, retention-controlled record; pause/clear controls and opt-in stats. Store only fields necessary for use cases.

## State and lifecycle

- Single immutable UI state per screen, exposed via `StateFlow`; user input modeled as events/intents. Handle transient messages separately from durable state.
- MediaSessionService binds independently of Activity. Reconnect controllers after Activity recreation. Do not stop playback on ordinary navigation/activity destruction.
- Queue and resume state are persisted as recoverable snapshots. Write checkpoints on track changes and meaningful queue mutations, not every progress tick. Position checkpoint is rate-limited.
- Library indexing is incremental, cancellable, idempotent and run off the main thread. Permission denial yields a purposeful local-library explanation; SAF-selected sources should be bookmarkable where Android permits.
- Cache budgets are explicit and reclaimable; local file content is never duplicated into app cache without an explicit need.

## Failure behavior

- No permission: remain usable for settings and user-picked files; explain optional permission and offer system settings/action only where functional.
- Offline: library, liked tracks, playlists, metadata and embedded/sidecar lyrics work; provider requests fail fast and retain local state.
- Source disappears: mark unavailable; don't delete playlist/history references; provide a re-scan action.
- Stream/provider fails: surface source-aware error and allow skip/retry; never silently claim a substitute source has same fidelity.
- Lyrics unavailable/timing doubtful: display unhighlighted text with source, allow offset editing, hide karaoke-specific affordances.
- Unsupported audio path/effect: disable effect or show its actual capability limitation; preserve clean playback.
- Process killed: recover saved queue/playback snapshot when system lifecycle allows; recovery policy never autostarts remote playback without platform/session rules.

## Testing / observability boundary

- Pure unit tests: queue ordering, repeat/shuffle invariants, MediaStore mapping, library dedupe, LRC parsing/timing/offset, playlist M3U parser, preference migration policy, recommendation ordering.
- Android tests: permissions/scoped storage, Room migrations/transactions, controller/service behavior and notifications.
- Manual/automated device matrix: API levels, notification permission, audio focus/interruption, wired/Bluetooth route change, process death, network loss, bad media, small/large display, TalkBack, font scaling and reduced motion.
- Diagnostics are local and user-exported; no background telemetry by default. Avoid logging tokens, full paths, metadata beyond what troubleshooting requires.

## Quality gates

1. No network/service is required for app startup or local file playback.
2. Exactly one playback authority; actions issued through session/controller and state observed from it.
3. Room migration and queue mutation tests pass before adding a schema change.
4. Accessibility checks accompany each UI milestone.
5. Provider integration requires license/terms/security/privacy review and test fixtures before being enabled.
6. Release evidence records tested devices/API levels; unknowns are labeled, not declared complete.
