/*
 * Luna - Unified Music Application (GPL-3.0)
 * Ported from Echo Music dsp-core ParametricEQParserTest. See NOTICE / INT-001.
 */
package com.luna.music.dsp

import com.luna.music.dsp.models.FilterType
import com.luna.music.dsp.parser.ParametricEQParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ParametricEQParserTest {
    private val sample =
        """
        Preamp: -3.0 dB
        Filter 1: ON PK Fc 1000 Hz Gain 4.5 dB Q 1.41
        Filter 2: ON LSC Fc 200 Hz Gain 6.0 dB Q 0.71
        Filter 3: OFF PK Fc 8000 Hz Gain -2.0 dB Q 1.0
        """.trimIndent()

    @Test
    fun `parses preamp and enabled bands`() {
        val eq = ParametricEQParser.parseText(sample)
        assertEquals(-3.0, eq.preamp, 1e-9)
        assertEquals(2, eq.bands.size) // OFF band excluded
        assertEquals(FilterType.PK, eq.bands[0].filterType)
        assertEquals(1000.0, eq.bands[0].frequency, 1e-9)
        assertEquals(4.5, eq.bands[0].gain, 1e-9)
        assertEquals(1.41, eq.bands[0].q, 1e-9)
        assertEquals(FilterType.LSC, eq.bands[1].filterType)
    }

    @Test
    fun `round-trips through file format`() {
        val eq = ParametricEQParser.parseText(sample)
        val text = ParametricEQParser.toFileFormat(eq)
        val reparsed = ParametricEQParser.parseText(text)
        assertEquals(eq.preamp, reparsed.preamp, 1e-9)
        assertEquals(eq.bands.size, reparsed.bands.size)
        assertEquals(eq.bands[0].frequency, reparsed.bands[0].frequency, 1e-9)
    }

    @Test
    fun `validation catches empty profile`() {
        val errors = ParametricEQParser.validate(ParametricEQParser.parseText("Preamp: 0 dB"))
        assertTrue(errors.any { it.contains("at least one band") })
    }

    @Test
    fun `validation catches out-of-range gain`() {
        val bad = "Preamp: 0 dB\nFilter 1: ON PK Fc 1000 Hz Gain 99 dB Q 1.0"
        val errors = ParametricEQParser.validate(ParametricEQParser.parseText(bad))
        assertTrue(errors.any { it.contains("Gain") })
    }

    @Test
    fun `empty input yields no bands`() {
        val eq = ParametricEQParser.parseText("")
        assertTrue(eq.bands.isEmpty())
        assertEquals(0.0, eq.preamp, 1e-9)
    }

    @Test
    fun `disabled band not counted as active filter`() {
        val text = "Preamp: 0 dB\nFilter 1: OFF PK Fc 1000 Hz Gain 1 dB Q 1.0"
        val eq = ParametricEQParser.parseText(text)
        assertFalse(eq.bands.any { it.enabled })
    }
}
