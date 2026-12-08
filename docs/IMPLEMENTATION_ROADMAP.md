# Auralis implementation roadmap

Milestones are release gates, not promises that a UI alone completes a feature. Each gate lists observable behavior and tests. Schedule is deliberately omitted until the platform/device matrix and provider scope are known.

| Milestone | Scope and reference learning | Completion evidence / tests |
|---|---|---|
| **1 — Research & competitive analysis** | Repository/code/license inspection across Vivi, Echo, Mochy; comparative matrix and decision log. | `COMPETITIVE_ANALYSIS.md`, `FEATURE_MATRIX.md`, `TECHNICAL_RESEARCH.md`; no code copied. **Completed in this branch.** |
| **2 — Product identity & architecture** | Auralis identity, clean-room licensing, platform/stack and boundaries. | `ARCHITECTURE.md`, `TECH_STACK.md`, this roadmap; product name/design decision recorded. **Completed as baseline; subject to revision with evidence.** |
| **3 — Project initialization & design system** | Initialize native Android app, CI, semantic tokens, navigation and original brand asset. The base project, Auralis identity/theme, documented design tokens, working Library/Search/About navigation and CI workflow are present in this branch. | **Implemented, not build-verified in the sandbox.** CI lint/test/assemble and real-device launch, adaptive layouts, light/dark, TalkBack/reduced-motion review remain gates. |
| **4 — Core playback engine** | Media3 service/session with MediaStore local audio, audio focus and queue transport. The app now queries permission-scoped local audio and provides controller-backed play/pause/seek/next/previous and Now Playing controls. | **First working increment implemented, milestone not complete.** No playback build or device test ran here; service reconnect/process recovery, audio interruption, headset disconnect, notification/lockscreen and device/API matrix remain to validate. Queue persistence is not implemented. |
| **5 — Navigation, home, search & discovery** | Library-first home, local indexed search/history/suggestions, albums/artists. Provider abstraction inspired by all; no default unauthorized catalog. | Search DAO unit/instrumentation tests, permission/no-permission states, index cancellation/dedupe, offline behavior. Remote discovery only with reviewed provider. |
| **6 — Full-screen player & mini player** | Distinctive Auralis player and mini-player are implemented. Now Playing exposes Media3 shuffle, repeat off/all/one, playback speed, seek and transport controls. Queue editing, sleep timer and transitions remain. | **Partial implementation; build/device behavior unverified.** Repeat-cycle unit policy tests exist; still require controller/service consistency, queue persistence, touch/contrast/scaling/TalkBack tests. |
| **7 — Lyrics & audio laboratory** | Embedded/sidecar and tested LRC parsing; manual offset; provider interface later. Capability-aware platform EQ and actual playback info. | LRC/offset tests; line and word timing differentiated; provider terms review; audio output tests, EQ bypass/capability and battery baseline. |
| **8 — Library, playlists & offline** | MediaStore library scan and device-local liked-track IDs/filter are implemented. Room-backed indexing, playlists, listening history, import/export and storage controls remain. | **Partial.** Favorite-set policy has unit coverage; SharedPreferences persistence and MediaStore scanning need Android tests. Room migrations/transactions, SAF, M3U and process recovery remain. Remote downloads excluded absent explicit permission. |
| **9 — Customization & advanced integrations** | Themes/density, optional animations, recognition, cross-device, collaborative listening, podcasts, Android Auto, extensions. | Each integration has API/terms/license/privacy/threat review, feature-specific test plan and graceful disabled/offline mode. No arbitrary runtime modules. |
| **10 — QA, optimization & release preparation** | Crash recovery, accessibility, security/privacy review, performance/battery, docs and distribution. | Supported device/API matrix, build reproducibility, dependency SBOM/notices, no-secret scan, measured cold start/memory/battery, release notes and reproducible verification. |

## Suggested independently testable increments

1. Baseline Android project + application startup + CI (no placeholders masquerading as features).
2. Domain Track/Queue contract + deterministic unit tests.
3. MediaStore/SAF library repository + Room migration/query tests.
4. MediaSessionService + MediaController + local-file transport integration tests.
5. Navigation and Auralis design tokens bound to real library/playback state.
6. Lyrics parser and local lyrics state; external provider policy only after review.
7. Playlist/history/settings persistence; optional audio controls only after device measurement.

At every milestone, report exact files changed, tests/commands executed and results, unresolved risks and which research decision was applied. Never mark playback/background/lyrics as complete based only on a visible screen.
