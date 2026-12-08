/*
 * Luna - Unified Music Application (GPL-3.0)
 * Adapted from Echo Music / VIVI SilenceDetectorAudioProcessor
 * (EchoMusicApp/Echo-Music / vivizzz007/vivi-music, GPL-3.0):
 *   playback/.../audio/SilenceDetectorAudioProcessor.kt
 * See NOTICE and docs/SOURCE_CODE_INTEGRATION.md (INT-004).
 *
 * A Media3 AudioProcessor that trims leading and trailing silence so consecutive
 * tracks join without audible gaps (gapless playback aid). Operates on 16-bit PCM.
 */
package com.luna.music.playback.audio

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.AudioProcessor.AudioFormat
import androidx.media3.common.util.UnstableApi
import java.nio.ByteBuffer
import java.nio.ByteOrder

@UnstableApi
class SilenceDetectorAudioProcessor(
    private val threshold: Short = 256, // |sample| below this counts as silence
    private val minSilenceSamples: Int = 1024,
) : AudioProcessor {
    private var inputFormat: AudioFormat = AudioFormat.NOT_SET
    private var active = false

    @Volatile private var inputEnded = false
    private val inputQueue = ArrayDeque<ByteBuffer>()
    private var outputBuffer: ByteBuffer = EMPTY_BUFFER

    override fun configure(inputAudioFormat: AudioFormat): AudioFormat {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT) {
            throw AudioProcessor.UnhandledAudioFormatException(inputAudioFormat)
        }
        inputFormat = inputAudioFormat
        active = true
        return inputAudioFormat
    }

    override fun isActive(): Boolean = active

    override fun queueInput(inputBuffer: ByteBuffer) {
        if (inputBuffer.hasRemaining()) {
            val copy = ByteBuffer.allocate(inputBuffer.remaining())
            copy.put(inputBuffer)
            copy.flip()
            inputQueue.addLast(copy)
        }
    }

    override fun queueEndOfStream() {
        inputEnded = true
    }

    override fun getOutput(): ByteBuffer {
        if (outputBuffer !== EMPTY_BUFFER) return outputBuffer

        // Concatenate queued input, trim silence at both ends, then emit.
        val total = inputQueue.sumOf { it.remaining() }
        if (total == 0) {
            outputBuffer = if (inputEnded) END_OF_STREAM_BUFFER else EMPTY_BUFFER
            return outputBuffer
        }
        val merged = ByteBuffer.allocate(total).order(ByteOrder.LITTLE_ENDIAN)
        while (inputQueue.isNotEmpty()) merged.put(inputQueue.removeFirst())
        merged.flip()

        val trimmed = trimSilence(merged)
        val out = ByteBuffer.allocate(trimmed.remaining()).order(ByteOrder.LITTLE_ENDIAN)
        out.put(trimmed)
        out.flip()
        outputBuffer = out
        return outputBuffer
    }

    private fun trimSilence(buffer: ByteBuffer): ByteBuffer {
        val limit = buffer.limit()
        var start = 0
        var end = limit
        val s = ShortArray(1)
        while (start + 2 <= end) {
            s[0] = buffer.getShort(start)
            if (kotlin.math.abs(s[0].toInt()) >= threshold) break
            start += 2
        }
        var silenceRun = 0
        while (end - 2 >= start) {
            val sample = buffer.getShort(end - 2)
            if (kotlin.math.abs(sample.toInt()) >= threshold) {
                silenceRun = 0
                break
            }
            silenceRun++
            end -= 2
            if (silenceRun >= minSilenceSamples) break
        }
        buffer.position(start)
        buffer.limit(end)
        return buffer.slice()
    }

    override fun isEnded(): Boolean = inputEnded && outputBuffer === EMPTY_BUFFER

    override fun flush() {
        inputQueue.clear()
        outputBuffer = EMPTY_BUFFER
        inputEnded = false
    }

    override fun reset() {
        flush()
        active = false
        inputFormat = AudioFormat.NOT_SET
    }

    companion object {
        private val EMPTY_BUFFER = ByteBuffer.allocateDirect(0).asReadOnlyBuffer()
        private val END_OF_STREAM_BUFFER =
            ByteBuffer.allocateDirect(0).apply { limit(0) }.asReadOnlyBuffer()
    }
}
