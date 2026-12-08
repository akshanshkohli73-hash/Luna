package com.auralis.music.playback

import androidx.media3.common.Player
import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackModesTest {
    @Test
    fun repeatModeCyclesOffAllOneOff() {
        assertEquals(Player.REPEAT_MODE_ALL, PlaybackModes.nextRepeatMode(Player.REPEAT_MODE_OFF))
        assertEquals(Player.REPEAT_MODE_ONE, PlaybackModes.nextRepeatMode(Player.REPEAT_MODE_ALL))
        assertEquals(Player.REPEAT_MODE_OFF, PlaybackModes.nextRepeatMode(Player.REPEAT_MODE_ONE))
    }

    @Test
    fun unknownRepeatModeFallsBackToOff() {
        assertEquals(Player.REPEAT_MODE_OFF, PlaybackModes.nextRepeatMode(-123))
        assertEquals("Repeat off", PlaybackModes.repeatLabel(-123))
    }
}
