# Feature Matrix

> Status legend: **Implemented (reused/adapted)** · *Planned/Roadmap* ·
> *Unavailable in sources (do not claim)*. Sources inspected directly;
> features not present in any repository are marked N/A and excluded from
> the product where they cannot be built on a real foundation.

## A. Home & Discovery
| Feature | VIVI | Echo | Mochy | Luna decision |
|---|---|---|---|---|
| Personalized home | ✅ | ✅ | ✅ | ✅ reuse VIVI/Echo home model |
| Recently played | ✅ | ✅ | ✅ | ✅ Room history |
| Recommended tracks | ✅ (radio) | ✅ | ✅ shelves | ✅ |
| Trending / Charts | ✅ `ChartsScreen` | — | ✅ | ✅ VIVI Charts |
| New releases | ✅ `NewReleaseScreen` | — | ✅ | ✅ |
| Mood & genres | ✅ `MoodAndGenresScreen` | — | — | ✅ |
| Search suggestions | ✅ | ✅ | ✅ | ✅ |
| Search history | ✅ | ✅ | ✅ | ✅ DataStore |
| Artists / Albums browse | ✅ | ✅ | ✅ | ✅ |

## B. Player
| Feature | VIVI | Echo | Mochy | Luna decision |
|---|---|---|---|---|
| Full-screen player | ✅ | ✅ | ✅ | ✅ Compose |
| Mini player | ✅ | ✅ | ✅ | ✅ |
| Background playback | ✅ | ✅ | ✅ | ✅ Media3 Service |
| Notification controls | ✅ | ✅ | ✅ | ✅ Media3 |
| Lock-screen (MediaSession) | ✅ | ✅ | ✅ | ✅ |
| Android Auto | ✅ `MediaLibrarySessionCallback` | partial | N/A | ✅ reuse VIVI |
| Sleep timer (fade) | ✅ | ✅ `SleepTimer` | N/A | ✅ reuse Echo |
| Playback speed | ✅ | ✅ | ✅ | ✅ |
| Shuffle / Repeat | ✅ | ✅ | ✅ | ✅ |
| Crossfade | partial | ✅ `EqualPowerCurve` | native | ✅ reuse Echo |
| Gapless | `SilenceDetector` | `SilenceDetector`+`ChunkingDataSource` | native | ✅ reuse Echo |
| Audio focus | ✅ | `PlaybackCutoffGuard` | — | ✅ |
| Headphone disconnect | ✅ | ✅ | — | ✅ |
| USB / external DAC | N/A | ✅ `:usbaudio` | N/A | *Roadmap (deferred: needs hardware)* |

## C. Lyrics
| Feature | VIVI | Echo | Mochy | Luna decision |
|---|---|---|---|---|
| Synced (.lrc) | ✅ | ✅ | provider | ✅ |
| Word-level / karaoke | ✅ | ✅ `BetterLyricsProvider` | N/A | ✅ |
| Multi-provider | ✅ | ✅ `LyricsHelper` | N/A | ✅ reuse Echo |
| Translation | ✅ DeepL | ✅ DeepL/Mistral | N/A | ✅ |
| Full-screen lyrics | ✅ | ✅ | ✅ | ✅ |
| Manual sync | N/A | roadmap | N/A | *Roadmap* |

## D. Audio Lab
| Feature | VIVI | Echo | Mochy | Luna decision |
|---|---|---|---|---|
| Equalizer (parametric) | ✅ `axion` | ✅ `:dsp-core` | ✅ native | ✅ reuse Echo dsp-core |
| Custom EQ import (AutoEq) | — | ✅ `ParametricEQParser` | ✅ | ✅ reuse Echo |
| Presets | ✅ | ✅ | ✅ | ✅ |
| Bass boost | Media3 | Media3 | native | ✅ Media3 |
| Playback/output info | partial | ✅ output routing | ✅ | ✅ |

## E. Library
| Feature | VIVI | Echo | Mochy | Luna decision |
|---|---|---|---|---|
| Songs/Albums/Artists | ✅ | ✅ | ✅ | ✅ Room |
| Favorites | ✅ | ✅ | ✅ | ✅ |
| Playlists | ✅ | ✅ | ✅ | ✅ |
| Listening history | ✅ | ✅ | ✅ | ✅ |
| Local file scanning | partial | partial | ✅ `MediaStore` | ✅ (future) |
| Metadata editing | — | ✅ `:metadata` | — | *Roadmap* |
| Playlist import/export | partial | partial | — | *Roadmap* |
| Smart playlists | — | — | — | *Roadmap* |

## F. Offline
| Feature | VIVI | Echo | Mochy | Luna decision |
|---|---|---|---|---|
| Offline playback | ✅ `ExoDownloadService` | ✅ | ✅ | ✅ ExoPlayer Cache |
| Download manager | ✅ `DownloadUtil` | ✅ | provider | ✅ |
| Download progress | ✅ | ✅ | ✅ | ✅ |
| Storage management | ✅ | ✅ | ✅ | ✅ |
| Caching | ✅ `StreamUrlCache` | ✅ | ✅ | ✅ reuse VIVI |

## G. Personalization & Integrations
| Feature | VIVI | Echo | Mochy | Luna decision |
|---|---|---|---|---|
| Listening stats | ✅ `wrapped` | ✅ | ✅ | ✅ Room aggregates |
| Recommendation engine | ✅ radio | ✅ | ✅ shelves | ✅ |
| Music recognition | ✅ `shazamkit` | ✅ `shazamkit` | ✅ `shazamkit` | ✅ (deferred binary) |
| Listen Together (social) | ✅ | N/A | N/A | *Roadmap (server required)* |
| Discord RPC | ✅ `:kizzy` | N/A | N/A | *Roadmap* |
| Multiple providers | Innertube+Saavn+Spotify | Innertube | Apple/Spotify/Navidrome/Saavn | ✅ Mochy abstraction |

## H. Verified NOT present (do not advertise)
- True lossless / hi-res lossless streaming (no source proves it) → Luna
  shows **actual** stream bitrate from metadata, never claims lossless.
- Podcast support → N/A across all three.
- Cross-device sync → only local; no backend in any source.
- Collaborative listening → only VIVI's `ListenTogether` (needs a server).
