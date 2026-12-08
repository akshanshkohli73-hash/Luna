/*
 * Luna - Unified Music Application (GPL-3.0)
 * Adapted from Echo Music / VIVI SleepTimer (EchoMusicApp/Echo-Music, GPL-3.0):
 *   playback/.../playback/SleepTimer.kt
 * See NOTICE and docs/SOURCE_CODE_INTEGRATION.md (INT-003).
 *
 * Adapted to depend on a [VolumeController] (implemented by the playback engine)
 * instead of a raw Media3 Player, so the timer is UI/player agnostic.
 */
package com.luna.music.playback

import com.luna.music.common.LunaConstants
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Minimal volume/pause surface the sleep timer drives. */
interface VolumeController {
    var volume: Float

    fun pause()
}

class SleepTimer(
    private val scope: CoroutineScope,
    private val controller: VolumeController,
) {
    private var sleepTimerJob: Job? = null
    var triggerTime: Long = -1L
        private set

    var pauseWhenSongEnds: Boolean = false
        private set

    val isActive: Boolean
        get() = triggerTime != -1L || pauseWhenSongEnds

    /** Start a timer for [minutes]; pass -1 to pause at the end of the current song. */
    fun start(minutes: Int) {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        if (minutes == -1) {
            pauseWhenSongEnds = true
            triggerTime = -1L
        } else {
            pauseWhenSongEnds = false
            triggerTime = System.currentTimeMillis() + minutes.minutes.inWholeMilliseconds
            sleepTimerJob =
                scope.launch {
                    val delayTime = triggerTime - System.currentTimeMillis()
                    if (delayTime > 0) delay(delayTime)
                    fadeOutAndPause()
                    triggerTime = -1L
                }
        }
    }

    private suspend fun fadeOutAndPause() {
        val initialVolume = controller.volume
        val fadeDuration = LunaConstants.SLEEP_TIMER_FADE_MS
        val steps = 30
        val stepDelay = fadeDuration / steps
        for (i in steps downTo 1) {
            controller.volume = initialVolume * (i.toFloat() / steps)
            delay(stepDelay)
        }
        controller.pause()
        controller.volume = initialVolume
    }

    /** Called when a song transition occurs. */
    fun notifySongTransition() {
        if (pauseWhenSongEnds) {
            pauseWhenSongEnds = false
            scope.launch { fadeOutAndPause() }
        }
    }

    fun clear() {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        pauseWhenSongEnds = false
        triggerTime = -1L
    }
}
