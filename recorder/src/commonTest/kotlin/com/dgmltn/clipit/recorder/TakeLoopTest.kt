package com.dgmltn.clipit.recorder

import com.dgmltn.clipit.domain.AudioFormat
import com.dgmltn.clipit.domain.TakeSink
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.test.runTest

class TakeLoopTest {
    private val mono = AudioFormat(sampleRate = 1000, channels = 1)
    private val stereo = AudioFormat(sampleRate = 1000, channels = 2)

    private class CountingSink : TakeSink {
        var samples = 0

        override fun write(
            samples: ShortArray,
            count: Int,
        ) {
            this.samples += count
        }

        override fun close() = Unit
    }

    /** Fills the buffer [chunks] times with [value], then reports the end of input. */
    private fun reader(
        chunks: Int,
        value: Short = 0,
    ): PcmReader {
        var left = chunks
        return PcmReader { buffer ->
            if (left-- <= 0) return@PcmReader 0
            buffer.fill(value)
            buffer.size
        }
    }

    @Test
    fun recordsUntilTheInputEnds() = runTest {
        val sink = CountingSink()

        val length = recordTake(reader(chunks = 4), sink, mono, 60.seconds) { _, _ -> }

        assertEquals(200.milliseconds, length)
        assertEquals(200, sink.samples)
    }

    @Test
    fun aStereoTakeIsMeasuredInFrames() = runTest {
        val sink = CountingSink()

        val length = recordTake(reader(chunks = 4), sink, stereo, 60.seconds) { _, _ -> }

        assertEquals(200.milliseconds, length)
        assertEquals(400, sink.samples)
    }

    @Test
    fun stopsItselfAtTheLongestAllowedTake() = runTest {
        val sink = CountingSink()

        val length = recordTake(reader(chunks = 100), sink, stereo, 120.milliseconds) { _, _ -> }

        assertEquals(120.milliseconds, length)
        assertEquals(240, sink.samples)
    }

    @Test
    fun reportsElapsedTimeAndLevelForEveryChunk() = runTest {
        val progress = mutableListOf<Pair<Duration, Float>>()

        recordTake(reader(chunks = 2, value = 16384), CountingSink(), mono, 60.seconds) {
            elapsed,
            level ->
            progress += elapsed to level
        }

        assertEquals(listOf(50.milliseconds to 0.5f, 100.milliseconds to 0.5f), progress)
    }

    @Test
    fun anInputThatNeverStartsGivesAnEmptyTake() = runTest {
        val length = recordTake(reader(chunks = 0), CountingSink(), mono, 60.seconds) { _, _ -> }

        assertEquals(Duration.ZERO, length)
    }
}
