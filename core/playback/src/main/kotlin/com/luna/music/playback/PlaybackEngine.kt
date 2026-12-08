/*
 * Luna - Unified Music Application (GPL-3.0)
 * Playback engine contract — the single, stable API the UI and features talk to.
 * The concrete implementation (LunaMusicService) owns the one ExoPlayer instance.
 * Adapted from VIVI's MusicService / PlayerConnection pattern
 * (vivizzz007/vivi-music, GPL-3.0) — see docs/SOURCE_CODE_INTEGRATION.md INT-008.
 */
package com.luna.music.playback

import com.luna.music.model.Song
import kotlinx.coroutines.flow.StateFlow

enum class RepeatMode {
    OFF,
    ALL,
    ONE,
}

interface PlaybackEngine {
    // ---- observable state (Compose reads these) ----
    val currentSong: StateFlow<Song?>
    val isPlaying: StateFlow<Boolean>
    val positionMs: StateFlow<Long>
    val durationMs: StateFlow<Long>
    val bufferedMs: StateFlow<Long>
    val repeatMode: StateFlow<RepeatMode>
    val shuffleOn: StateFlow<Boolean>
    val playbackSpeed: StateFlow<Float>
    val queue: StateFlow<List<Song>>
    val currentIndex: StateFlow<Int>

    // ---- transport ----
    fun play(song: Song)

    fun playQueue(
        songs: List<Song>,
        startIndex: Int = 0,
    )

    fun playPause()

    fun pause()

    fun resume()

    fun next()

    fun previous()

    fun seekTo(positionMs: Long)

    fun setShuffle(on: Boolean)

    fun setRepeat(mode: RepeatMode)

    fun setSpeed(speed: Float)

    fun addToQueue(song: Song)

    // ---- lifecycle ----
    fun release()
}
