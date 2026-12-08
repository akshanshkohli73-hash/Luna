/*
 * Luna - Unified Music Application (GPL-3.0)
 * Tests for LrcParser (plain + enhanced/word-level + malformed input).
 */
package com.luna.music.lyrics.parser

import com.luna.music.lyrics.LyricsOrchestrator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LrcParserTest {
    @Test
    fun `parses plain synced lrc`() {
        val lrc =
            """
            [00:12.00]First line
            [00:15.50]Second line
            [00:20.00]Third line
            """.trimIndent()
        val lyrics = LrcParser.parse(lrc, "test")
        assertTrue(lyrics.isSynced)
        assertEquals(3, lyrics.units.size)
        assertEquals("First line", lyrics.units[0].text)
        assertEquals(12000, lyrics.units[0].startTimeMs)
        // end time derived from next unit
        assertEquals(15500, lyrics.units[0].endTimeMs)
    }

    @Test
    fun `parses enhanced word-level lyrics`() {
        val lrc =
            """
            [00:10.00]<00:00.00>Hello <00:00.40>world <00:00.90>again
            """.trimIndent()
        val lyrics = LrcParser.parse(lrc, "test")
        assertTrue(lyrics.isSynced)
        assertEquals(3, lyrics.units.size)
        assertTrue(lyrics.units.all { it.isWord })
        assertEquals("Hello", lyrics.units[0].text)
        assertEquals(10000, lyrics.units[0].startTimeMs)
        assertEquals(10400, lyrics.units[1].startTimeMs)
    }

    @Test
    fun `ignores metadata tags and blank lines`() {
        val lrc =
            """
            [ti:Song Title]
            [ar:Some Artist]
            [offset:0]

            [00:01.00]Lyric
            """.trimIndent()
        val lyrics = LrcParser.parse(lrc, "test")
        assertEquals(1, lyrics.units.size)
        assertEquals("Lyric", lyrics.units[0].text)
    }

    @Test
    fun `malformed lines are skipped, valid ones kept`() {
        val lrc =
            """
            not a timestamp line
            [00:05.00]Real lyric
            garbage[unclosed
            [00:09.00]Another
            """.trimIndent()
        val lyrics = LrcParser.parse(lrc, "test")
        assertEquals(2, lyrics.units.size)
        assertEquals("Real lyric", lyrics.units[0].text)
        assertEquals("Another", lyrics.units[1].text)
    }

    @Test
    fun `unsynced text yields isSynced false`() {
        val lyrics = LrcParser.parse("Just a plain\npoem with no timing", "test")
        assertFalse(lyrics.isSynced)
        assertEquals(2, lyrics.units.size)
    }

    @Test
    fun `activeIndex finds current line`() {
        val lrc =
            """
            [00:10.00]A
            [00:20.00]B
            [00:30.00]C
            """.trimIndent()
        val lyrics = LrcParser.parse(lrc, "test")
        assertEquals(1, LrcParser.activeIndex(lyrics, 25000))
        assertEquals(2, LrcParser.activeIndex(lyrics, 31000))
        assertEquals(-1, LrcParser.activeIndex(lyrics, 5000))
    }

    @Test
    fun `hasSyncedLyrics detects bracket timestamps`() {
        assertTrue(LyricsOrchestrator.hasSyncedLyrics("[00:01.00]hi"))
        assertFalse(LyricsOrchestrator.hasSyncedLyrics("just words"))
    }
}
