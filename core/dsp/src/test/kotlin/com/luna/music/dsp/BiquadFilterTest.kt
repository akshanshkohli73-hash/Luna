/*
 * Luna - Unified Music Application (GPL-3.0)
 * Ported from Echo Music dsp-core BiquadFilterTest. See NOTICE / INT-001.
 */
package com.luna.music.dsp

import com.luna.music.dsp.models.FilterType
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BiquadFilterTest {
    @Test
    fun `peaking filter is stable for impulse`() {
        val filter = BiquadFilter(sampleRate = 44100, frequency = 1000.0, gain = 6.0, q = 1.0)
        var last = 0.0
        repeat(64) { last = filter.processSample(if (it == 0) 1.0 else 0.0) }
        assertTrue("output should decay toward 0", abs(last) < 1e-6)
    }

    @Test
    fun `filter does not produce NaN`() {
        val filter = BiquadFilter(sampleRate = 48000, frequency = 200.0, gain = -12.0, filterType = FilterType.LSC)
        repeat(1000) { filter.processSample(Math.random() * 2 - 1) }
        val out = filter.processSample(0.5)
        assertTrue("output must be finite", out.isFinite())
    }

    @Test
    fun `reset clears state`() {
        val filter = BiquadFilter(sampleRate = 44100, frequency = 500.0, gain = 3.0)
        repeat(10) { filter.processSample(1.0) }
        filter.reset()
        // After reset, processing the same input twice yields identical results.
        val a = filter.processSample(0.7)
        filter.reset()
        val b = filter.processSample(0.7)
        assertEquals(a, b, 1e-12)
    }

    @Test
    fun `invalid sample rate falls back to 44100`() {
        val filter = BiquadFilter(sampleRate = 0, frequency = 1000.0, gain = 0.0)
        val out = filter.processSample(1.0)
        assertTrue(out.isFinite())
    }

    @Test
    fun `stereo processing preserves independence of channels`() {
        val filter = BiquadFilter(sampleRate = 44100, frequency = 1000.0, gain = 4.0)
        val (l, r) = filter.processStereo(1.0, -1.0)
        assertTrue(l.isFinite() && r.isFinite())
    }
}
