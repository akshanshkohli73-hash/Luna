/*
 * Luna - Unified Music Application (GPL-3.0)
 * Reused (verbatim, package renamed) from Echo Music (EchoMusicApp/Echo-Music):
 *   playback/.../crossfade/EqualPowerCurve.kt
 * See NOTICE and docs/SOURCE_CODE_INTEGRATION.md (INT-002).
 */
package com.luna.music.playback.audio

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Computes constant acoustic-power volume curves for crossfade using
 * equal-power sine/cosine:
 *   outgoing = cos(t * PI / 2)
 *   incoming = sin(t * PI / 2)
 * Guaranteed: outgoing^2 + incoming^2 = 1.0 (no center-volume dip).
 */
object EqualPowerCurve {
    data class Gains(
        val outgoingGain: Float,
        val incomingGain: Float,
    )

    fun calculateGains(progress: Float): Gains {
        val safeProgress = if (progress.isFinite()) progress else 0.0f
        val clamped = safeProgress.coerceIn(0.0f, 1.0f)
        val angle = clamped * (PI.toFloat() / 2.0f)
        val outgoing = cos(angle)
        val incoming = sin(angle)
        return Gains(outgoingGain = outgoing, incomingGain = incoming)
    }
}
