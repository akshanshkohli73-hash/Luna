# Contributing to Auralis

Thanks for helping build a reliable, respectful music player. Before proposing a feature, review [`docs/COMPETITIVE_ANALYSIS.md`](docs/COMPETITIVE_ANALYSIS.md), [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md), the current feature matrix and the implementation roadmap.

## Principles

- Keep local playback useful without a network, account or optional provider.
- Do not copy source, distinctive UI, assets or text from Vivi Music, Echo Music or Mochy Music. Their GPL-3.0 licenses are not a blanket license for this repository.
- Do not add scraping, unauthorized catalogs, DRM circumvention, credential collection or music redistribution.
- Never claim stream quality, sync, downloads, recommendations or device compatibility that has not been verified.
- Keep playback state owned by the MediaSession/player boundary; use immutable UI state and testable repository/domain policies.
- Request the minimum permission, keep network integrations opt-in and explain any personal data sent.
- Respect accessibility, reduced motion, resource limits and graceful offline/failure states.

## Development flow

1. Create a focused change on the active branch; explain the user outcome and milestone.
2. Add or update tests for behavior and failure cases. Do not treat a visible screen as feature completion.
3. Run `gradle lintDebug testDebugUnitTest assembleDebug` with JDK 17 and Android SDK 36.
4. For platform behavior, record device model, Android API level, exact test steps and results. Never say device tests passed if only compilation was run.
5. Update documentation, roadmap status and `CHANGELOG.md` where behavior or release scope changes.

## Content, provider and dependency review

Before introducing a source, lyrics, artwork, recognition, sync or download integration, record:

- official API/permission and provider terms;
- auth flow and secret/token storage design (never commit a secret);
- content rights, attribution, caching and deletion behavior;
- data sent, retention, opt-in control and failure/disable path;
- dependency license and version, transitive/native components and update policy;
- test fixtures that contain no copyrighted audio or personal account data.

## Pull requests

Use a concise title and include: purpose, implementation notes, test commands/results, screenshots only when they show our own UI, accessibility checks, known limitations and docs updated. Small, independently reviewable milestones are preferred. See [`CHANGELOG.md`](CHANGELOG.md) for release-note conventions.

## Reporting security issues

Do not post tokens, private audio, exploit instructions or personal data in a public issue. Use GitHub's private vulnerability reporting for this repository if enabled; otherwise contact the maintainers privately through the repository owner.
