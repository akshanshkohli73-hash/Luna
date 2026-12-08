package com.auralis.music.playback

import androidx.media3.common.Player

/** App-owned repeat-cycle policy; unknown vendor modes safely fall back to repeat-off. */
object PlaybackModes {
    fun nextRepeatMode(current: Int): Int = when (current) {
        Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
        Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
        else -> Player.REPEAT_MODE_OFF
    }

    fun repeatLabel(mode: Int): String = when (mode) {
        Player.REPEAT_MODE_ALL -> "Repeat all"
        Player.REPEAT_MODE_ONE -> "Repeat one"
        else -> "Repeat off"
    }
}
