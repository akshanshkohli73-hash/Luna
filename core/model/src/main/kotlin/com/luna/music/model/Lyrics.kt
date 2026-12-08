/*
 * Luna - Unified Music Application (GPL-3.0)
 * Lyrics domain models (synced + word-level).
 */
package com.luna.music.model

/**
 * A single line (or word) of timed lyrics.
 *
 * @param startTimeMs when this unit becomes active (timed lyrics)
 * @param endTimeMs when it should stop being active; enables word-by-word karaoke
 * @param text the lyric text (a line, or one word when [isWord] is true)
 * @param isWord true for enhanced/word-level tokens; false for whole lines
 */
data class LyricUnit(
    val startTimeMs: Long,
    val endTimeMs: Long = startTimeMs,
    val text: String,
    val isWord: Boolean = false,
)

data class Lyrics(
    val providerName: String,
    val isSynced: Boolean,
    val units: List<LyricUnit>,
    val translated: Boolean = false,
    val originalProvider: String? = null,
) {
    val plainText: String
        get() = if (isSynced) units.joinToString(" ") { it.text } else units.joinToString("\n") { it.text }
}
