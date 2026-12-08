/*
 * Luna - Unified Music Application (GPL-3.0)
 * Lyrics provider contract + result types. Adapted in spirit from Echo Music's
 * LyricsProvider interface (see docs/SOURCE_CODE_INTEGRATION.md INT-005).
 */
package com.luna.music.lyrics

import com.luna.music.common.result.LunaError
import com.luna.music.common.result.LunaResult

/**
 * A source of song lyrics (e.g. lrclib, kugou, a local file). Providers are
 * ordered and raced by [LyricsOrchestrator]; the first to return synced lyrics
 * wins priority.
 */
interface LyricsProvider {
    /** Stable id used for ordering / caching, e.g. "lrclib". */
    val id: String

    val supportsSynced: Boolean

    /** Whether this provider is enabled given the current user settings. */
    fun isEnabled(): Boolean = true

    /**
     * Fetch raw lyrics text for a track. Returns [LunaResult.Failure] (not null)
     * on any error so the orchestrator can try the next provider.
     */
    suspend fun getLyrics(
        songId: String,
        title: String,
        artists: String,
        durationSeconds: Int,
        album: String? = null,
    ): LunaResult<String>
}

data class LyricsWithProvider(
    val text: String,
    val providerName: String,
)
