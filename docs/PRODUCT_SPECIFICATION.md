# Product Specification — Luna

## 1. Identity

Luna is an **original, unified, privacy-first music application** for Android
that combines the best capabilities of VIVI, Echo, and Mochy. It is **not** a
clone of any single app: it borrows VIVI's expressive, reliable player and
Android Auto support, Echo's clean, testable module architecture and DSP/lyrics
code, and Mochy's provider-abstraction so any music backend can be plugged in.

- **Name**: Luna
- **Tagline**: "Your music, your way — one calm, powerful player."
- **License**: GPL-3.0 (mandated by upstream copyleft).
- **Platform**: Android 8.0+ (API 26), `compileSdk 35`.

## 2. Design language

- **Minimal but expressive**: generous spacing, single accent derived from
  album art, fluid physics-based transitions.
- **Dynamic color**: Material You baseline; Luna `DynamicTheme` extracts a
  palette from the current artwork and re-tints the player chrome per track.
- **Dark-first, elegant light**: tuned neutral surfaces, no random gradients,
  no decorative animations that cost frames.
- **Typography**: refined type scale (display / title / body / label) with
  consistent line-heights.
- **Micro-interactions**: haptic-tagged play/pause, shared-element artwork
  transitions, spring-based sheet expansion.
- **Empty states**: intentional illustrations + one clear action, never
  placeholder skeletons left dangling.

## 3. Information architecture

```
Bottom nav:  Home · Search · Library · (Mini-player overlay)
Player:      full-screen sheet (swipe up from mini-player)
Settings:    gear in Home / Library
Audio Lab:   EQ + presets + playback info (from player overflow)
Lyrics:      synced, word-level, full-screen, translatable
```

## 4. Core feature set (v1)

1. **Playback engine** (source of truth: single Media3 `ExoPlayer` in a
   `MediaSessionService`). Background playback, notification + lock-screen
   controls, audio focus, headphone-disconnect pause, sleep timer (fade),
   playback speed, shuffle/repeat, gapless (silence detector), crossfade
   (equal-power).
2. **Home & discovery**: personalized home, recently played, recommended,
   charts, new releases, mood & genres, search suggestions + history.
3. **Lyrics**: multi-provider synced lyrics, word-level karaoke, translation,
   full-screen mode.
4. **Audio Lab**: parametric equalizer (reused Echo `dsp-core`), custom
   AutoEq import/export, presets, bass/treble, playback & output info.
5. **Library**: songs/albums/artists/playlists/favorites/history (Room,
   offline-first), playlist create/reorder.
6. **Offline**: ExoPlayer `DownloadManager` + `Cache`, progress, storage mgmt.
7. **Personalization**: listening stats, smart recommendations, theming.
8. **Providers**: Innertube (YTM) shipped; abstraction allows Apple/Spotify/
   Navidrome/JioSaavn (Mochy pattern) as future modules.

## 5. Explicitly out of scope for v1 (honest)

- Lossless/hi-res *claims* (we show real bitrate, never fake lossless).
- Podcasts (absent in all three sources).
- Cross-device cloud sync (no backend exists in any source).
- Collaborative/social listening (needs a server; VIVI's is server-backed).
- USB/external-DAC bit-perfect output (Echo-only, hardware-dependent).
- Native JamesDSP engine (C++, deferred to roadmap).

## 6. Privacy & security posture

- Local-first: library & history stored on-device (Room + DataStore).
- Zero analytics/telemetry by default (following VIVI's stated principle).
- No hardcoded keys: translation/provider keys are user-supplied at runtime.
- Network responses validated; provider calls sandboxed via `ProviderHost`.
- We do not bypass DRM, subscriptions, or auth; streaming uses only endpoints
  the user is entitled to access.

## 7. Success criteria

A buildable Android app where: playback is reliable and survives background/
interruption; lyrics sync from multiple providers; the EQ audibly changes the
signal (Biquad path); library persists offline; theme adapts to artwork; and
the codebase is modular, attributed, and GPL-3.0 compliant.
