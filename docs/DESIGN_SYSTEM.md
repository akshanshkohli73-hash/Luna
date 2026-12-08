# Auralis design system

## Identity

**Auralis — “Quietly yours.”** A listening-first, local-first product. The visual tone is warm, editorial and calm: artwork and type carry meaning; decoration is restrained. The bespoke mark is a coral ring around a short sound-wave trace. No reference-project artwork, typography treatment, screenshots or logos are reused.

## Foundations

| Token | Dark | Light | Use |
|---|---|---|---|
| Background | `#101114` ink | `#F7F3EE` warm paper | Primary canvas and system bars. |
| Surface | `#1B1C20` charcoal | `#FFFBF7` | Player/navigation surfaces. |
| Primary | `#F28C73` coral | `#9F452F` deep coral | Main actions, active states and small emphasis. |
| Text | `#F5EEE6` warm white | `#201C19` ink | Main readable content. |
| Muted text | `#AAA7A4` | `#625B55` | Secondary metadata; never the only status signal. |
| Hairline | `#515158` | `#817770` | Optional separation only; avoid boxing every element. |

Colors are semantic Material 3 roles in `AuralisTheme.kt`; system dark/light follows the OS. Text sizes scale with Android accessibility settings. Dynamic wallpaper colors are not enabled by default: contrast and identity remain stable. Accent customization is a later, optional preference.

## Type and layout

- Editorial serif is reserved for the large screen title and player title; supporting copy and controls use the platform sans-serif family for legibility.
- Use Material typography roles rather than per-screen arbitrary font sizes. Keep titles concise; track/artist metadata is single-line with ellipsis where needed.
- Layout rhythm is a 4dp base with shared 8/12/16/24/32dp spacing tokens in `AuralisTokens.kt`.
- Radius vocabulary is 12dp controls/compact tiles, 18dp surfaces, 28dp large artwork, and pill shapes only for small chips.
- Large artwork may use a consistent square field; artwork fallback is a simple note glyph—not invented album imagery.
- Main app navigation is Library / Search / About; the player is a separate full-screen destination and the current-track mini-player is persistent while browsing.

## Interaction and motion

- A track row is the primary play affordance; the player exposes previous, play/pause, next and a seek bar when duration is known.
- The mini-player opens Now Playing and has an independently labeled play/pause control.
- Permission requests are user-triggered, explained and recoverable; no blank dashboard while access is denied.
- Screen transitions use restrained Compose state animation. Decorative motion, animated artwork and parallax are out of the initial build; future animation must honor reduced-motion and remain secondary to transport controls.
- No autoplaying visualizer or random gradients. Artwork colors are not allowed to reduce text contrast.

## Accessibility and responsive behavior

- Icon-only controls have action descriptions. Navigation icons are accompanied by labels; transport controls have explicit content descriptions.
- Keep touch targets at least Android's recommended 48dp where practical; text scales with system font size and list rows remain usable under large fonts.
- Verify contrast in both palettes, TalkBack order, landscape, narrow windows, tablets/foldables and reduced-motion preferences before release.
- This is a design specification and implementation intent, not a completed accessibility audit. Record real test evidence per roadmap gate.

## Implemented scope / known omissions

Initial app code implements the semantic palette, icon mark, system dark/light palette selection, editorial headline type, shared spacing/radius tokens, Library/Search/About navigation, permission and empty states, local track rows, mini-player and Now Playing transport surface. It does **not** yet include dynamic album art, theme selection, density settings, queue editing, animations beyond destination transitions, or a completed TalkBack/reduced-motion test.
