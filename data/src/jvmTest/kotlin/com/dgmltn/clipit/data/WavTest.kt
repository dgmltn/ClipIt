package com.dgmltn.clipit.data

import com.dgmltn.clipit.domain.AudioFormat
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.milliseconds
import okio.Path.Companion.toPath
import okio.fakefilesystem.FakeFileSystem

class WavTest {
    private val fileSystem = FakeFileSystem()
    private val path = "/take.wav".toPath()
    private val stereo = AudioFormat(sampleRate = 44_100, channels = 2)

    @Test
    fun whatIsWrittenReadsBackUnchanged() {
        val samples = shortArrayOf(0, 1, -1, 32767, -32768, 1234)

        WavWriter(fileSystem, path, stereo).use { it.write(samples, samples.size) }
        val audio = readWav(fileSystem, path)

        assertEquals(stereo, audio.format)
        assertContentEquals(samples, audio.samples)
    }

    @Test
    fun onlyTheSamplesThatWereReadAreWritten() {
        WavWriter(fileSystem, path, stereo).use { it.write(shortArrayOf(1, 2, 3, 4), count = 2) }

        assertContentEquals(shortArrayOf(1, 2), readWav(fileSystem, path).samples)
    }

    @Test
    fun theHeaderCarriesTheFinalSizes() {
        WavWriter(fileSystem, path, stereo).use { it.write(ShortArray(100), 100) }

        val size = fileSystem.metadata(path).size
        assertEquals(44L + 200L, size)
    }

    @Test
    fun durationCountsFramesNotSamples() {
        val writer = WavWriter(fileSystem, path, stereo)
        writer.write(ShortArray(44_100), 44_100)
        writer.close()

        assertEquals(500.milliseconds, writer.duration)
        assertEquals(500.milliseconds, readWav(fileSystem, path).duration)
    }

    @Test
    fun writingAgainReplacesAnOlderRecording() {
        WavWriter(fileSystem, path, stereo).use { it.write(ShortArray(100), 100) }
        WavWriter(fileSystem, path, stereo).use { it.write(shortArrayOf(7), 1) }

        assertContentEquals(shortArrayOf(7), readWav(fileSystem, path).samples)
    }
}
