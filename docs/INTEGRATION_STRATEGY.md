# Integration Strategy

## 1. Decision framework (per feature)
For every feature we applied the mission's LEVEL 1/2/3 ladder:

- **L1 Direct reuse** — when the source is accessible, license-compatible,
  architecturally compatible, and dependency-light. → Echo `dsp-core`,
  `EqualPowerCurve`.
- **L2 Adaptation** — when the source needs interface/package/architecture
  changes but the algorithm is sound. → `SleepTimer`, `SilenceDetector`,
  `LyricsHelper`→`LyricsOrchestrator`, `MusicService`→`LunaMusicService`,
  Mochy `modules/api`→`providers:api`.
- **L3 Independent** — when no reusable implementation exists or it is
  incompatible. → `LrcParser` (clean standalone), Room schema, Compose UI.
- **REF** — design inspiration only. → VIVI Motionartwork dynamic theming.
- **DEF** — deferred (binary/NDK/hardware/server). → recognition, USB audio,
  JamesDSP.

## 2. Choosing the foundation
We did **not** assume repo A is the base. Evidence:
- **Echo** has the cleanest, most testable module boundaries (`dsp-core` with
  passing-style unit tests, isolated `playback`, `lyrics`). → best *architecture*
  donor.
- **VIVI** has the most *complete, battle-tested* player
  (`MusicService` 207 KB, Android Auto callback, downloads) and richest UX
  (animated artwork, social, wrapped). → best *runtime/feature* donor.
- **Mochy** has the best *provider abstraction* (`CatalogModule`/
  `ServiceIntegrationModule`) and the most advanced *native DSP*. → best
  *extensibility* donor.

Luna = **Echo's skeleton + VIVI's muscle + Mochy's pluggability**.

## 3. Avoiding forced incompatibility
- We did **not** merge all three `MusicService` implementations into one file.
  Instead each concept (service, queue, crossfade, silence, EQ) is a small,
  single-responsibility Luna class adapted from the strongest source.
- Provider code (Innertube/Spotify/…) is isolated behind `providers:api` so
  backend-specific quirks never leak into UI or playback.
- DSP is kept pure-Kotlin (`core:dsp`) so it is unit-testable without Android
  and reusable by any future consumer.

## 4. Traceability & compliance
- Every integration is logged in `docs/SOURCE_CODE_INTEGRATION.md` (ID, repo,
  file, method, classes, license, verification).
- `NOTICE` lists all upstream projects and the specific files reused.
- Each reused source file header cites origin + GPL-3.0.

## 5. Risk register
| Risk | Mitigation |
|---|---|
| GPL-3.0 propagates to all Luna source | Accept; document; keep NOTICE accurate. |
| Upstream API drift (Innertube) | Isolate in `providers:innertube`; degrade gracefully. |
| Native DSP unavailable in sandbox | Use Echo Kotlin DSP; defer Mochy native. |
| Can't compile in sandbox (no SDK) | Author to compile against declared deps; document; CI builds externally. |
| Over-promising features | Feature matrix marks N/A honestly; no fake lossless claims. |
