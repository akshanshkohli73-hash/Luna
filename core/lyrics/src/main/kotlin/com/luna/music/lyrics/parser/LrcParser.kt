/*
 * Luna - Unified Music Application (GPL-3.0)
 * LRC / synced-lyrics parser (L3 independent implementation).
 *
 * Supports:
 *  - Plain LRC:  [mm:ss.xx] line text
 *  - Enhanced (word-level / karaoke): [mm:ss.xx] <mm:ss.xx>Word <mm:ss.xx>next ...
 *
 * Malformed lines are skipped rather than throwing, so a partial/garbled file
 * still yields whatever valid lines it contains.
 */
package com.luna.music.lyrics.parser

import com.luna.music.model.LyricUnit
import com.luna.music.model.Lyrics
import java.util.regex.Pattern

object LrcParser {
    private val LINE_TS = Pattern.compile("\\[(\\d{1,2}):(\\d{2})(?:[.:](\\d{1,3}))?]")
    private val WORD_TS = Pattern.compile("<(\\d{1,2}):(\\d{2})(?:[.:](\\d{1,3}))?>")

    fun parse(
        text: String,
        providerName: String = "lrc",
    ): Lyrics {
        val rawLines = text.lines().filter { it.isNotBlank() && !it.trim().startsWith("[ti:") && !it.trim().startsWith("[ar:") && !it.trim().startsWith("[by:") && !it.trim().startsWith("[al:") && !it.trim().startsWith("[offset:") }

        val units = mutableListOf<LyricUnit>()
        var synced = false

        for (raw in rawLines) {
            val lineMatcher = LINE_TS.matcher(raw)
            if (!lineMatcher.find()) continue
            val lineStart = toMillis(lineMatcher.group(1), lineMatcher.group(2), lineMatcher.group(3))
            synced = true

            val content = raw.substring(lineMatcher.end()).trim()
            val wordMatcher = WORD_TS.matcher(content)
            if (wordMatcher.find()) {
                // Enhanced / word-level
                var cursor = 0
                do {
                    val wStart = toMillis(wordMatcher.group(1), wordMatcher.group(2), wordMatcher.group(3))
                    val tokenStart = wordMatcher.end()
                    // find next word token start (or end of string)
                    val next = WORD_TS.matcher(content).also { it.region(tokenStart, content.length) }
                    val nextStart = if (next.find()) next.start() else content.length
                    val word = content.substring(tokenStart, nextStart).trim()
                    if (word.isNotEmpty()) {
                        units.add(
                            LyricUnit(
                                startTimeMs = lineStart + wStart,
                                text = word,
                                isWord = true,
                            ),
                        )
                    }
                    cursor = nextStart
                } while (WORD_TS.matcher(content).also { it.region(cursor, content.length) }.find())
            } else if (content.isNotEmpty()) {
                units.add(LyricUnit(startTimeMs = lineStart, text = content, isWord = false))
            }
        }

        // Sort by start; compute end times from the following unit.
        units.sortBy { it.startTimeMs }
        val finalized = units.mapIndexed { index, unit ->
            val end = if (index + 1 < units.size) units[index + 1].startTimeMs else unit.startTimeMs + 1500
            unit.copy(endTimeMs = end)
        }

        // If everything is word-level, group into whole lines for plain-text fallback.
        return Lyrics(providerName = providerName, isSynced = synced, units = finalized)
    }

    private fun toMillis(
        min: String,
        sec: String,
        frac: String?,
    ): Long {
        val m = min.toLongOrNull() ?: 0L
        val s = sec.toLongOrNull() ?: 0L
        val f = frac?.padEnd(3, '0')?.take(3)?.toLongOrNull() ?: 0L
        return (m * 60_000) + (s * 1000) + f
    }

    /** Returns the index of the active unit for a given playback position, or -1. */
    fun activeIndex(
        lyrics: Lyrics,
        positionMs: Long,
    ): Int {
        if (!lyrics.isSynced) return -1
        for (i in lyrics.units.indices) {
            val u = lyrics.units[i]
            if (positionMs in u.startTimeMs until u.endTimeMs) return i
        }
        // fallback: last unit whose start has passed
        var idx = -1
        for (i in lyrics.units.indices) {
            if (lyrics.units[i].startTimeMs <= positionMs) idx = i else break
        }
        return idx
    }
}
